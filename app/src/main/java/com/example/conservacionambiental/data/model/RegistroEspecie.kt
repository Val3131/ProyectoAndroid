package com.example.conservacionambiental.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_especie",
    foreignKeys = [
        ForeignKey(
            entity = Area::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Especie::class,
            parentColumns = ["id"],
            childColumns = ["especieId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["areaId"]), Index(value = ["especieId"])]
)
data class RegistroEspecie(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val areaId: Long,
    val especieId: Long,
    val cantidadEstimada: Int,
    val fechaRegistro: String
)

/** Resultado de unir el registro con el nombre del área y de la especie (solo lectura). */
data class RegistroDetalle(
    val id: Long,
    val areaId: Long,
    val especieId: Long,
    val cantidadEstimada: Int,
    val fechaRegistro: String,
    val areaNombre: String,
    val especieNombre: String
)
