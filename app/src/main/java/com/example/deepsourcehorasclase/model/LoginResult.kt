package com.example.deepsourcehorasclase.model

//Este es el bloque de los resultados posibles del login
sealed class LoginResult {
    data class Success(val usuario: Usuario) : LoginResult()
    data class Error(val mensaje: String) : LoginResult()
}
