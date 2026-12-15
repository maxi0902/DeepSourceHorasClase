package com.example.deepsourcehorasclase.model

//Este es el bloque del resultado de una llamada al servidor: salió bien con un dato, o falló con un mensaje
sealed class Resultado<out T> {
    data class Exito<T>(val dato: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
