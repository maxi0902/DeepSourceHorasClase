package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.RecuperarClaveViewModel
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

//Este es el bloque de las pruebas del ViewModel de Recuperar contraseña
@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarClaveViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun crearViewModel(repo: UsuarioRepository): RecuperarClaveViewModel = object : RecuperarClaveViewModel(mockk(relaxed = true)) {
        override val repository = repo
    }

    "un correo inválido no pide el código" {
        val repo = mockk<UsuarioRepository>()
        val vm = crearViewModel(repo)
        vm.onCorreoChange("sofia")

        vm.pedirCodigo()

        vm.estado.value.correoError shouldBe "Ingresa un correo válido"
        coVerify(exactly = 0) { repo.pedirCodigo(any()) }
    }

    "con un correo que existe pasa al paso 2 y guarda el código" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.pedirCodigo("sofia.rojas@deepsource.cl") } returns Resultado.Exito("123456")
        val vm = crearViewModel(repo)
        vm.onCorreoChange("sofia.rojas@deepsource.cl")

        vm.pedirCodigo()

        vm.estado.value.paso shouldBe 2
        vm.estado.value.codigoEnviado shouldBe "123456"
    }

    "si el correo no existe se queda en el paso 1 con el mensaje" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.pedirCodigo(any()) } returns Resultado.Error("No hay una cuenta con ese correo")
        val vm = crearViewModel(repo)
        vm.onCorreoChange("nadie@deepsource.cl")

        vm.pedirCodigo()

        vm.estado.value.paso shouldBe 1
        vm.estado.value.mensajeError shouldBe "No hay una cuenta con ese correo"
    }

    "el campo del código solo acepta 6 números" {
        val vm = crearViewModel(mockk())

        vm.onCodigoChange("12a34567")

        vm.estado.value.codigo shouldBe "123456"
    }

    "en el paso 2 valida antes de enviar" {
        val repo = mockk<UsuarioRepository>()
        val vm = crearViewModel(repo)
        vm.onCodigoChange("12")
        vm.onClaveChange("abc")

        vm.restablecer()

        vm.estado.value.codigoError shouldBe "El código tiene 6 números"
        vm.estado.value.claveError shouldBe "Mínimo 6 caracteres"
        vm.estado.value.confirmacionError shouldBe "Las contraseñas no coinciden"
        coVerify(exactly = 0) { repo.restablecerClave(any(), any(), any()) }
    }

    "con el código correcto cambia la contraseña" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.pedirCodigo(any()) } returns Resultado.Exito("123456")
        coEvery { repo.restablecerClave("sofia.rojas@deepsource.cl", "123456", "nueva123") } returns Resultado.Exito(Unit)
        val vm = crearViewModel(repo)
        vm.onCorreoChange("sofia.rojas@deepsource.cl")
        vm.pedirCodigo()
        vm.onCodigoChange("123456")
        vm.onClaveChange("nueva123")
        vm.onConfirmacionChange("nueva123")

        vm.restablecer()

        vm.estado.value.claveCambiada shouldBe true
    }

    "con el código malo muestra el error y no cambia" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.restablecerClave(any(), any(), any()) } returns Resultado.Error("El código no es correcto o ya venció")
        val vm = crearViewModel(repo)
        vm.onCorreoChange("sofia.rojas@deepsource.cl")
        vm.onCodigoChange("000000")
        vm.onClaveChange("nueva123")
        vm.onConfirmacionChange("nueva123")

        vm.restablecer()

        vm.estado.value.claveCambiada shouldBe false
        vm.estado.value.mensajeError shouldBe "El código no es correcto o ya venció"
    }

    "volver al paso 1 mantiene el correo y borra lo demás" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.pedirCodigo(any()) } returns Resultado.Exito("123456")
        val vm = crearViewModel(repo)
        vm.onCorreoChange("sofia.rojas@deepsource.cl")
        vm.pedirCodigo()

        vm.volverAlPaso1()

        vm.estado.value.paso shouldBe 1
        vm.estado.value.correo shouldBe "sofia.rojas@deepsource.cl"
        vm.estado.value.codigoEnviado shouldBe null
    }
})
