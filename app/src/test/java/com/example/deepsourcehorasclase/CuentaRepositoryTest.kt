package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.PerfilRequest
import com.example.deepsourcehorasclase.model.RecuperarRequest
import com.example.deepsourcehorasclase.model.RecuperarRespuesta
import com.example.deepsourcehorasclase.model.RegistroUsuarioRequest
import com.example.deepsourcehorasclase.model.RestablecerRequest
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.RolRequest
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.remote.ApiUsuarios
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

//Este es el bloque de las pruebas del repositorio para crear, editar, recuperar y administrar cuentas
class CuentaRepositoryTest : StringSpec({

    val sofia = Usuario(7, "Sofía Rojas", "sofia.rojas@deepsource.cl", "PRACTICANTE", "Practicante", 2)

    fun error(codigo: Int) = HttpException(Response.error<Any>(codigo, "".toResponseBody()))

    "registrar limpia el correo y devuelve la cuenta nueva" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.registrar(RegistroUsuarioRequest("Sofía Rojas", "sofia.rojas@deepsource.cl", "horas123", "Practicante")) } returns sofia

        runTest {
            val resultado = UsuarioRepository(api).registrar(" Sofía Rojas ", " Sofia.Rojas@DeepSource.cl ", "horas123", "Practicante ")
            (resultado as Resultado.Exito).dato shouldBe sofia
        }
    }

    "registrar con un correo repetido avisa que ya tiene cuenta" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.registrar(any()) } throws error(409)

        runTest {
            val resultado = UsuarioRepository(api).registrar("Luis", "luis.gomez@deepsource.cl", "horas123", "Dev")
            (resultado as Resultado.Error).mensaje shouldBe "Ese correo ya tiene una cuenta"
        }
    }

    "un 400 sin mensaje propio pide revisar los datos y un 500 muestra el código" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.registrar(any()) } throws error(400)
        coEvery { api.listar() } throws error(500)

        runTest {
            (UsuarioRepository(api).registrar("Luis", "x@y.cl", "a1b2c3", "Dev") as Resultado.Error).mensaje shouldBe "Revisa los datos ingresados"
            (UsuarioRepository(api).listar() as Resultado.Error).mensaje shouldBe "El servidor respondió con un error (500)"
        }
    }

    "sin servidor avisa que no hay conexión" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.listar() } throws IOException("sin red")

        runTest {
            (UsuarioRepository(api).listar() as Resultado.Error).mensaje shouldBe "No se pudo conectar con el servidor"
        }
    }

    "actualizar el perfil manda el nombre y el cargo sin espacios" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.actualizar(7, PerfilRequest("Sofía R.", "QA")) } returns sofia.copy(nombre = "Sofía R.", cargo = "QA")

        runTest {
            val resultado = UsuarioRepository(api).actualizarPerfil(7, " Sofía R. ", " QA ")
            (resultado as Resultado.Exito).dato.cargo shouldBe "QA"
        }
    }

    "pedir el código devuelve el código o avisa si el correo no existe" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.recuperar(RecuperarRequest("sofia.rojas@deepsource.cl")) } returns RecuperarRespuesta("ok", "123456")
        coEvery { api.recuperar(RecuperarRequest("nadie@deepsource.cl")) } throws error(404)

        runTest {
            (UsuarioRepository(api).pedirCodigo("Sofia.Rojas@deepsource.cl") as Resultado.Exito).dato shouldBe "123456"
            (UsuarioRepository(api).pedirCodigo("nadie@deepsource.cl") as Resultado.Error).mensaje shouldBe "No hay una cuenta con ese correo"
        }
    }

    "restablecer con el código malo avisa que no es correcto" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.restablecer(RestablecerRequest("sofia.rojas@deepsource.cl", "123456", "nueva123")) } just runs
        coEvery { api.restablecer(RestablecerRequest("sofia.rojas@deepsource.cl", "000000", "nueva123")) } throws error(400)

        runTest {
            UsuarioRepository(api).restablecerClave("sofia.rojas@deepsource.cl", "123456", "nueva123") shouldBe Resultado.Exito(Unit)
            (UsuarioRepository(api).restablecerClave("sofia.rojas@deepsource.cl", "000000", "nueva123") as Resultado.Error)
                .mensaje shouldBe "El código no es correcto o ya venció"
        }
    }

    "el administrador lista, cambia el rol y borra" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.listar() } returns listOf(sofia)
        coEvery { api.cambiarRol(7, RolRequest("DEV")) } returns sofia.copy(perfil = "DEV")
        coEvery { api.eliminar(7) } just runs

        runTest {
            val repo = UsuarioRepository(api)
            (repo.listar() as Resultado.Exito).dato shouldBe listOf(sofia)
            (repo.cambiarRol(7, "DEV") as Resultado.Exito).dato.perfil shouldBe "DEV"
            repo.eliminar(7) shouldBe Resultado.Exito(Unit)
            coVerify { api.eliminar(7) }
        }
    }

    "borrar una cuenta que ya no existe avisa" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.eliminar(99) } throws error(404)

        runTest {
            (UsuarioRepository(api).eliminar(99) as Resultado.Error).mensaje shouldBe "Esa cuenta ya no existe"
        }
    }
})
