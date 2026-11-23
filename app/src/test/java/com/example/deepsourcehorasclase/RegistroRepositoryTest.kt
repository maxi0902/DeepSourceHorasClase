package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

//Este es el bloque de las pruebas de los registros con la API de ms-proyectos simulada
class RegistroRepositoryTest : StringSpec({

    val reg = Registro(id = 3, usuarioId = 1, proyectoId = 1, tareaId = 2, fecha = "2026-11-23", minutos = 90, tipoHora = "REGULAR", descripcion = null)

    "registros pasa la persona y las fechas a la API" {
        val api = mockk<ApiProyectos>()
        coEvery { api.registros(1, "2026-11-23", "2026-11-29") } returns listOf(reg)

        runTest {
            RegistroRepository(api).registros(1, "2026-11-23", "2026-11-29") shouldContainExactly listOf(reg)
        }
    }

    "crear envía el registro y devuelve el creado" {
        val api = mockk<ApiProyectos>()
        val nuevo = reg.copy(id = null)
        coEvery { api.crearRegistro(nuevo) } returns nuevo.copy(id = 10)

        runTest {
            RegistroRepository(api).crear(nuevo).id shouldBe 10
        }
    }

    "corregir usa el id del registro" {
        val api = mockk<ApiProyectos>()
        coEvery { api.corregirRegistro(5, any()) } returns reg.copy(id = 5)

        runTest {
            RegistroRepository(api).corregir(reg.copy(id = 5))
        }
        coVerify { api.corregirRegistro(5, any()) }
    }

    "borrar devuelve true con 204 y false con 404" {
        val api = mockk<ApiProyectos>()
        coEvery { api.borrarRegistro(5) } returns Response.success(Unit)
        coEvery { api.borrarRegistro(6) } returns Response.error(404, "".toResponseBody())

        runTest {
            RegistroRepository(api).borrar(5) shouldBe true
            RegistroRepository(api).borrar(6) shouldBe false
        }
    }
})
