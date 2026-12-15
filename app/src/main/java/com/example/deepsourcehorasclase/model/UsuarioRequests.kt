package com.example.deepsourcehorasclase.model

//Este es el bloque de los datos que se envían a ms-usuarios para crear, editar y recuperar cuentas

data class RegistroUsuarioRequest(val nombre: String, val correo: String, val clave: String, val cargo: String)

data class PerfilRequest(val nombre: String, val cargo: String)

data class RecuperarRequest(val correo: String)

//Este es el bloque de la respuesta al pedir el código (no hay servidor de correo, así que el código llega aquí)
data class RecuperarRespuesta(val mensaje: String, val codigo: String)

data class RestablecerRequest(val correo: String, val codigo: String, val claveNueva: String)

data class RolRequest(val perfil: String)
