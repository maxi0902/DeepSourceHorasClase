package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.remote.ApiUsuarios
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.EquipoViewModel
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
import java.io.IOException

//Este es el bloque de las pruebas del ViewModel de Equipo
@OptIn(ExperimentalCoroutinesApi::class)
class EquipoViewModelTest : StringSpec({

    //Este es el bloque que cambia el hilo principal por uno de prueba, porque en las pruebas no hay pantalla
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    //Este es el bloque de los datos de prueba: Luis registró hoy y Camila no
    val hoy = fechaDeHoy()
    val lunes = lunesDeLaSemana(hoy)
    val otroDia = if (hoy == lunes) diasDeLaSemana(lunes)[1] else lunes
    val luis = Usuario(1, "Luis Gómez", "luis.gomez@deepsource.cl", "DEV", "Desarrollador", 2)
    val camila = Usuario(3, "Camila Torres", "camila.torres@deepsource.cl", "DEV", "Desarrolladora", 2)

    //Este es el bloque que crea una subclase del ViewModel con las dos APIs simuladas
    fun crearViewModel(apiUsuarios: ApiUsuarios, api: ApiProyectos): EquipoViewModel =
        object : EquipoViewModel(mockk(relaxed = true)) {
            override val usuarioRepository = UsuarioRepository(apiUsuarios)
            override val registroRepository = RegistroRepository(api)
        }

    "cargarEquipo suma las horas de cada integrante" {
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.equipo(2) } returns listOf(luis, camila)
        val api = mockk<ApiProyectos>()
        coEvery { api.registros(1, any(), any()) } returns listOf(
            Registro(1, 1, 1, 7, hoy, 60, "REGULAR", null),
            Registro(2, 1, 1, 7, otroDia, 120, "REGULAR", null)
        )
        coEvery { api.registros(3, any(), any()) } returns emptyList()
        val viewModel = crearViewModel(apiUsuarios, api)

        runTest {
            viewModel.cargarEquipo(2)
            val filas = viewModel.equipo.value.filas
            filas.size shouldBe 2
            filas[0].minutosSemana shouldBe 180
            filas[0].minutosHoy shouldBe 60
            filas[1].minutosHoy shouldBe 0
        }
    }

    "sin servidor Equipo muestra el error" {
        val apiUsuarios = mockk<ApiUsuarios>()
        coEvery { apiUsuarios.equipo(2) } throws IOException()
        val viewModel = crearViewModel(apiUsuarios, mockk())

        runTest {
            viewModel.cargarEquipo(2)
            viewModel.equipo.value.cargando shouldBe false
            viewModel.equipo.value.error shouldBe "No se pudo conectar con el servidor"
        }
    }
})
