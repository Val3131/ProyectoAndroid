package com.example.conservacionambiental.ui.actividades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.conservacionambiental.data.model.Actividad
import com.example.conservacionambiental.data.model.ActividadDetalle
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Personal
import com.example.conservacionambiental.data.repository.ActividadRepository
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ActividadesViewModel(private val repositorio: ActividadRepository) : ViewModel() {

    val actividades: StateFlow<List<ActividadDetalle>> = repositorio.actividades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val areas: StateFlow<List<Area>> = repositorio.areas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val personal: StateFlow<List<Personal>> = repositorio.personal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun guardar(
        existente: ActividadDetalle?,
        nombre: String,
        area: Area?,
        responsable: Personal?,
        fechaInicio: String,
        fechaFin: String,
        descripcion: String
    ): Boolean {

        val nombreLimpio = nombre.trim()

        if (nombreLimpio.isEmpty()) {
            _mensaje.value = "El nombre de la actividad es obligatorio."
            return false
        }

        if (nombreLimpio.length > MAX_NOMBRE) {
            _mensaje.value = "El nombre no puede superar los $MAX_NOMBRE caracteres."
            return false
        }

        if (area == null || responsable == null) {
            _mensaje.value = "Selecciona un área y un responsable asignado."
            return false
        }

        val inicioLimpio = fechaInicio.trim()
        val finLimpio = fechaFin.trim()

        val inicioDate = parseFecha(inicioLimpio)
        val finDate = parseFecha(finLimpio)

        if (inicioDate == null || finDate == null) {
            _mensaje.value = "Ingresa fechas válidas en formato AAAA-MM-DD."
            return false
        }

        if (finDate.isBefore(inicioDate)) {
            _mensaje.value = "La fecha de fin no puede ser anterior a la fecha de inicio."
            return false
        }

        val descripcionLimpia = descripcion.trim()

        if (descripcionLimpia.isEmpty()) {
            _mensaje.value = "La descripción de la actividad es obligatoria."
            return false
        }

        if (descripcionLimpia.length > MAX_DESCRIPCION) {
            _mensaje.value = "La descripción no puede superar los $MAX_DESCRIPCION caracteres."
            return false
        }

        val actividad = Actividad(
            id = existente?.id ?: 0,
            nombre = nombreLimpio,
            areaId = area.id,
            personalId = responsable.id,
            fechaInicio = inicioLimpio,
            fechaFin = finLimpio,
            descripcion = descripcionLimpia
        )

        viewModelScope.launch {
            if (existente == null) {
                repositorio.insertar(actividad)
            } else {
                repositorio.actualizar(actividad)
            }
        }

        _mensaje.value = null
        return true
    }

    fun eliminar(actividad: ActividadDetalle) {
        viewModelScope.launch {
            repositorio.eliminar(
                Actividad(
                    id = actividad.id,
                    nombre = actividad.nombre,
                    areaId = actividad.areaId,
                    personalId = actividad.personalId,
                    fechaInicio = actividad.fechaInicio,
                    fechaFin = actividad.fechaFin,
                    descripcion = actividad.descripcion
                )
            )
        }
    }

    private fun parseFecha(texto: String): LocalDate? {
        return try {
            LocalDate.parse(texto)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    companion object {
        const val MAX_NOMBRE = 100
        const val MAX_DESCRIPCION = 500
    }
}

class ActividadesViewModelFactory(
    private val repositorio: ActividadRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ActividadesViewModel::class.java)) {
            "ViewModel desconocido: ${modelClass.name}"
        }

        return ActividadesViewModel(repositorio) as T
    }
}