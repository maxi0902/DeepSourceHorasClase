package com.example.deepsourcehorasclase.view.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.iniciales
import com.example.deepsourcehorasclase.view.components.BarraInferior
import com.example.deepsourcehorasclase.view.components.ImagenInteligente
import com.example.deepsourcehorasclase.viewmodel.AjustesViewModel
import com.example.deepsourcehorasclase.viewmodel.PerfilViewModel
import com.example.deepsourcehorasclase.viewmodel.SesionViewModel
import kotlinx.coroutines.launch

//Este es el bloque de la pantalla Perfil
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    navController: NavController,
    viewModel: PerfilViewModel,
    ajustesViewModel: AjustesViewModel,
    sesionViewModel: SesionViewModel
) {
    val usuario by sesionViewModel.usuario.collectAsState()
    val foto by viewModel.foto.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()
    val modoOscuro by ajustesViewModel.modoOscuro.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    //Este es el bloque que abre la galería con el Photo Picker
    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onFotoElegida(uri)
    }

    //Este es el bloque que abre la cámara
    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        viewModel.onFotoTomada(exito)
    }

    //Este es el bloque que pide el permiso de la cámara
    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            lanzadorCamara.launch(viewModel.crearUriParaCamara())
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Sin cámara, elige una foto de la galería")
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Perfil") }) },
        bottomBar = { BarraInferior(navController, "perfil", usuario?.perfil == "LEADER") },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            //Este es el bloque de la foto y los datos de quien inició sesión
            usuario?.let {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    ImagenInteligente(foto = foto, iniciales = iniciales(it.nombre))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = it.nombre, style = MaterialTheme.typography.titleLarge)
                        Text(text = it.correo, style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "${it.cargo} · ${it.perfil}", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            //Este es el bloque del mensaje animado
            AnimatedVisibility(visible = mostrarMensaje) {
                Text(
                    text = "¡Foto actualizada!",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            //Este es el bloque de los botones de galería y cámara
            Text("Foto de perfil", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp, bottom = 12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { lanzadorGaleria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Galería")
                }
                OutlinedButton(
                    onClick = { lanzadorPermiso.launch(Manifest.permission.CAMERA) },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cámara")
                }
            }

            //Este es el bloque del Switch del modo oscuro
            Text("Apariencia", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 32.dp, bottom = 4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Modo oscuro", style = MaterialTheme.typography.bodyLarge)
                    Text(if (modoOscuro) "Activado" else "Desactivado", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = modoOscuro,
                    onCheckedChange = { ajustesViewModel.cambiarModoOscuro(it) }
                )
            }

            //Este es el bloque del botón Cerrar sesión: borra la sesión y vuelve al Login
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(top = 8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        sesionViewModel.cerrarSesion()
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null,
                    tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(24.dp))
                Text("Cerrar sesión", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
