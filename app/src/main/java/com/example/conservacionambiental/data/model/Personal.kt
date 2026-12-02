package com.example.conservacionambiental.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal")
data class Personal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val cargo: String,
    val especialidad: String,
    val telefono: String,
    val correo: String
)