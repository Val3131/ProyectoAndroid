package com.example.conservacionambiental.data.repository

import com.example.conservacionambiental.data.dao.AreaDao
import com.example.conservacionambiental.data.dao.EspecieDao
import com.example.conservacionambiental.data.dao.RegistroEspecieDao
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Especie
import com.example.conservacionambiental.data.model.RegistroDetalle
import com.example.conservacionambiental.data.model.RegistroEspecie
import kotlinx.coroutines.flow.Flow

class InventarioRepository(
    private val registroDao: RegistroEspecieDao,
    areaDao: AreaDao,
    especieDao: EspecieDao
) {

    val registros: Flow<List<RegistroDetalle>> = registroDao.obtenerConDetalle()
    val areas: Flow<List<Area>> = areaDao.obtenerTodas()
    val especies: Flow<List<Especie>> = especieDao.obtenerTodas()

    suspend fun insertar(registro: RegistroEspecie) = registroDao.insertar(registro)

    suspend fun actualizar(registro: RegistroEspecie) = registroDao.actualizar(registro)

    suspend fun eliminar(registro: RegistroEspecie) = registroDao.eliminar(registro)
}
