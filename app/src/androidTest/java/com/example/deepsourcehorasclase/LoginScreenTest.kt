package com.example.deepsourcehorasclase

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.deepsourcehorasclase.view.screens.LoginScreen
import com.example.deepsourcehorasclase.view.theme.DeepSourceHorasTheme
import org.junit.Rule
import org.junit.Test

//Este es el bloque de la prueba de la pantalla de login (como PostScreenTest de la guía 15)
class LoginScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun el_login_muestra_el_logo_y_el_boton_ingresar() {
        //Este es el bloque que dibuja la pantalla con los campos vacíos
        composeRule.setContent {
            DeepSourceHorasTheme {
                LoginScreen(
                    email = "", password = "", isLoading = false, isError = false, loginMessage = "",
                    emailError = null, passwordError = null,
                    onEmailChange = {}, onPasswordChange = {}, onLoginClick = {}
                )
            }
        }

        //Este es el bloque que revisa que se vean el logo y el botón
        composeRule.onNodeWithText("DeepSource").assertIsDisplayed()
        composeRule.onNodeWithText("Ingresar").assertIsDisplayed()
    }

    @Test
    fun los_errores_del_formulario_aparecen_en_pantalla() {
        //Este es el bloque que dibuja la pantalla con los errores que entrega el ViewModel
        composeRule.setContent {
            DeepSourceHorasTheme {
                LoginScreen(
                    email = "luis", password = "", isLoading = false, isError = false, loginMessage = "",
                    emailError = "Ingresa un correo válido", passwordError = "Ingresa tu contraseña",
                    onEmailChange = {}, onPasswordChange = {}, onLoginClick = {}
                )
            }
        }

        //Este es el bloque que revisa que los dos mensajes se muestren
        composeRule.onNodeWithText("Ingresa un correo válido").assertIsDisplayed()
        composeRule.onNodeWithText("Ingresa tu contraseña").assertIsDisplayed()
    }
}
