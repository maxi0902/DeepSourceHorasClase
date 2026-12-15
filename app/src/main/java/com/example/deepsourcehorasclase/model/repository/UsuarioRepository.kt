package com.example.deepsourcehorasclase.model.repository

import com.example.deepsourcehorasclase.model.LoginRequest
import com.example.deepsourcehorasclase.model.LoginResult
import com.example.deepsourcehorasclase.model.PerfilRequest
import com.example.deepsourcehorasclase.model.RecuperarRequest
import com.example.deepsourcehorasclase.model.RegistroUsuarioRequest
import com.example.deepsourcehorasclase.model.RestablecerRequest
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.RolRequest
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

    //Este es el bloque del registro de una cuenta nueva
    open suspend fun registrar(nombre: String, correo: String, clave: String, cargo: String): Resultado<Usuario> =
        llamar(409 to "Ese correo ya tiene una cuenta") {
            api.registrar(RegistroUsuarioRequest(nombre.trim(), correo.trim().lowercase(), clave, cargo.trim()))
        }

    //Este es el bloque que guarda el nombre y el cargo nuevos
    open suspend fun actualizarPerfil(id: Int, nombre: String, cargo: String): Resultado<Usuario> =
        llamar(404 to "Tu cuenta ya no existe") { api.actualizar(id, PerfilRequest(nombre.trim(), cargo.trim())) }

    //Este es el bloque que pide el código para recuperar la contraseña; devuelve el código
    open suspend fun pedirCodigo(correo: String): Resultado<String> =
        llamar(404 to "No hay una cuenta con ese correo") {
            api.recuperar(RecuperarRequest(correo.trim().lowercase())).codigo
        }

    //Este es el bloque que pone la contraseña nueva con el código
    open suspend fun restablecerClave(correo: String, codigo: String, claveNueva: String): Resultado<Unit> =
        llamar(400 to "El código no es correcto o ya venció") {
            api.restablecer(RestablecerRequest(correo.trim().lowercase(), codigo.trim(), claveNueva))
        }

    //Este es el bloque del administrador: listar, cambiar el rol y borrar cuentas
    open suspend fun listar(): Resultado<List<Usuario>> = llamar { api.listar() }

    open suspend fun cambiarRol(id: Int, codigoRol: String): Resultado<Usuario> =
        llamar(404 to "Esa cuenta ya no existe") { api.cambiarRol(id, RolRequest(codigoRol)) }

    open suspend fun eliminar(id: Int): Resultado<Unit> =
        llamar(404 to "Esa cuenta ya no existe") { api.eliminar(id) }

    //Este es el bloque que maneja las excepciones de todas las llamadas: cada código HTTP tiene su mensaje
    private suspend fun <T> llamar(vararg mensajes: Pair<Int, String>, bloque: suspend () -> T): Resultado<T> {
        return try {
            Resultado.Exito(bloque())
        } catch (e: HttpException) {
            val mensaje = mensajes.toMap()[e.code()]
                ?: if (e.code() == 400) "Revisa los datos ingresados" else "El servidor respondió con un error (${e.code()})"
            Resultado.Error(mensaje)
        } catch (e: Exception) {
            Resultado.Error("No se pudo conectar con el servidor")
        }
    }
}
