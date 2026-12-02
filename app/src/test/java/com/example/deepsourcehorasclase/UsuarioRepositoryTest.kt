package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.LoginRequest
import com.example.deepsourcehorasclase.model.LoginResult
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.remote.ApiUsuarios
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

//Este es el bloque de las pruebas del login con la API simulada
class UsuarioRepositoryTest : StringSpec({

    val luis = Usuario(1, "Luis Gómez", "luis.gomez@deepsource.cl", "DEV", "Desarrollador", 2)

    "login correcto devuelve Success con el usuario" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(LoginRequest("luis.gomez@deepsource.cl", "horas123")) } returns luis

        runTest {
            val resultado = UsuarioRepository(api).login("luis.gomez@deepsource.cl", "horas123")
            (resultado as LoginResult.Success).usuario.nombre shouldBe "Luis Gómez"
        }
    }

    "login quita los espacios y las mayúsculas del correo" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(LoginRequest("luis.gomez@deepsource.cl", "horas123")) } returns luis

        runTest {
            val resultado = UsuarioRepository(api).login(" Luis.Gomez@deepsource.cl ", "horas123")
            (resultado as LoginResult.Success).usuario.nombre shouldBe "Luis Gómez"
        }
    }

    "clave incorrecta devuelve el mensaje de credenciales" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(any()) } throws HttpException(Response.error<Usuario>(401, "".toResponseBody()))

        runTest {
            val resultado = UsuarioRepository(api).login("luis.gomez@deepsource.cl", "otra")
            (resultado as LoginResult.Error).mensaje shouldBe "Correo o contraseña incorrectos"
        }
    }

    "sin servidor devuelve el mensaje de conexión" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(any()) } throws IOException("sin red")

        runTest {
            val resultado = UsuarioRepository(api).login("luis.gomez@deepsource.cl", "horas123")
            (resultado as LoginResult.Error).mensaje shouldBe "No se pudo conectar con el servidor"
        }
    }
})
