package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.textoEstadoTarea
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.viewmodel.HorasViewModel
import com.example.deepsourcehorasclase.viewmodel.ProyectosViewModel

//Este es el bloque de la pantalla Detalle del proyecto, con Mis tareas y Disponibles
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleProyectoScreen(
    navController: NavController,
    viewModel: ProyectosViewModel,
    horasViewModel: HorasViewModel,
    usuario: Usuario,
    proyectoId: Int
) {
    val estado by viewModel.detalle.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var pestana by remember { mutableIntStateOf(0) }
    val proyecto = estado.proyecto?.takeIf { it.id == proyectoId }

    //Este es el bloque que carga el detalle al entrar
    LaunchedEffect(proyectoId) {
        viewModel.cargarDetalle(proyectoId, usuario.id)
    }

    //Este es el bloque que muestra el Snackbar al tomar una tarea
    LaunchedEffect(estado.mensaje) {
        if (estado.mensaje.isNotEmpty()) {
            snackbarHostState.showSnackbar(estado.mensaje)
            viewModel.limpiarMensaje()
        }
    }

    //Este es el bloque que muestra "Registraste..." cuando se vuelve del formulario con el botón +
    val mensajeHoras by horasViewModel.mensaje.collectAsState()
    LaunchedEffect(mensajeHoras) {
        if (mensajeHoras.isNotEmpty()) {
            snackbarHostState.showSnackbar(mensajeHoras)
            horasViewModel.limpiarMensaje()
            viewModel.cargarDetalle(proyectoId, usuario.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(proyecto?.nombre ?: "Proyecto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            //Este es el bloque de los estados: cargando o sin conexión
            if (proyecto == null && estado.error == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }
            if (estado.error != null) {
                MensajeError(estado.error ?: "") { viewModel.cargarDetalle(proyectoId, usuario.id) }
                return@Column
            }
            if (proyecto == null) return@Column

            //Este es el bloque de los datos del proyecto
            Dato("Cliente", proyecto.cliente)
            Dato("Líder", estado.lider)
            Dato("Entrega", proyecto.fechaFin.split("-").reversed().joinToString("/"))
            Dato("Avance general", "${proyecto.avance}%")
            if (proyecto.urgente) {
                Text("Este proyecto tiene un ticket urgente abierto.", color = MaterialTheme.colorScheme.error)
            }
            Dato("Tus horas esta semana", formatearHoras(estado.horasSemana))

            //Este es el bloque de las pestañas Mis tareas y Disponibles
            TabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 },
                    text = { Text("Mis tareas ${estado.misTareas.size}") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 },
                    text = { Text("Disponibles ${estado.disponibles.size}") })
            }

            if (pestana == 0) {
                //Este es el bloque de Mis tareas: el botón + abre Registrar con la tarea ya elegida
                if (estado.misTareas.isEmpty()) {
                    Text("No tienes tareas en este proyecto.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LazyColumn {
                    items(estado.misTareas, key = { it.id }) { tarea ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tarea.nombre)
                                Text(
                                    text = textoEstadoTarea(tarea.estado) + if (tarea.urgente) " · ⚠ Urgente" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(formatearHoras(estado.horasPorTarea[tarea.id] ?: 0))
                            if (tarea.estado == "TODO" || tarea.estado == "DOING") {
                                IconButton(onClick = {
                                    horasViewModel.nuevoRegistro(usuario.id, proyectoId, tarea.id)
                                    navController.navigate("registro") { launchSingleTop = true }
                                }) {
                                    Icon(Icons.Default.Add, contentDescription = "Registrar horas en ${tarea.nombre}")
                                }
                            }
                        }
                    }
                }
            } else {
                //Este es el bloque de Disponibles: el botón Tomar asigna la tarea en ms-proyectos
                Text("Al tomar una tarea también quedas asignado en la plataforma web.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (estado.disponibles.isEmpty()) {
                    Text("No hay tareas disponibles.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LazyColumn {
                    items(estado.disponibles, key = { it.id }) { tarea ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tarea.nombre)
                                Text(textoEstadoTarea(tarea.estado),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(
                                onClick = { viewModel.tomarTarea(tarea.id, usuario.id) },
                                enabled = !estado.tomando
                            ) {
                                Text("Tomar")
                            }
                        }
                    }
                }
            }
        }
    }
}

//Este es el bloque de una fila de dato: el nombre a la izquierda y el valor a la derecha
@Composable
fun Dato(nombre: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(nombre, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(valor)
    }
}
