package com.example.deepsourcehorasclase

import android.net.Uri
import com.example.deepsourcehorasclase.viewmodel.PerfilViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

//Este es el bloque de las pruebas del ViewModel del perfil: la foto y el mensaje animado
@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest : StringSpec({

    //Este es el bloque que cambia el hilo principal por uno de prueba, porque en las pruebas no hay pantalla
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "elegir una foto la muestra y el mensaje se va a los 2 segundos" {
        val viewModel = PerfilViewModel(mockk(relaxed = true))
        val foto = mockk<Uri>()

        runTest {
            viewModel.onFotoElegida(foto)
            viewModel.foto.value shouldBe foto
            viewModel.mostrarMensaje.value shouldBe true

            advanceUntilIdle()
            viewModel.mostrarMensaje.value shouldBe false
        }
    }

    "si se cancela la galería o la cámara no cambia nada" {
        val viewModel = PerfilViewModel(mockk(relaxed = true))

        viewModel.onFotoElegida(null)
        viewModel.onFotoTomada(false)
        viewModel.onFotoTomada(true)

        viewModel.foto.value shouldBe null
        viewModel.mostrarMensaje.value shouldBe false
    }
})
