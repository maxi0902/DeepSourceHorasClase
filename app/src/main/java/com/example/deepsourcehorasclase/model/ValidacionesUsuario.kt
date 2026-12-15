package com.example.deepsourcehorasclase.model

//Este es el bloque de las validaciones de los formularios de cuenta: funciones puras, sin nada de la pantalla.
//Cada una devuelve null si está bien, o el mensaje de error que se muestra bajo el campo.

private val formatoCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun validarNombre(nombre: String): String? =
    if (nombre.trim().length < 3) "Escribe tu nombre (mínimo 3 letras)" else null

fun validarCorreo(correo: String): String? =
    if (!formatoCorreo.matches(correo.trim())) "Ingresa un correo válido" else null

fun validarCargo(cargo: String): String? =
    if (cargo.isBlank()) "Escribe tu cargo" else null

fun validarClave(clave: String): String? = when {
    clave.length < 6 -> "Mínimo 6 caracteres"
    !clave.any { it.isLetter() } || !clave.any { it.isDigit() } -> "Usa letras y números"
    else -> null
}

fun validarConfirmacion(clave: String, confirmacion: String): String? =
    if (confirmacion.isEmpty() || clave != confirmacion) "Las contraseñas no coinciden" else null

fun validarCodigo(codigo: String): String? =
    if (!Regex("^\\d{6}$").matches(codigo.trim())) "El código tiene 6 números" else null
