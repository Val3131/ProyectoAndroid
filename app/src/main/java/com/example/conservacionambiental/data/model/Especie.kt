package com.example.conservacionambiental.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "especies")
data class Especie(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombreCientifico: String,
    val nombreComun: String,
    val tipo: String,
    val estadoConservacion: String,
    val descripcion: String
)
