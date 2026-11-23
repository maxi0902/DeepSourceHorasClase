package com.example.deepsourcehorasclase.model.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

//Este es el bloque de la tabla de feriados: la copia local de la API externa
@Entity(tableName = "feriados")
data class FeriadoEntity(
    @PrimaryKey val fecha: String,
    val nombre: String
)
