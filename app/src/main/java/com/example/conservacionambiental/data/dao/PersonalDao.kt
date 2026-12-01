package com.example.conservacionambiental.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.conservacionambiental.data.model.Personal
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalDao {

    @Insert
    suspend fun insertar(personal: Personal)

    @Query("SELECT * FROM personal ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<Personal>>

    @Query("SELECT * FROM personal WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Personal?

    @Update
    suspend fun actualizar(personal: Personal)

    @Delete
    suspend fun eliminar(personal: Personal)
}
