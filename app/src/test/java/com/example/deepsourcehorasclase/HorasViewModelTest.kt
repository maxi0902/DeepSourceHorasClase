package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.local.dao.FeriadoDao
import com.example.deepsourcehorasclase.model.local.entity.FeriadoEntity
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.repository.FeriadoRepository
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.viewmodel.HorasViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import retrofit2.Response
import java.io.IOException

//Este es el bloque de las pruebas del ViewModel de Hoy y Registrar horas
@OptIn(ExperimentalCoroutinesApi::class)
class HorasViewModelTest : StringSpec({

    //Este es el bloque que cambia el hilo principal por uno de prueba, porque en las pruebas no hay pantalla
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    //Este es el bloque de los datos de prueba: un registro de hoy y otro de otro día de la semana
    val hoy = fechaDeHoy()
    val lunes = lunesDeLaSemana(hoy)
    val otroDia = if (hoy == lunes) diasDeLaSemana(lunes)[1] else lunes
    val afc = Proyecto(1, "Portal Cliente AFC", "AFC", 2, 35, "EN_CURSO", "2026-12-31", true, "#9B87F5")
    val terminado = Proyecto(6, "Proyecto terminado", "TGR", 2, 100, "COMPLETADO", "2026-01-31", false, "#888888")
    val tareas = listOf(
        Tarea(7, 1, "Configurar CI/CD en GitLab", "TODO", false, 1),
        Tarea(10, 1, "Pruebas de regresión", "DOING", false, 1),
        Tarea(9, 1, "Documentar endpoints", "DONE", false, 1),
        Tarea(8, 1, "Migrar endpoints a v2", "TODO", false, 3)
    )
    val registroDeHoy = Registro(1, 1, 1, 7, hoy, 120, "REGULAR", null)
    val registroDeOtroDia = Registro(2, 1, 1, 10, otroDia, 60, "REGULAR", "Revisión")

    //Este es el bloque de una API que entrega proyectos, tareas y registros
    fun apiConDatos(): ApiProyectos {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyectos(null) } returns listOf(afc, terminado)
        coEvery { api.proyectos(1) } returns listOf(afc, terminado)
        coEvery { api.tareas(null) } returns tareas
        coEvery { api.registros(1, lunes, any()) } returns listOf(registroDeHoy, registroDeOtroDia)
        coEvery { api.registros(1, hoy, hoy) } returns listOf(registroDeHoy)
        return api
    }

    //Este es el bloque de los feriados guardados en Room: hoy es feriado para la prueba
    fun daoConFeriado(): FeriadoDao {
        val dao = mockk<FeriadoDao>()
        coEvery { dao.delAnio(any()) } returns listOf(FeriadoEntity(hoy, "Feriado de prueba"))
        return dao
    }

    //Este es el bloque que crea una subclase del ViewModel con la API y Room simulados
    fun crearViewModel(api: ApiProyectos, dao: FeriadoDao = daoConFeriado()): HorasViewModel =
        object : HorasViewModel(mockk(relaxed = true)) {
            override val registroRepository = RegistroRepository(api)
            override val proyectoRepository = ProyectoRepository(api)
            override val feriadoRepository = FeriadoRepository(dao, mockk())
        }

    "cargarHoy suma lo de hoy y lo de la semana" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.cargarHoy(1)
            val estado = viewModel.hoy.value
            estado.cargando shouldBe false
            estado.registrosHoy shouldBe listOf(registroDeHoy)
            estado.totalHoy shouldBe 120
            estado.totalSemana shouldBe 180
            estado.feriadoHoy shouldBe "Feriado de prueba"
            estado.proyectos[1] shouldBe afc
        }
    }

    "sin servidor Hoy muestra el error" {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyectos(null) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.cargarHoy(1)
            viewModel.hoy.value.error shouldBe "No se pudo conectar con el servidor"
        }
    }

    "nuevoRegistro deja solo proyectos activos y mis tareas abiertas" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.nuevoRegistro(1, proyectoId = 1)
            val estado = viewModel.estado.value
            estado.fecha shouldBe hoy
            estado.proyectoId shouldBe 1
            estado.proyectos shouldBe listOf(afc)
            estado.tareas.map { it.id } shouldBe listOf(7, 10)
            estado.feriadoDelDia shouldBe "Feriado de prueba"
        }
    }

    "sin servidor el formulario muestra Reintentar" {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyectos(1) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.cargarListas(1)
            viewModel.estado.value.errorServidor shouldBe "No se pudo conectar con el servidor"
        }
    }

    "editarRegistro llena el formulario con el registro" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.editarRegistro(registroDeOtroDia.copy(minutos = 150))
            val estado = viewModel.estado.value
            estado.registroId shouldBe 2
            estado.horas shouldBe "2"
            estado.minutos shouldBe "30"
            estado.descripcion shouldBe "Revisión"
        }
    }

    "cambiar el proyecto borra la tarea elegida" {
        val viewModel = crearViewModel(apiConDatos())

        viewModel.onTareaChange(7)
        viewModel.onProyectoChange(1)

        viewModel.estado.value.proyectoId shouldBe 1
        viewModel.estado.value.tareaId shouldBe null
    }

    "los campos del formulario guardan lo escrito" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.onFechaChange(otroDia)
            viewModel.onHorasChange("3")
            viewModel.onMinutosChange("15")
            viewModel.onTipoHoraChange("EXTRA")
            viewModel.onDescripcionChange("x".repeat(250))

            val estado = viewModel.estado.value
            estado.fecha shouldBe otroDia
            estado.horas shouldBe "3"
            estado.minutos shouldBe "15"
            estado.tipoHora shouldBe "EXTRA"
            estado.descripcion.length shouldBe 200
        }
    }

    "sin proyecto ni tarea no se guarda y se marcan los errores" {
        val api = apiConDatos()
        val viewModel = crearViewModel(api)
        viewModel.onHorasChange("2")

        viewModel.guardarRegistro(1)

        viewModel.estado.value.errores.proyecto shouldBe "Elige un proyecto"
        viewModel.estado.value.errores.tarea shouldBe "Elige una tarea"
        coVerify(exactly = 0) { api.crearRegistro(any()) }
    }

    "guardar un registro nuevo hace el POST y avisa" {
        val api = apiConDatos()
        coEvery { api.crearRegistro(any()) } returns registroDeHoy
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.nuevoRegistro(1, proyectoId = 1, tareaId = 7)
            viewModel.onHorasChange("2")
            viewModel.onMinutosChange("0")
            viewModel.guardarRegistro(1)
            advanceUntilIdle()

            viewModel.estado.value.guardado shouldBe true
            viewModel.mensaje.value shouldBe "Registraste 2h 00m en Portal Cliente AFC"
            coVerify { api.crearRegistro(any()) }

            viewModel.limpiarGuardado()
            viewModel.limpiarMensaje()
            viewModel.estado.value.guardado shouldBe false
            viewModel.mensaje.value shouldBe ""
        }
    }

    "corregir un registro hace el PUT" {
        val api = apiConDatos()
        coEvery { api.corregirRegistro(1, any()) } returns registroDeHoy
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.editarRegistro(registroDeHoy)
            viewModel.onHorasChange("3")
            viewModel.guardarRegistro(1)
            advanceUntilIdle()

            viewModel.mensaje.value shouldBe "Guardaste los cambios"
            coVerify { api.corregirRegistro(1, any()) }
        }
    }

    "no deja pasar de 24 horas en el día" {
        val api = apiConDatos()
        coEvery { api.registros(1, hoy, hoy) } returns listOf(registroDeHoy.copy(id = 5, minutos = 23 * 60))
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.nuevoRegistro(1, proyectoId = 1, tareaId = 7)
            viewModel.onHorasChange("2")
            viewModel.guardarRegistro(1)
            advanceUntilIdle()

            viewModel.estado.value.errores.duracion shouldBe "Con este registro superarías 24h en el día"
            viewModel.estado.value.guardando shouldBe false
        }
    }

    "si el servidor falla al guardar se muestra el error" {
        val api = apiConDatos()
        coEvery { api.crearRegistro(any()) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.nuevoRegistro(1, proyectoId = 1, tareaId = 7)
            viewModel.onHorasChange("1")
            viewModel.guardarRegistro(1)
            advanceUntilIdle()

            viewModel.estado.value.errorServidor shouldBe "No se pudo conectar con el servidor"
            viewModel.estado.value.guardando shouldBe false
        }
    }

    "eliminar un registro hace el DELETE y avisa" {
        val api = apiConDatos()
        coEvery { api.borrarRegistro(1) } returns Response.success(Unit)
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.eliminarRegistro(1, 1)
            viewModel.mensaje.value shouldBe "Eliminaste el registro"
        }
    }

    "eliminar desde Corregir vuelve a Hoy" {
        val api = apiConDatos()
        coEvery { api.borrarRegistro(1) } returns Response.success(Unit)
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.editarRegistro(registroDeHoy)
            viewModel.eliminarRegistro(1, 1)
            viewModel.estado.value.guardado shouldBe true
        }
    }

    "si no se puede eliminar avisa sin cerrarse" {
        val api = apiConDatos()
        coEvery { api.borrarRegistro(any()) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.eliminarRegistro(1, 1)
            viewModel.mensaje.value shouldBe "No se pudo conectar con el servidor"

            viewModel.editarRegistro(registroDeOtroDia)
            viewModel.eliminarRegistro(2, 1)
            viewModel.estado.value.errorServidor shouldNotBe null
        }
    }

    "limpiarFormulario deja el formulario vacío" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.editarRegistro(registroDeHoy)
            viewModel.limpiarFormulario()
            viewModel.estado.value.registroId shouldBe null
            viewModel.estado.value.horas shouldBe ""
        }
    }
})
