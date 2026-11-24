package com.example.deepsourcehorasclase

import android.app.Application
import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.local.dao.FeriadoDao
import com.example.deepsourcehorasclase.model.local.entity.FeriadoEntity
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.repository.FeriadoRepository
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.viewmodel.SemanaViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException
import java.time.LocalDate

//Este es el bloque de las pruebas del ViewModel de Semana
@OptIn(ExperimentalCoroutinesApi::class)
class SemanaViewModelTest : StringSpec({

    //Este es el bloque que cambia el hilo principal por uno de prueba, porque en las pruebas no hay pantalla
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    //Este es el bloque de los datos de prueba: una semana pasada con dos registros
    val afc = Proyecto(1, "Portal Cliente AFC", "AFC", 2, 35, "EN_CURSO", "2026-12-31", true, "#9B87F5")
    val tarea = Tarea(7, 1, "Configurar CI/CD en GitLab", "TODO", false, 1)
    val registros = listOf(
        Registro(1, 1, 1, 7, "2026-11-16", 480, "REGULAR", null),
        Registro(2, 1, 1, 7, "2026-11-18", 120, "REGULAR", null)
    )

    //Este es el bloque de una API con esa semana y de Room con un feriado
    fun apiConDatos(): ApiProyectos {
        val api = mockk<ApiProyectos>()
        coEvery { api.registros(1, any(), any()) } returns registros
        coEvery { api.proyectos(null) } returns listOf(afc)
        coEvery { api.tareas(null) } returns listOf(tarea)
        return api
    }

    fun daoConFeriado(): FeriadoDao {
        val dao = mockk<FeriadoDao>()
        coEvery { dao.delAnio(any()) } returns listOf(FeriadoEntity("2026-12-08", "Inmaculada Concepción"))
        return dao
    }

    //Este es el bloque que crea una subclase del ViewModel con la API y Room simulados
    fun crearViewModel(api: ApiProyectos, dao: FeriadoDao = daoConFeriado(), app: Application = mockk(relaxed = true)): SemanaViewModel =
        object : SemanaViewModel(app) {
            override val registroRepository = RegistroRepository(api)
            override val proyectoRepository = ProyectoRepository(api)
            override val feriadoRepository = FeriadoRepository(dao, mockk())
        }

    "cargarSemana arma el gráfico y la tabla por proyecto" {
        val viewModel = crearViewModel(apiConDatos())

        runTest {
            viewModel.cargarSemana(1, "2026-11-16")
            val semana = viewModel.semana.value
            semana.cargando shouldBe false
            semana.dias.first() shouldBe "2026-11-16"
            semana.minutosPorDia shouldBe listOf(480, 0, 120, 0, 0, 0, 0)
            semana.total shouldBe 600
            semana.porProyecto shouldBe mapOf(1 to 600)
            semana.sinFeriados shouldBe false
            semana.esSemanaActual shouldBe false
        }
    }

    "una semana que cruza de año pide los feriados de los dos años" {
        val dao = daoConFeriado()
        val viewModel = crearViewModel(apiConDatos(), dao)

        runTest {
            viewModel.cargarSemana(1, "2026-12-28")
            viewModel.semana.value.dias.last() shouldBe "2027-01-03"
            coVerify { dao.delAnio("2026") }
            coVerify { dao.delAnio("2027") }
        }
    }

    "sin servidor la semana muestra el error" {
        val api = mockk<ApiProyectos>()
        coEvery { api.registros(1, any(), any()) } throws IOException()
        val viewModel = crearViewModel(api)

        runTest {
            viewModel.cargarSemana(1, "2026-11-16")
            viewModel.semana.value.error shouldBe "No se pudo conectar con el servidor"
        }
    }

    "las flechas cambian de semana y no pasan de la actual" {
        val viewModel = crearViewModel(apiConDatos())
        val lunesActual = lunesDeLaSemana(fechaDeHoy())
        val lunesAnterior = LocalDate.parse(lunesActual).minusDays(7).toString()

        runTest {
            viewModel.cargarSemana(1)
            viewModel.semana.value.lunes shouldBe lunesActual

            viewModel.semanaSiguiente(1)
            viewModel.semana.value.lunes shouldBe lunesActual

            viewModel.semanaAnterior(1)
            viewModel.semana.value.lunes shouldBe lunesAnterior

            viewModel.semanaSiguiente(1)
            viewModel.semana.value.lunes shouldBe lunesActual
        }
    }

    "tocar un día lo elige y tocarlo de nuevo lo cierra" {
        val viewModel = crearViewModel(apiConDatos())

        viewModel.elegirDia("2026-11-18")
        viewModel.semana.value.diaElegido shouldBe "2026-11-18"

        viewModel.elegirDia("2026-11-18")
        viewModel.semana.value.diaElegido shouldBe null
    }

    "crearCsv escribe el archivo de la semana" {
        val app = mockk<Application>(relaxed = true)
        every { app.cacheDir } returns tempdir()
        val viewModel = crearViewModel(apiConDatos(), app = app)

        runTest {
            viewModel.cargarSemana(1, "2026-11-16")
            val archivo = viewModel.crearCsv()
            archivo.name shouldBe "semana-2026-11-16.csv"
            archivo.readText() shouldContain "Portal Cliente AFC"
        }
    }
})
