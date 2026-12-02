package com.example.deepsourcehorasclase.model

//Este es el bloque de los datos que se envían al iniciar sesión
data class LoginRequest(
    val correo: String,
    val clave: String
)
