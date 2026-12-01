package com.example.conservacionambiental.ui.especies

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.conservacionambiental.data.model.Especie
import com.example.conservacionambiental.data.repository.EspecieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EspeciesViewModel(private val repositorio: EspecieRepository) : ViewModel() {

    val especies: StateFlow<List<Especie>> = repositorio.especies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    /** Valida los datos y guarda. Devuelve true si eran válidos. */
    fun guardar(
        existente: Especie?,
        nombreCientifico: String,
        nombreComun: String,
        tipo: String,
        estadoConservacion: String,
        descripcion: String
    ): Boolean {
        val cientifico = nombreCientifico.trim()
        val comun = nombreComun.trim()
        val desc = descripcion.trim()

        when {
            cientifico.isEmpty() || comun.isEmpty() -> {
                _mensaje.value = "El nombre científico y el nombre común son obligatorios."
                return false
            }
            cientifico.length > MAX_NOMBRE || comun.length > MAX_NOMBRE -> {
                _mensaje.value = "Los nombres no pueden superar los $MAX_NOMBRE caracteres."
                return false
            }
            desc.length > MAX_DESCRIPCION -> {
                _mensaje.value = "La descripción no puede superar los $MAX_DESCRIPCION caracteres."
                return false
            }
        }

        val especie = Especie(
            id = existente?.id ?: 0,
            nombreCientifico = cientifico,
            nombreComun = comun,
            tipo = tipo,
            estadoConservacion = estadoConservacion,
            descripcion = desc
        )

        viewModelScope.launch {
            if (existente == null) repositorio.insertar(especie) else repositorio.actualizar(especie)
        }
        _mensaje.value = null
        return true
    }

    fun eliminar(especie: Especie) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(especie)
                _mensaje.value = null
            } catch (e: SQLiteConstraintException) {
                _mensaje.value =
                    "No se puede eliminar \"${especie.nombreComun}\": tiene registros en el inventario."
            }
        }
    }

    companion object {
        const val MAX_NOMBRE = 100
        const val MAX_DESCRIPCION = 500
    }
}

class EspeciesViewModelFactory(
    private val repositorio: EspecieRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(EspeciesViewModel::class.java)) {
            "ViewModel desconocido: ${modelClass.name}"
        }
        return EspeciesViewModel(repositorio) as T
    }
}
