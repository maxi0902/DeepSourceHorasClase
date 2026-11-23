package com.example.deepsourcehorasclase.model.repository

import com.example.deepsourcehorasclase.model.LoginRequest
import com.example.deepsourcehorasclase.model.LoginResult
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.remote.ApiUsuarios
import com.example.deepsourcehorasclase.model.remote.RetrofitInstance
import retrofit2.HttpException

//Este es el bloque del repositorio de usuarios: habla con ms-usuarios
open class UsuarioRepository(private val api: ApiUsuarios = RetrofitInstance.usuarios) {

    //Este es el bloque del login: limpia el correo, 401 es clave mala y cualquier otro error es falta de conexión
    open suspend fun login(correo: String, clave: String): LoginResult {
        return try {
            LoginResult.Success(api.login(LoginRequest(correo.trim().lowercase(), clave)))
        } catch (e: HttpException) {
            LoginResult.Error("Correo o contraseña incorrectos")
        } catch (e: Exception) {
            LoginResult.Error("No se pudo conectar con el servidor")
        }
    }

    //Este es el bloque que pide un usuario por su id
    open suspend fun usuario(id: Int): Usuario = api.usuario(id)

    //Este es el bloque que pide el equipo de un líder
    open suspend fun equipo(liderId: Int): List<Usuario> = api.equipo(liderId)
}
