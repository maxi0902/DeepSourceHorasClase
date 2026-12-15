package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.LoginRequest
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.remote.ApiUsuarios
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.viewmodel.LoginViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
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

//Este es el bloque de las pruebas del ViewModel del login (como PostViewModelTest de la guía 15)
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    //Este es el bloque que cambia el hilo principal por uno de prueba, porque en las pruebas no hay pantalla
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val luis = Usuario(1, "Luis Gómez", "luis.gomez@deepsource.cl", "DEV", "Desarrollador", 2)

    //Este es el bloque que crea una subclase del ViewModel con la API simulada y sin DataStore
    fun crearViewModel(api: ApiUsuarios): LoginViewModel = object : LoginViewModel(mockk(relaxed = true)) {
        override val repository = UsuarioRepository(api)
        override suspend fun guardarEnSesion(usuario: Usuario) {}
    }

    "con los campos vacíos muestra los dos errores" {
        val viewModel = crearViewModel(mockk())

        viewModel.validarFormulario() shouldBe false
        viewModel.emailError.value shouldBe "Ingresa un correo válido"
        viewModel.passwordError.value shouldBe "Ingresa tu contraseña"
    }

    "un correo sin @ no es válido" {
        val viewModel = crearViewModel(mockk())
        viewModel.onEmailChange("luis.gomez")
        viewModel.onPasswordChange("horas123")

        viewModel.validarFormulario() shouldBe false
        viewModel.emailError.value shouldBe "Ingresa un correo válido"
        viewModel.passwordError.value shouldBe null
    }

    "escribir en un campo borra su error" {
        val viewModel = crearViewModel(mockk())
        viewModel.validarFormulario()

        viewModel.onEmailChange("luis.gomez@deepsource.cl")
        viewModel.onPasswordChange("horas123")

        viewModel.email.value shouldBe "luis.gomez@deepsource.cl"
        viewModel.emailError.value shouldBe null
        viewModel.passwordError.value shouldBe null
    }

    "si el formulario no es válido no llama a la API" {
        val api = mockk<ApiUsuarios>()
        val viewModel = crearViewModel(api)

        viewModel.onLoginClick()

        coVerify(exactly = 0) { api.login(any()) }
    }

    "login correcto deja entrar" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(LoginRequest("luis.gomez@deepsource.cl", "horas123")) } returns luis
        val viewModel = crearViewModel(api)
        viewModel.onEmailChange("luis.gomez@deepsource.cl")
        viewModel.onPasswordChange("horas123")

        runTest {
            viewModel.onLoginClick()
            viewModel.loginExitoso.value shouldBe true
            viewModel.loginMessage.value shouldBe "Ingreso correcto"
            viewModel.isLoading.value shouldBe false
        }
    }

    "el administrador entra directo a Usuarios y los demás a Hoy" {
        val pedro = Usuario(8, "Pedro Soto", "pedro.soto@deepsource.cl", "ADMIN", "Administrador", null)
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(LoginRequest("pedro.soto@deepsource.cl", "horas123")) } returns pedro
        coEvery { api.login(LoginRequest("luis.gomez@deepsource.cl", "horas123")) } returns luis

        runTest {
            val admin = crearViewModel(api)
            admin.onEmailChange("pedro.soto@deepsource.cl")
            admin.onPasswordChange("horas123")
            admin.onLoginClick()
            admin.rutaInicio.value shouldBe "usuarios"

            val dev = crearViewModel(api)
            dev.onEmailChange("luis.gomez@deepsource.cl")
            dev.onPasswordChange("horas123")
            dev.onLoginClick()
            dev.rutaInicio.value shouldBe "hoy"
        }
    }

    "clave incorrecta muestra el error y no deja entrar" {
        val api = mockk<ApiUsuarios>()
        coEvery { api.login(any()) } throws HttpException(Response.error<Usuario>(401, "".toResponseBody()))
        val viewModel = crearViewModel(api)
        viewModel.onEmailChange("luis.gomez@deepsource.cl")
        viewModel.onPasswordChange("otraclave")

        runTest {
            viewModel.onLoginClick()
            viewModel.loginExitoso.value shouldBe false
            viewModel.isError.value shouldBe true
            viewModel.loginMessage.value shouldBe "Correo o contraseña incorrectos"
        }
    }
})
