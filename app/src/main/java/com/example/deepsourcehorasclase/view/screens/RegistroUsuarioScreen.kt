package com.example.deepsourcehorasclase.view.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Practicante
import com.example.deepsourcehorasclase.view.components.BarraVolver
import com.example.deepsourcehorasclase.view.components.BotonCargando
import com.example.deepsourcehorasclase.view.components.CampoTexto
import com.example.deepsourcehorasclase.view.components.MensajeExito
import com.example.deepsourcehorasclase.view.components.TextoError
import com.example.deepsourcehorasclase.viewmodel.RegistroUsuarioViewModel

//Este es el bloque de la pantalla Crear cuenta
@Composable
fun RegistroUsuarioScreen(navController: NavController, viewModel: RegistroUsuarioViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(topBar = { BarraVolver("Crear cuenta") { navController.popBackStack() } }) { innerPadding ->

        //Este es el bloque que cambia del formulario al mensaje de éxito con un fundido
        AnimatedContent(
            targetState = estado.cuentaCreada,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.padding(innerPadding),
            label = "registro"
        ) { creada ->
            if (creada) {
                MensajeExito(
                    titulo = "¡Cuenta creada!",
                    texto = "Ya puedes ingresar con ${estado.correo.trim().lowercase()}.",
                    boton = "Ir a iniciar sesión"
                ) { navController.popBackStack() }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    //Este es el bloque que explica con qué rol parte la cuenta (texto que entrega la clase del rol)
                    Text(
                        "Tu cuenta parte como ${Practicante().nombre}: ${Practicante().descripcion().lowercase()}. " +
                            "El administrador te puede cambiar el rol.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    CampoTexto(estado.nombre, estado.nombreError, "Nombre y apellido", viewModel::onNombreChange,
                        iconoInicio = Icons.Outlined.Person, mostrarOk = true)
                    CampoTexto(estado.correo, estado.correoError, "Correo", viewModel::onCorreoChange,
                        iconoInicio = Icons.Outlined.Email, tipoTeclado = KeyboardType.Email, mostrarOk = true)
                    CampoTexto(estado.cargo, estado.cargoError, "Cargo", viewModel::onCargoChange,
                        iconoInicio = Icons.Outlined.Badge, mostrarOk = true)
                    CampoTexto(estado.clave, estado.claveError, "Contraseña (letras y números)", viewModel::onClaveChange,
                        iconoInicio = Icons.Outlined.Lock, esClave = true)
                    CampoTexto(estado.confirmacion, estado.confirmacionError, "Repite la contraseña", viewModel::onConfirmacionChange,
                        iconoInicio = Icons.Outlined.Lock, esClave = true)

                    estado.mensajeError?.let { TextoError(it) }

                    BotonCargando("Crear cuenta", estado.cargando) { viewModel.registrar() }
                }
            }
        }
    }
}
