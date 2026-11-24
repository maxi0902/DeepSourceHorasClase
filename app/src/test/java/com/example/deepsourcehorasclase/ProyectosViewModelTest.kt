package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.remote.ApiUsuarios
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.ProyectosViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

//Este es el bloque de las pruebas del ViewModel de Proyectos y del Detalle
@OptIn(ExperimentalCoroutinesApi::class)
class ProyectosViewModelTest : StringSpec({

    //Este es el bloque que cambia el hilo principal por uno de prueba, porque en las pruebas no hay pantalla
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    //Este es el bloque de los datos de prueba
    val hoy = fechaDeHoy()
    val afc = Proyecto(1, "Portal Cliente AFC", "AFC", 2, 35, "EN_CURSO", "2026-12-31", true, "#9B87F5")
    val bambu = Proyecto(2, "Integraciones Bambú", "Bambú", 2, 20, "EN_CURSO", "2026-12-31", false, "#4FB7A8")
    val ana = Usuario(2, "Ana Pérez", "ana.perez@deepsource.cl", "LEADER", "Líder de proyecto", null)
    val tareas = listOf(
        Tarea(7, 1, "Configurar CI/CD en GitLab", "TODO", false, 1),
        Tarea(8, 1, "Migrar endpoints a v2", "BACKLOG", false, null),
        Tarea(9, 1, "Documentar endpoints", "DONE", false, null),
        Tarea(10, 1, "Revisar issues", "DOING", false, 3)
    )
    val registros = listOf(
        Registro(1, 1, 1, 7, hoy, 120, "REGULAR", null),
        Registro(2, 1, 2, 11, hoy, 60, "REGULAR", null)
    )

    //Este es el bloque que crea una subclase del ViewModel con las APIs simuladas
    fun crearViewModel(api: ApiProyectos, apiUsuarios: ApiUsuarios = mockk()): ProyectosViewModel =
        object : ProyectosViewModel(mockk(relaxed = true)) {
            override val proyectoRepository = ProyectoRepository(api)
            override val registroRepository = RegistroRepository(api)
            override val usuarioRepository = UsuarioRepository(apiUsuarios)
        }

    //Este es el bloque de una API que entrega el proyecto, sus tareas y los registros de Luis
    fun apiConDatos(): ApiProyectos {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyectos(1) } returns listOf(afc, bambu)
        coEvery { api.proyecto(1) } returns afc
        coEvery { api.tareas(1) } returns tareas
        coEvery { api.registros(1, any(), any()) } returns registros
        return api
    }

    "cargarProyectos trae los proyectos y las horas de la semana" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.cargarProyectos(1)
            viewModel.lista.value.cargando shouldBe false
            viewModel.lista.value.proyectos shouldBe listOf(afc, bambu)
            viewModel.lista.value.horasSemana shouldBe mapOf(1 to 120, 2 to 60)
        }
    }

    "sin servidor muestra el error en la lista" {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyectos(1) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.cargarProyectos(1)
            viewModel.lista.value.cargando shouldBe false
            viewModel.lista.value.error shouldBe "No se pudo conectar con el servidor"
        }
    }

    "el buscador y el filtro quedan guardados" {
        val viewModel = crearViewModel(mockk())

        viewModel.onBusquedaChange("bambú")
        viewModel.onFiltroChange("RETRASADO")

        viewModel.lista.value.busqueda shouldBe "bambú"
        viewModel.lista.value.filtro shouldBe "RETRASADO"
    }

    "cargarDetalle separa mis tareas de las disponibles" {
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.usuario(2) } returns ana
        val viewModel = crearViewModel(apiConDatos(), apiUsuarios)

        runTest {
            viewModel.cargarDetalle(1, 1)
            val detalle = viewModel.detalle.value
            detalle.proyecto shouldBe afc
            detalle.lider shouldBe "Ana Pérez"
            detalle.misTareas.map { it.id } shouldBe listOf(7)
            detalle.disponibles.map { it.id } shouldBe listOf(8)
            detalle.horasPorTarea shouldBe mapOf(7 to 120)
            detalle.horasSemana shouldBe 120
        }
    }

    "si ms-usuarios está apagado el líder sale con un guion" {
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.usuario(2) } throws IOException()
        val viewModel = crearViewModel(apiConDatos(), apiUsuarios)

        runTest {
            viewModel.cargarDetalle(1, 1)
            viewModel.detalle.value.lider shouldBe "—"
            viewModel.detalle.value.error shouldBe null
        }
    }

    "sin ms-proyectos el detalle muestra el error" {
        val api = mockk<ApiProyectos>()
        coEvery { api.proyecto(1) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.cargarDetalle(1, 1)
            viewModel.detalle.value.error shouldBe "No se pudo conectar con el servidor"
        }
    }

    "tomar una tarea disponible avisa con su nombre" {
        val api = apiConDatos()
        coEvery { api.tomarTarea(8, 1) } returns Tarea(8, 1, "Migrar endpoints a v2", "TODO", false, 1)
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.usuario(2) } returns ana
        val viewModel = crearViewModel(api, apiUsuarios)

        runTest {
            viewModel.cargarDetalle(1, 1)
            viewModel.tomarTarea(8, 1)
            viewModel.detalle.value.tomando shouldBe false
            viewModel.detalle.value.mensaje shouldBe "Tomaste «Migrar endpoints a v2»"

            viewModel.limpiarMensaje()
            viewModel.detalle.value.mensaje shouldBe ""
        }
    }

    "si otra persona ya la tomó, el 409 se muestra como aviso" {
        val api = apiConDatos()
        coEvery { api.tomarTarea(8, 1) } throws HttpException(Response.error<Tarea>(409, "".toResponseBody()))
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.usuario(2) } returns ana
        val viewModel = crearViewModel(api, apiUsuarios)

        runTest {
            viewModel.cargarDetalle(1, 1)
            viewModel.tomarTarea(8, 1)
            viewModel.detalle.value.mensaje shouldBe "Otra persona ya tomó esta tarea"
        }
    }

    "tomar una tarea sin servidor avisa que no hay conexión" {
        val api = apiConDatos()
        coEvery { api.tomarTarea(8, 1) } throws IOException()
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.usuario(2) } returns ana
        val viewModel = crearViewModel(api, apiUsuarios)

        runTest {
            viewModel.cargarDetalle(1, 1)
            viewModel.tomarTarea(8, 1)
            viewModel.detalle.value.mensaje shouldBe "No se pudo conectar con el servidor"
        }
    }
})
