package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Lider
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.Trabajador
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.UsuariosViewModel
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

//Este es el bloque de las pruebas del ViewModel de Usuarios (administrador)
@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val luis = Usuario(1, "Luis Gómez", "luis.gomez@deepsource.cl", "DEV", "Desarrollador", 2)
    val sofia = Usuario(7, "Sofía Rojas", "sofia.rojas@deepsource.cl", "PRACTICANTE", "Practicante", 2)
    val pedro = Usuario(8, "Pedro Soto", "pedro.soto@deepsource.cl", "ADMIN", "Administrador", null)

    fun crearViewModel(repo: UsuarioRepository): UsuariosViewModel = object : UsuariosViewModel(mockk(relaxed = true)) {
        override val repository = repo
    }

    fun repoConLista(): UsuarioRepository {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listar() } returns Resultado.Exito(listOf(luis, sofia, pedro))
        return repo
    }

    "cargar trae todas las cuentas" {
        val vm = crearViewModel(repoConLista())

        vm.cargar()

        vm.estado.value.cargando shouldBe false
        vm.estado.value.usuarios.size shouldBe 3
    }

    "si falla la carga muestra el error" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listar() } returns Resultado.Error("No se pudo conectar con el servidor")
        val vm = crearViewModel(repo)

        vm.cargar()

        vm.estado.value.error shouldBe "No se pudo conectar con el servidor"
    }

    "el filtro muestra solo las cuentas de ese rol" {
        val vm = crearViewModel(repoConLista())
        vm.cargar()

        vm.filtrar("PRACTICANTE")
        vm.estado.value.visibles shouldBe listOf(sofia)

        vm.filtrar(null)
        vm.estado.value.visibles.size shouldBe 3
    }

    "cambiar el rol reemplaza a la persona en la lista y avisa" {
        val repo = repoConLista()
        coEvery { repo.cambiarRol(7, "DEV") } returns Resultado.Exito(sofia.copy(perfil = "DEV"))
        val vm = crearViewModel(repo)
        vm.cargar()

        vm.cambiarRol(sofia, Trabajador())

        vm.estado.value.usuarios.first { it.id == 7 }.perfil shouldBe "DEV"
        vm.estado.value.mensaje shouldBe "Sofía Rojas ahora es Trabajador"
    }

    "elegir el mismo rol no llama al servidor" {
        val repo = repoConLista()
        val vm = crearViewModel(repo)
        vm.cargar()

        vm.cambiarRol(luis, Trabajador())

        coVerify(exactly = 0) { repo.cambiarRol(any(), any()) }
    }

    "si falla el cambio de rol muestra el error" {
        val repo = repoConLista()
        coEvery { repo.cambiarRol(any(), any()) } returns Resultado.Error("Esa cuenta ya no existe")
        val vm = crearViewModel(repo)
        vm.cargar()

        vm.cambiarRol(luis, Lider())

        vm.estado.value.mensaje shouldBe "Esa cuenta ya no existe"
    }

    "borrar saca a la persona de la lista" {
        val repo = repoConLista()
        coEvery { repo.eliminar(7) } returns Resultado.Exito(Unit)
        val vm = crearViewModel(repo)
        vm.cargar()

        vm.eliminar(sofia, adminId = 8)

        vm.estado.value.usuarios.map { it.id } shouldBe listOf(1, 8)
        vm.estado.value.mensaje shouldBe "Cuenta de Sofía Rojas borrada"
    }

    "el administrador no se puede borrar a sí mismo" {
        val repo = repoConLista()
        val vm = crearViewModel(repo)
        vm.cargar()

        vm.eliminar(pedro, adminId = 8)

        vm.estado.value.mensaje shouldBe "No puedes borrar tu propia cuenta"
        coVerify(exactly = 0) { repo.eliminar(any()) }
    }

    "si falla el borrado la persona sigue en la lista" {
        val repo = repoConLista()
        coEvery { repo.eliminar(any()) } returns Resultado.Error("Esa cuenta ya no existe")
        val vm = crearViewModel(repo)
        vm.cargar()

        vm.eliminar(sofia, adminId = 8)

        vm.estado.value.usuarios.size shouldBe 3
        vm.mensajeMostrado()
        vm.estado.value.mensaje shouldBe null
    }
})
