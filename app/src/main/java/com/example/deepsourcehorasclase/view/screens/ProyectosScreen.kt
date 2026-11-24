package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.filtrarProyectos
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.view.components.BarraInferior
import com.example.deepsourcehorasclase.view.components.MarcaProyecto
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.viewmodel.ProyectosViewModel

//Este es el bloque de la pantalla Proyectos
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProyectosScreen(
    navController: NavController,
    viewModel: ProyectosViewModel,
    usuario: Usuario
) {
    val estado by viewModel.lista.collectAsState()
    val proyectos = filtrarProyectos(estado.proyectos, estado.busqueda, estado.filtro)

    //Este es el bloque que carga los proyectos al entrar
    LaunchedEffect(usuario.id) {
        viewModel.cargarProyectos(usuario.id)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Proyectos") }) },
        bottomBar = { BarraInferior(navController, "proyectos", usuario.perfil == "LEADER") }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //Este es el bloque del buscador por nombre o cliente
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                placeholder = { Text("Buscar por nombre o cliente") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            //Este es el bloque de los filtros por estado
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((codigo, texto) in listOf("EN_CURSO" to "En curso", "COMPLETADO" to "Completado", "RETRASADO" to "Retrasado")) {
                    FilterChip(
                        selected = estado.filtro == codigo,
                        onClick = { viewModel.onFiltroChange(codigo) },
                        label = { Text(texto) },
                        leadingIcon = if (estado.filtro == codigo) {
                            { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.padding(2.dp)) }
                        } else null
                    )
                }
            }

            //Este es el bloque de los estados: cargando, sin conexión o lista vacía
            if (estado.cargando && estado.proyectos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (estado.error != null) {
                MensajeError(estado.error ?: "") { viewModel.cargarProyectos(usuario.id) }
            } else if (proyectos.isEmpty()) {
                Text("No tienes proyectos con este filtro.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Proyectos ", style = MaterialTheme.typography.titleMedium)
                    Text("${proyectos.size}", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("Horas de esta semana", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                //Este es el bloque de la lista de proyectos, separados por una línea fina
                LazyColumn {
                    itemsIndexed(proyectos, key = { _, proyecto -> proyecto.id }) { indice, proyecto ->
                        if (indice > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(start = 28.dp))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate("detalle/${proyecto.id}") { launchSingleTop = true } }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            MarcaProyecto(proyecto.color, Modifier.padding(top = 6.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proyecto.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("${proyecto.cliente} · avance ${proyecto.avance}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                //Este es el bloque del aviso de ticket urgente: ícono y texto, no solo color
                                if (proyecto.urgente) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                        Icon(Icons.Outlined.WarningAmber, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ticket urgente", style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            val minutos = estado.horasSemana[proyecto.id] ?: 0
                            Text(formatearHoras(minutos), style = MaterialTheme.typography.titleMedium,
                                color = if (minutos > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
