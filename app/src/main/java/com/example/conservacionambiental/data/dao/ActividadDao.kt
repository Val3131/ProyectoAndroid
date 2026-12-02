package com.example.conservacionambiental.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.conservacionambiental.data.model.Actividad
import com.example.conservacionambiental.data.model.ActividadDetalle
import kotlinx.coroutines.flow.Flow

@Dao
interface ActividadDao {

    @Insert
    suspend fun insertar(actividad: Actividad)

    @Query(
        """
        SELECT act.id AS id,
               act.nombre AS nombre,
               act.areaId AS areaId,
               act.personalId AS personalId,
               act.fechaInicio AS fechaInicio,
               act.fechaFin AS fechaFin,
               act.descripcion AS descripcion,
               a.nombre AS areaNombre,
               p.nombre AS personalNombre,
               p.cargo AS personalCargo
        FROM actividades act
        INNER JOIN areas a ON a.id = act.areaId
        INNER JOIN personal p ON p.id = act.personalId
        ORDER BY act.fechaInicio DESC, act.id DESC
        """
    )
    fun obtenerConDetalle(): Flow<List<ActividadDetalle>>

    @Update
    suspend fun actualizar(actividad: Actividad)

    @Delete
    suspend fun eliminar(actividad: Actividad)
}