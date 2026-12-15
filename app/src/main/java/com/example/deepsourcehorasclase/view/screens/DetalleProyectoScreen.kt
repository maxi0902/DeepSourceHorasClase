package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.textoEstadoTarea
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.view.theme.colorEstadoTarea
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
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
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

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                //Este es el bloque de los datos del proyecto en dos columnas
                Row {
                    Dato("Cliente", proyecto.cliente, Modifier.weight(1f))
                    Dato("Líder", estado.lider, Modifier.weight(1f))
                }
                Row {
                    Dato("Entrega", proyecto.fechaFin.split("-").reversed().joinToString("/"), Modifier.weight(1f))
                    Dato("Avance general", "${proyecto.avance}%", Modifier.weight(1f))
                }

                //Este es el bloque del aviso de ticket urgente
                if (proyecto.urgente) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.small)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Este proyecto tiene un ticket urgente abierto.", style = MaterialTheme.typography.bodyLarge)
                    }
                }

                //Este es el bloque de las horas de la semana en este proyecto
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tus horas esta semana", style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text(formatearHoras(estado.horasSemana), style = MaterialTheme.typography.titleMedium)
                }
            }

            //Este es el bloque de las pestañas Mis tareas y Disponibles
            TabRow(
                selectedTabIndex = pestana,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 },
                    selectedContentColor = MaterialTheme.colorScheme.onSurface,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { TituloPestana("Mis tareas", estado.misTareas.size) })
                Tab(selected = pestana == 1, onClick = { pestana = 1 },
                    selectedContentColor = MaterialTheme.colorScheme.onSurface,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { TituloPestana("Disponibles", estado.disponibles.size) })
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                if (pestana == 0) {
                    //Este es el bloque de Mis tareas: el botón + abre Registrar con la tarea ya elegida
                    if (estado.misTareas.isEmpty()) {
                        Text("No tienes tareas en este proyecto.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp))
                    }
                    LazyColumn {
                        items(estado.misTareas, key = { it.id }) { tarea ->
                            if (tarea != estado.misTareas.first()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilaTarea(tarea, Modifier.weight(1f))
                                Text(formatearHoras(estado.horasPorTarea[tarea.id] ?: 0),
                                    style = MaterialTheme.typography.titleMedium)
                                if (tarea.estado == "TODO" || tarea.estado == "DOING") {
                                    IconButton(onClick = {
                                        horasViewModel.nuevoRegistro(usuario.id, proyectoId, tarea.id)
                                        navController.navigate("registro") { launchSingleTop = true }
                                    }) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Registrar horas en ${tarea.nombre}",
                                            tint = MaterialTheme.colorScheme.primary)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(48.dp))
                                }
                            }
                        }
                    }
                } else {
                    //Este es el bloque de Disponibles: el botón Tomar asigna la tarea en ms-proyectos
                    Text("Al tomar una tarea también quedas asignado en la plataforma web.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp))
                    if (estado.disponibles.isEmpty()) {
                        Text("No hay tareas disponibles.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LazyColumn {
                        items(estado.disponibles, key = { it.id }) { tarea ->
                            if (tarea != estado.disponibles.first()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilaTarea(tarea, Modifier.weight(1f))
                                //Este es el bloque del permiso del rol: el practicante no puede tomar tareas
                                if (usuario.rol.puedeTomarTareas) {
                                    OutlinedButton(
                                        onClick = { viewModel.tomarTarea(tarea.id, usuario.id) },
                                        enabled = !estado.tomando,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text("Tomar")
                                    }
                                } else {
                                    Text("Pídesela a tu líder", style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

//Este es el bloque de un dato del proyecto: el nombre arriba en gris y el valor abajo
@Composable
fun Dato(nombre: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(nombre, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.titleMedium)
    }
}

//Este es el bloque del título de cada pestaña con la cantidad en gris
@Composable
fun TituloPestana(texto: String, cantidad: Int) {
    Row {
        Text(texto, style = MaterialTheme.typography.titleMedium)
        Text("  $cantidad", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.outline)
    }
}

//Este es el bloque del nombre de la tarea con su estado (punto de color) y si es urgente
@Composable
fun FilaTarea(tarea: Tarea, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(tarea.nombre, style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
            Box(modifier = Modifier.size(8.dp).background(colorEstadoTarea(tarea.estado), CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(textoEstadoTarea(tarea.estado), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (tarea.urgente) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(Icons.Outlined.WarningAmber, contentDescription = null,
                    tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Urgente", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
