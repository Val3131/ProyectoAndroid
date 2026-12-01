package com.example.conservacionambiental.ui.inventario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Especie
import com.example.conservacionambiental.data.model.RegistroDetalle
import com.example.conservacionambiental.data.model.RegistroEspecie
import com.example.conservacionambiental.data.repository.InventarioRepository
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventarioViewModel(private val repositorio: InventarioRepository) : ViewModel() {

    val registros: StateFlow<List<RegistroDetalle>> = repositorio.registros
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val areas: StateFlow<List<Area>> = repositorio.areas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val especies: StateFlow<List<Especie>> = repositorio.especies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    /** Valida los datos y guarda. Devuelve true si eran válidos. */
    fun guardar(
        existente: RegistroDetalle?,
        area: Area?,
        especie: Especie?,
        cantidad: String,
        fecha: String
    ): Boolean {
        if (area == null || especie == null) {
            _mensaje.value = "Selecciona un área y una especie."
            return false
        }

        val cantidadNumero = cantidad.trim().toIntOrNull()
        if (cantidadNumero == null || cantidadNumero < 0) {
            _mensaje.value = "La cantidad estimada debe ser un número entero mayor o igual a 0."
            return false
        }

        val fechaLimpia = fecha.trim()
        if (!fechaValida(fechaLimpia)) {
            _mensaje.value = "Ingresa una fecha válida en formato AAAA-MM-DD."
            return false
        }

        val registro = RegistroEspecie(
            id = existente?.id ?: 0,
            areaId = area.id,
            especieId = especie.id,
            cantidadEstimada = cantidadNumero,
            fechaRegistro = fechaLimpia
        )

        viewModelScope.launch {
            if (existente == null) repositorio.insertar(registro) else repositorio.actualizar(registro)
        }
        _mensaje.value = null
        return true
    }

    fun eliminar(registro: RegistroDetalle) {
        viewModelScope.launch {
            repositorio.eliminar(
                RegistroEspecie(
                    id = registro.id,
                    areaId = registro.areaId,
                    especieId = registro.especieId,
                    cantidadEstimada = registro.cantidadEstimada,
                    fechaRegistro = registro.fechaRegistro
                )
            )
        }
    }

    private fun fechaValida(texto: String): Boolean {
        return try {
            LocalDate.parse(texto)
            true
        } catch (e: DateTimeParseException) {
            false
        }
    }
}

class InventarioViewModelFactory(
    private val repositorio: InventarioRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(InventarioViewModel::class.java)) {
            "ViewModel desconocido: ${modelClass.name}"
        }
        return InventarioViewModel(repositorio) as T
    }
}
