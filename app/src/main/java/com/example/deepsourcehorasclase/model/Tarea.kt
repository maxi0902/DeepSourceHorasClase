package com.example.deepsourcehorasclase.model

//Este es el bloque de la tarea; si usuarioId es null, la tarea está disponible
data class Tarea(
    val id: Int,
    val proyectoId: Int,
    val nombre: String,
    val estado: String,
    val urgente: Boolean,
    val usuarioId: Int?
)
