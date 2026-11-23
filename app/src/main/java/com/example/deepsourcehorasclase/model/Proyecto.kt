package com.example.deepsourcehorasclase.model

//Este es el bloque del proyecto que entrega ms-proyectos
data class Proyecto(
    val id: Int,
    val nombre: String,
    val cliente: String,
    val liderId: Int,
    val avance: Int,
    val estado: String,
    val fechaFin: String,
    val urgente: Boolean,
    val color: String
)
