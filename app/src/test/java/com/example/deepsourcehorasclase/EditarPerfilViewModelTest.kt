package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.EditarPerfilViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

//Este es el bloque de las pruebas del ViewModel de Editar perfil
@OptIn(ExperimentalCoroutinesApi::class)
class EditarPerfilViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val luis = Usuario(1, "Luis Gómez", "luis.gomez@deepsource.cl", "DEV", "Desarrollador", 2)

    //Este es el bloque que crea el ViewModel y anota lo que se guardó en la sesión en vez de usar DataStore
    class Prueba(repo: UsuarioRepository) : EditarPerfilViewModel(mockk(relaxed = true)) {
        override val repository = repo
        var guardadoEnSesion: Usuario? = null
        override suspend fun guardarEnSesion(usuario: Usuario) {
            guardadoEnSesion = usuario
        }
    }

    "cargar llena el formulario con los datos actuales" {
        val vm = Prueba(mockk())

        vm.cargar(luis)

        vm.estado.value.nombre shouldBe "Luis Gómez"
        vm.estado.value.cargo shouldBe "Desarrollador"
    }

    "con campos inválidos no guarda" {
        val repo = mockk<UsuarioRepository>()
        val vm = Prueba(repo)
        vm.cargar(luis)
        vm.onNombreChange("Lu")
        vm.onCargoChange("")

        vm.guardar(1)

        vm.estado.value.nombreError shouldBe "Escribe tu nombre (mínimo 3 letras)"
        vm.estado.value.cargoError shouldBe "Escribe tu cargo"
        coVerify(exactly = 0) { repo.actualizarPerfil(any(), any(), any()) }
    }

    "guardar actualiza el servidor y la sesión local" {
        val repo = mockk<UsuarioRepository>()
        val nuevo = luis.copy(nombre = "Luis A. Gómez", cargo = "Tech Lead")
        coEvery { repo.actualizarPerfil(1, "Luis A. Gómez", "Tech Lead") } returns Resultado.Exito(nuevo)
        val vm = Prueba(repo)
        vm.cargar(luis)
        vm.onNombreChange("Luis A. Gómez")
        vm.onCargoChange("Tech Lead")

        vm.guardar(1)

        vm.estado.value.guardado shouldBe true
        vm.guardadoEnSesion shouldBe nuevo
    }

    "si el servidor falla muestra el error y no toca la sesión" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.actualizarPerfil(any(), any(), any()) } returns Resultado.Error("No se pudo conectar con el servidor")
        val vm = Prueba(repo)
        vm.cargar(luis)

        vm.guardar(1)

        vm.estado.value.mensajeError shouldBe "No se pudo conectar con el servidor"
        vm.guardadoEnSesion shouldBe null
    }
})
