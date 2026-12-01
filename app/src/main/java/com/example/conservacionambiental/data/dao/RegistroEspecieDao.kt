package com.example.conservacionambiental.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.conservacionambiental.data.model.RegistroDetalle
import com.example.conservacionambiental.data.model.RegistroEspecie
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroEspecieDao {

    @Insert
    suspend fun insertar(registro: RegistroEspecie)

    @Query(
        """
        SELECT r.id AS id, r.areaId AS areaId, r.especieId AS especieId,
               r.cantidadEstimada AS cantidadEstimada, r.fechaRegistro AS fechaRegistro,
               a.nombre AS areaNombre, e.nombreComun AS especieNombre
        FROM registros_especie r
        INNER JOIN areas a ON a.id = r.areaId
        INNER JOIN especies e ON e.id = r.especieId
        ORDER BY r.fechaRegistro DESC, r.id DESC
        """
    )
    fun obtenerConDetalle(): Flow<List<RegistroDetalle>>

    @Update
    suspend fun actualizar(registro: RegistroEspecie)

    @Delete
    suspend fun eliminar(registro: RegistroEspecie)
}
