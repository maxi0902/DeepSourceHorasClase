package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.RegistroUsuarioViewModel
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

//Este es el bloque de las pruebas del ViewModel de Crear cuenta
@OptIn(ExperimentalCoroutinesApi::class)
class RegistroUsuarioViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val sofia = Usuario(7, "Sofía Rojas", "sofia.rojas@deepsource.cl", "PRACTICANTE", "Practicante", null)

    fun crearViewModel(repo: UsuarioRepository): RegistroUsuarioViewModel = object : RegistroUsuarioViewModel(mockk(relaxed = true)) {
        override val repository = repo
    }

    fun llenar(vm: RegistroUsuarioViewModel, confirmacion: String = "horas123") {
        vm.onNombreChange("Sofía Rojas")
        vm.onCorreoChange("sofia.rojas@deepsource.cl")
        vm.onCargoChange("Practicante")
        vm.onClaveChange("horas123")
        vm.onConfirmacionChange(confirmacion)
    }

    "con el formulario vacío marca los 5 errores y no llama al servidor" {
        val repo = mockk<UsuarioRepository>()
        val vm = crearViewModel(repo)

        vm.registrar()

        val e = vm.estado.value
        e.nombreError shouldBe "Escribe tu nombre (mínimo 3 letras)"
        e.correoError shouldBe "Ingresa un correo válido"
        e.cargoError shouldBe "Escribe tu cargo"
        e.claveError shouldBe "Mínimo 6 caracteres"
        e.confirmacionError shouldBe "Las contraseñas no coinciden"
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any()) }
    }

    "escribir en un campo borra solo su error" {
        val vm = crearViewModel(mockk())
        vm.validarFormulario()

        vm.onNombreChange("Sofía")

        vm.estado.value.nombreError shouldBe null
        vm.estado.value.correoError shouldBe "Ingresa un correo válido"
    }

    "si las claves no coinciden no se envía" {
        val repo = mockk<UsuarioRepository>()
        val vm = crearViewModel(repo)
        llenar(vm, confirmacion = "horas124")

        vm.registrar()

        vm.estado.value.confirmacionError shouldBe "Las contraseñas no coinciden"
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any()) }
    }

    "con todo bien crea la cuenta" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.registrar("Sofía Rojas", "sofia.rojas@deepsource.cl", "horas123", "Practicante") } returns Resultado.Exito(sofia)
        val vm = crearViewModel(repo)
        llenar(vm)

        vm.registrar()

        vm.estado.value.cuentaCreada shouldBe true
        vm.estado.value.cargando shouldBe false
    }

    "si el correo ya existe muestra el mensaje del servidor" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.registrar(any(), any(), any(), any()) } returns Resultado.Error("Ese correo ya tiene una cuenta")
        val vm = crearViewModel(repo)
        llenar(vm)

        vm.registrar()

        vm.estado.value.cuentaCreada shouldBe false
        vm.estado.value.mensajeError shouldBe "Ese correo ya tiene una cuenta"
    }
})
