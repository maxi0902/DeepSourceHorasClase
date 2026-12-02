package com.example.deepsourcehorasclase.model

//Este es el bloque del usuario que entrega ms-usuarios (la clave nunca llega a la app)
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val perfil: String,
    val cargo: String,
    val liderId: Int?
)
