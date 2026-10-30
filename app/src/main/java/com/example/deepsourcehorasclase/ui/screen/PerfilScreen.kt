package com.example.deepsourcehorasclase.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.ui.components.BarraInferior
import com.example.deepsourcehorasclase.ui.components.ImagenInteligente
import com.example.deepsourcehorasclase.ui.viewmodel.AjustesViewModel
import com.example.deepsourcehorasclase.ui.viewmodel.PerfilViewModel

//Este es el bloque de la pantalla Perfil
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    navController: NavController,
    viewModel: PerfilViewModel,
    ajustesViewModel: AjustesViewModel
) {
    val foto by viewModel.foto.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()
    val modoOscuro by ajustesViewModel.modoOscuro.collectAsState()

    //Este es el bloque que abre la galería
    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.onFotoElegida(uri)
    }

    //Este es el bloque que abre la cámara
    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        viewModel.onFotoTomada(exito)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Perfil") }) },
        bottomBar = { BarraInferior(navController, "perfil") }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            //Este es el bloque de la foto de perfil
            ImagenInteligente(foto = foto)

            Spacer(modifier = Modifier.height(24.dp))

            //Este es el bloque de los botones de galería y cámara
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { lanzadorGaleria.launch("image/*") }) {
                    Text("Galería")
                }
                Button(onClick = { lanzadorCamara.launch(viewModel.crearUriParaCamara()) }) {
                    Text("Cámara")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            //Este es el bloque del Switch del modo oscuro
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Modo oscuro", modifier = Modifier.weight(1f))
                Switch(
                    checked = modoOscuro,
                    onCheckedChange = { ajustesViewModel.cambiarModoOscuro(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            //Este es el bloque del mensaje animado
            AnimatedVisibility(visible = mostrarMensaje) {
                Text(
                    text = "¡Foto actualizada!",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
