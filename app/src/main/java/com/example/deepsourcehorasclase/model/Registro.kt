package com.example.deepsourcehorasclase.model

//Este es el bloque del registro de horas; el id es null hasta que el servidor lo crea
data class Registro(
    val id: Int? = null,
    val usuarioId: Int,
    val proyectoId: Int,
    val tareaId: Int,
    val fecha: String,
    val minutos: Int,
    val tipoHora: String,
    val descripcion: String?
)
