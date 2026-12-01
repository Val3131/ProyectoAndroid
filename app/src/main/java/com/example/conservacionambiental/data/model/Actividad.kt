package com.example.conservacionambiental.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "actividades",
    foreignKeys = [
        ForeignKey(
            entity = Area::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Personal::class,
            parentColumns = ["id"],
            childColumns = ["personalId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["areaId"]), Index(value = ["personalId"])]
)
data class Actividad(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val areaId: Long,
    val personalId: Long,
    val fechaInicio: String,
    val fechaFin: String,
    val descripcion: String
)

/** Resultado de unir la actividad con el nombre del área y del personal asignado (solo lectura). */
data class ActividadDetalle(
    val id: Long,
    val areaId: Long,
    val personalId: Long,
    val fechaInicio: String,
    val fechaFin: String,
    val descripcion: String,
    val areaNombre: String,
    val personalNombre: String,
    val personalCargo: String
)
