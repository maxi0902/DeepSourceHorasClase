package com.example.deepsourcehorasclase.view.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.view.components.BarraVolver
import com.example.deepsourcehorasclase.view.components.BotonCargando
import com.example.deepsourcehorasclase.view.components.CampoTexto
import com.example.deepsourcehorasclase.view.components.TextoError
import com.example.deepsourcehorasclase.viewmodel.EditarPerfilViewModel

//Este es el bloque de la pantalla Editar perfil
@Composable
fun EditarPerfilScreen(navController: NavController, usuario: Usuario, viewModel: EditarPerfilViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()

    //Este es el bloque que llena el formulario una sola vez con los datos de la sesión
    LaunchedEffect(usuario.id) { viewModel.cargar(usuario) }

    Scaffold(topBar = { BarraVolver("Editar perfil") { navController.popBackStack() } }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampoTexto(estado.nombre, estado.nombreError, "Nombre y apellido", viewModel::onNombreChange,
                iconoInicio = Icons.Outlined.Person, mostrarOk = true)
            CampoTexto(estado.cargo, estado.cargoError, "Cargo", viewModel::onCargoChange,
                iconoInicio = Icons.Outlined.Badge, mostrarOk = true)

            //Este es el bloque de los datos que no se cambian aquí: el correo y el rol (el rol lo cambia el administrador)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))
            Text("Correo", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(usuario.correo, style = MaterialTheme.typography.bodyLarge)
            Text("Rol", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp))
            Text("${usuario.rol.nombre}: ${usuario.rol.descripcion()}", style = MaterialTheme.typography.bodyLarge)

            estado.mensajeError?.let { TextoError(it) }

            //Este es el bloque del aviso animado cuando se guardó
            AnimatedVisibility(
                visible = estado.guardado,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Text("¡Perfil actualizado!", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 8.dp))
            }

            BotonCargando("Guardar cambios", estado.cargando) { viewModel.guardar(usuario.id) }
        }
    }
}
