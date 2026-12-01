package com.example.conservacionambiental.data.repository

import com.example.conservacionambiental.data.dao.PersonalDao
import com.example.conservacionambiental.data.model.Personal
import kotlinx.coroutines.flow.Flow

class PersonalRepository(private val dao: PersonalDao) {

    val personal: Flow<List<Personal>> = dao.obtenerTodos()

    suspend fun insertar(personal: Personal) = dao.insertar(personal)

    suspend fun actualizar(personal: Personal) = dao.actualizar(personal)

    suspend fun eliminar(personal: Personal) = dao.eliminar(personal)
}
