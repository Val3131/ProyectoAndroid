package com.example.conservacionambiental.ui.personal

import android.database.sqlite.SQLiteConstraintException
import android.util.Patterns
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

    fun guardar(
        existente: Personal?,
        nombre: String,
        cargo: String,
        especialidad: String,
        telefono: String,
        correo: String
    ): Boolean {

        val nombreLimpio = nombre.trim()
        val cargoLimpio = cargo.trim()
        val especialidadLimpia = especialidad.trim()
        val telefonoLimpio = telefono.trim()
        val correoLimpio = correo.trim()

        when {
            nombreLimpio.isEmpty() ||
                    cargoLimpio.isEmpty() ||
                    especialidadLimpia.isEmpty() ||
                    telefonoLimpio.isEmpty() ||
                    correoLimpio.isEmpty() -> {

                _mensaje.value = "Todos los campos son obligatorios."
                return false
            }

            nombreLimpio.length > MAX_TEXTO ||
                    cargoLimpio.length > MAX_TEXTO ||
                    especialidadLimpia.length > MAX_TEXTO -> {

                _mensaje.value =
                    "Nombre, cargo y especialidad no pueden superar los $MAX_TEXTO caracteres."
                return false
            }

            !telefonoLimpio.matches(Regex("^\\+?[0-9 ()-]+$")) ||
                    telefonoLimpio.count { it.isDigit() } !in 8..15 ||
                    telefonoLimpio.length > MAX_TELEFONO -> {

                _mensaje.value = "Ingrese un número de teléfono válido."
                return false
            }

            correoLimpio.length > MAX_CORREO ||
                    !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches() -> {

                _mensaje.value = "Ingrese un correo electrónico válido."
                return false
            }
        }

        val registro = Personal(
            id = existente?.id ?: 0,
            nombre = nombreLimpio,
            cargo = cargoLimpio,
            especialidad = especialidadLimpia,
            telefono = telefonoLimpio,
            correo = correoLimpio
        )

        viewModelScope.launch {
            if (existente == null) {
                repositorio.insertar(registro)
            } else {
                repositorio.actualizar(registro)
            }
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
        const val MAX_TELEFONO = 25
        const val MAX_CORREO = 120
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