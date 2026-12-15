package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.R
import com.example.deepsourcehorasclase.view.components.CampoTexto
import com.example.deepsourcehorasclase.view.theme.DeepSourceHorasTheme
import com.example.deepsourcehorasclase.viewmodel.LoginViewModel

//Este es el bloque que conecta la pantalla con el ViewModel
@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel = viewModel()) {
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isError by viewModel.isError.collectAsState()
    val loginMessage by viewModel.loginMessage.collectAsState()
    val loginExitoso by viewModel.loginExitoso.collectAsState()
    val rutaInicio by viewModel.rutaInicio.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()

    //Este es el bloque que pasa a la primera pantalla del rol cuando el login sale bien
    LaunchedEffect(loginExitoso) {
        if (loginExitoso) {
            navController.navigate(rutaInicio) {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    LoginScreen(
        email = email,
        password = password,
        isLoading = isLoading,
        isError = isError,
        loginMessage = loginMessage,
        emailError = emailError,
        passwordError = passwordError,
        onEmailChange = { viewModel.onEmailChange(email = it) },
        onPasswordChange = { viewModel.onPasswordChange(password = it) },
        onLoginClick = { viewModel.onLoginClick() },
        onCrearCuenta = { navController.navigate("crear-cuenta") },
        onOlvideClave = { navController.navigate("recuperar-clave") }
    )
}

//Este es el bloque que dibuja la pantalla de login
@Composable
fun LoginScreen(
    email: String,
    password: String,
    isLoading: Boolean,
    isError: Boolean,
    loginMessage: String,
    emailError: String?,
    passwordError: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onCrearCuenta: () -> Unit = {},
    onOlvideClave: () -> Unit = {}
) {
    Scaffold { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            //Este es el bloque del logo
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "DeepSource",
                    style = MaterialTheme.typography.titleLarge)
            }

            //Este es el bloque de los textos y el formulario
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Registro\nde horas",
                    style = MaterialTheme.typography.displaySmall)

                Text(text = "Entra con la misma cuenta que usas en la plataforma de DeepSource.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp))

                //Este es el bloque de los campos correo y contraseña (con ícono y mensaje si hay error)
                CampoTexto(
                    valor = email,
                    error = emailError,
                    label = "Correo",
                    onChange = onEmailChange,
                    iconoInicio = Icons.Outlined.Email,
                    tipoTeclado = KeyboardType.Email
                )
                CampoTexto(
                    valor = password,
                    error = passwordError,
                    label = "Contraseña",
                    onChange = onPasswordChange,
                    iconoInicio = Icons.Outlined.Lock,
                    esClave = true
                )

                //Este es el bloque del enlace para recuperar la contraseña
                TextButton(onClick = onOlvideClave, modifier = Modifier.align(Alignment.End)) {
                    Text("¿Olvidaste tu contraseña?")
                }

                //Este es el bloque del mensaje del login
                if (loginMessage.isNotEmpty()) {
                    Text(text = loginMessage,
                        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                }

                //Este es el bloque del botón Ingresar
                Button(
                    onClick = onLoginClick,
                    enabled = !isLoading,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(text = "Ingresar", style = MaterialTheme.typography.titleMedium)
                    }
                }

                //Este es el bloque del enlace para crear una cuenta
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("¿No tienes cuenta?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = onCrearCuenta) { Text("Crear cuenta") }
                }
            }
        }
    }
}

//Este es el bloque de la vista previa
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    DeepSourceHorasTheme {
        LoginScreen(
            email = "",
            password = "",
            isLoading = false,
            isError = false,
            loginMessage = "",
            emailError = null,
            passwordError = null,
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {}
        )
    }
}
