package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

//Este es el bloque de las pruebas de proyectos y tareas con la API simulada
class ProyectoRepositoryTest : StringSpec({

    "tomar llama al endpoint con la tarea y la persona" {
        val api = mockk<ApiProyectos>()
        val tarea = Tarea(7, 1, "Migrar endpoints a v2", "TODO", false, null)
        coEvery { api.tomarTarea(7, 1) } returns tarea.copy(usuarioId = 1)

        runTest {
            ProyectoRepository(api).tomar(7, 1).usuarioId shouldBe 1
        }
    }

    "delUsuario pide solo los proyectos de esa persona" {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyectos(3) } returns emptyList()

        runTest {
            ProyectoRepository(api).delUsuario(3) shouldBe emptyList()
        }
    }
})
