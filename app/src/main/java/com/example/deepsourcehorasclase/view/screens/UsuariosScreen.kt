package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Rol
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.view.components.BarraInferior
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.viewmodel.UsuariosViewModel

//Este es el bloque de la pantalla Usuarios: solo la ve el administrador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(navController: NavController, viewModel: UsuariosViewModel, admin: Usuario) {
    val estado by viewModel.estado.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var porBorrar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }

    //Este es el bloque que muestra los mensajes del ViewModel en un Snackbar
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Usuarios") }) },
        bottomBar = { BarraInferior(navController, "usuarios", admin.rol) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {

            //Este es el bloque de los filtros por rol
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = estado.filtro == null, onClick = { viewModel.filtrar(null) },
                    label = { Text("Todos (${estado.usuarios.size})") })
                for (rol in Rol.todos) {
                    val cantidad = estado.usuarios.count { it.perfil == rol.codigo }
                    FilterChip(selected = estado.filtro == rol.codigo, onClick = { viewModel.filtrar(rol.codigo) },
                        label = { Text("${rol.nombre} ($cantidad)") })
                }
            }

            when {
                estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                estado.error != null -> MensajeError(estado.error ?: "") { viewModel.cargar() }
                else -> LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    items(estado.visibles, key = { it.id }) { usuario ->
                        //Este es el bloque de cada fila: animateItem anima cuando una cuenta se borra o cambia de filtro
                        Column(modifier = Modifier.animateItem()) {
                            FilaUsuario(
                                usuario = usuario,
                                esYo = usuario.id == admin.id,
                                onCambiarRol = { rol -> viewModel.cambiarRol(usuario, rol) },
                                onBorrar = { porBorrar = usuario }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }

    //Este es el bloque que confirma antes de borrar
    porBorrar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("¿Borrar la cuenta?") },
            text = { Text("${usuario.nombre} ya no podrá entrar a la app. Sus horas registradas se mantienen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(usuario, admin.id)
                    porBorrar = null
                }) { Text("Borrar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porBorrar = null }) { Text("Cancelar") } }
        )
    }
}

//Este es el bloque de una persona: nombre, correo, su rol y los botones para cambiarlo o borrarla
@Composable
private fun FilaUsuario(usuario: Usuario, esYo: Boolean, onCambiarRol: (Rol) -> Unit, onBorrar: () -> Unit) {
    var menuAbierto by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(if (esYo) "${usuario.nombre} (tú)" else usuario.nombre, style = MaterialTheme.typography.titleMedium)
            Text(usuario.correo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            AssistChip(onClick = { if (!esYo) menuAbierto = true }, label = { Text(usuario.rol.nombre) },
                leadingIcon = { Icon(Icons.Outlined.ManageAccounts, contentDescription = null) })
        }
        if (!esYo) {
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(Icons.Outlined.ManageAccounts, contentDescription = "Cambiar rol de ${usuario.nombre}")
                }
                //Este es el bloque del menú con los 4 roles; cada uno muestra su descripción
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    for (rol in Rol.todos) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(rol.nombre)
                                    Text(rol.descripcion(), style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            enabled = rol.codigo != usuario.perfil,
                            onClick = {
                                menuAbierto = false
                                onCambiarRol(rol)
                            }
                        )
                    }
                }
            }
            IconButton(onClick = onBorrar) {
                Icon(Icons.Outlined.Delete, contentDescription = "Borrar a ${usuario.nombre}",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
