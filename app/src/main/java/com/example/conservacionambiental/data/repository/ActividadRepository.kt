package com.example.conservacionambiental.data.repository

import com.example.conservacionambiental.data.dao.ActividadDao
import com.example.conservacionambiental.data.dao.AreaDao
import com.example.conservacionambiental.data.dao.PersonalDao
import com.example.conservacionambiental.data.model.Actividad
import com.example.conservacionambiental.data.model.ActividadDetalle
import com.example.conservacionambiental.data.model.Area
import com.example.conservacionambiental.data.model.Personal
import kotlinx.coroutines.flow.Flow

class ActividadRepository(
    private val actividadDao: ActividadDao,
    areaDao: AreaDao,
    personalDao: PersonalDao
) {

    val actividades: Flow<List<ActividadDetalle>> = actividadDao.obtenerConDetalle()
    val areas: Flow<List<Area>> = areaDao.obtenerTodas()
    val personal: Flow<List<Personal>> = personalDao.obtenerTodos()

    suspend fun insertar(actividad: Actividad) = actividadDao.insertar(actividad)

    suspend fun actualizar(actividad: Actividad) = actividadDao.actualizar(actividad)

    suspend fun eliminar(actividad: Actividad) = actividadDao.eliminar(actividad)
}
