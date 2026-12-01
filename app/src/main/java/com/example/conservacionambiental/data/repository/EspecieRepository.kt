package com.example.conservacionambiental.data.repository

import com.example.conservacionambiental.data.dao.EspecieDao
import com.example.conservacionambiental.data.model.Especie
import kotlinx.coroutines.flow.Flow

class EspecieRepository(private val dao: EspecieDao) {

    val especies: Flow<List<Especie>> = dao.obtenerTodas()

    suspend fun insertar(especie: Especie) = dao.insertar(especie)

    suspend fun actualizar(especie: Especie) = dao.actualizar(especie)

    suspend fun eliminar(especie: Especie) = dao.eliminar(especie)
}
