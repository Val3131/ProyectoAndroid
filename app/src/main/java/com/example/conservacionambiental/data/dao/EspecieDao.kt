package com.example.conservacionambiental.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.conservacionambiental.data.model.Especie
import kotlinx.coroutines.flow.Flow

@Dao
interface EspecieDao {

    @Insert
    suspend fun insertar(especie: Especie)

    @Query("SELECT * FROM especies ORDER BY nombreComun ASC")
    fun obtenerTodas(): Flow<List<Especie>>

    @Query("SELECT * FROM especies WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Especie?

    @Update
    suspend fun actualizar(especie: Especie)

    @Delete
    suspend fun eliminar(especie: Especie)
}
