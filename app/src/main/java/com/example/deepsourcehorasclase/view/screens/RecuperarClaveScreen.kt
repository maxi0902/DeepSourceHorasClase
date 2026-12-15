package com.example.deepsourcehorasclase.view.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.view.components.BarraVolver
import com.example.deepsourcehorasclase.view.components.BotonCargando
import com.example.deepsourcehorasclase.view.components.CampoTexto
import com.example.deepsourcehorasclase.view.components.MensajeExito
import com.example.deepsourcehorasclase.view.components.TextoError
import com.example.deepsourcehorasclase.viewmodel.RecuperarClaveViewModel

//Este es el bloque de la pantalla Recuperar contraseña (2 pasos que se deslizan)
@Composable
fun RecuperarClaveScreen(navController: NavController, viewModel: RecuperarClaveViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()
    val pantalla = if (estado.claveCambiada) 3 else estado.paso

    Scaffold(topBar = { BarraVolver("Recuperar contraseña") { navController.popBackStack() } }) { innerPadding ->

        //Este es el bloque de la animación entre pasos: el nuevo entra desde la derecha
        AnimatedContent(
            targetState = pantalla,
            transitionSpec = {
                (slideInHorizontally { ancho -> ancho } + fadeIn()) togetherWith
                    (slideOutHorizontally { ancho -> -ancho } + fadeOut())
            },
            modifier = Modifier.padding(innerPadding),
            label = "pasos-recuperar"
        ) { paso ->
            when (paso) {
                3 -> MensajeExito(
                    titulo = "Contraseña cambiada",
                    texto = "Ya puedes ingresar con tu contraseña nueva.",
                    boton = "Ir a iniciar sesión"
                ) { navController.popBackStack() }

                1 -> Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Escribe el correo de tu cuenta y te enviaremos un código de 6 números.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp))
                    CampoTexto(estado.correo, estado.correoError, "Correo", viewModel::onCorreoChange,
                        iconoInicio = Icons.Outlined.Email, tipoTeclado = KeyboardType.Email)
                    estado.mensajeError?.let { TextoError(it) }
                    BotonCargando("Enviar código", estado.cargando) { viewModel.pedirCodigo() }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    //Este es el bloque del código de prueba: no tenemos servidor de correo, así que se muestra aquí
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.padding(end = 12.dp))
                            Column {
                                Text("Código para ${estado.correo.trim().lowercase()}", style = MaterialTheme.typography.bodyMedium)
                                Text(estado.codigoEnviado ?: "", style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold)
                                Text("En una app publicada llegaría por correo. Vence en 15 minutos.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    CampoTexto(estado.codigo, estado.codigoError, "Código", viewModel::onCodigoChange,
                        iconoInicio = Icons.Outlined.Pin, tipoTeclado = KeyboardType.NumberPassword, mostrarOk = true)
                    CampoTexto(estado.clave, estado.claveError, "Contraseña nueva", viewModel::onClaveChange,
                        iconoInicio = Icons.Outlined.Lock, esClave = true)
                    CampoTexto(estado.confirmacion, estado.confirmacionError, "Repite la contraseña", viewModel::onConfirmacionChange,
                        iconoInicio = Icons.Outlined.Lock, esClave = true)
                    estado.mensajeError?.let { TextoError(it) }
                    BotonCargando("Cambiar contraseña", estado.cargando) { viewModel.restablecer() }
                    TextButton(onClick = { viewModel.volverAlPaso1() }) { Text("Usar otro correo") }
                }
            }
        }
    }
}
