package com.example.conservacionambiental.ui.personal

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.conservacionambiental.data.model.Personal
import com.example.conservacionambiental.data.repository.PersonalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PersonalViewModel(private val repositorio: PersonalRepository) : ViewModel() {

    val personal: StateFlow<List<Personal>> = repositorio.personal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    /** Valida los datos y guarda. Devuelve true si eran válidos. */
    fun guardar(
        existente: Personal?,
        nombre: String,
        cargo: String,
        especialidad: String,
        contacto: String
    ): Boolean {
        val nombreLimpio = nombre.trim()
        val cargoLimpio = cargo.trim()
        val especialidadLimpia = especialidad.trim()
        val contactoLimpio = contacto.trim()

        when {
            nombreLimpio.isEmpty() || cargoLimpio.isEmpty() ||
                especialidadLimpia.isEmpty() || contactoLimpio.isEmpty() -> {
                _mensaje.value = "Nombre, cargo, especialidad y contacto son obligatorios."
                return false
            }
            nombreLimpio.length > MAX_TEXTO || cargoLimpio.length > MAX_TEXTO ||
                especialidadLimpia.length > MAX_TEXTO -> {
                _mensaje.value = "Nombre, cargo y especialidad no pueden superar los $MAX_TEXTO caracteres."
                return false
            }
            contactoLimpio.length > MAX_CONTACTO -> {
                _mensaje.value = "El contacto no puede superar los $MAX_CONTACTO caracteres."
                return false
            }
        }

        val registro = Personal(
            id = existente?.id ?: 0,
            nombre = nombreLimpio,
            cargo = cargoLimpio,
            especialidad = especialidadLimpia,
            contacto = contactoLimpio
        )

        viewModelScope.launch {
            if (existente == null) repositorio.insertar(registro) else repositorio.actualizar(registro)
        }
        _mensaje.value = null
        return true
    }

    fun eliminar(persona: Personal) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(persona)
                _mensaje.value = null
            } catch (e: SQLiteConstraintException) {
                _mensaje.value =
                    "No se puede eliminar \"${persona.nombre}\": tiene actividades asignadas."
            }
        }
    }

    companion object {
        const val MAX_TEXTO = 100
        const val MAX_CONTACTO = 120
    }
}

class PersonalViewModelFactory(
    private val repositorio: PersonalRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PersonalViewModel::class.java)) {
            "ViewModel desconocido: ${modelClass.name}"
        }
        return PersonalViewModel(repositorio) as T
    }
}
