package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.fechaCorta
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.minutosPorProyecto
import com.example.deepsourcehorasclase.model.nombreTarea
import com.example.deepsourcehorasclase.model.proyectoDe
import com.example.deepsourcehorasclase.view.components.BarraInferior
import com.example.deepsourcehorasclase.view.components.CifraGrande
import com.example.deepsourcehorasclase.view.components.FilaRegistro
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.view.components.colorDeProyecto
import com.example.deepsourcehorasclase.viewmodel.HorasViewModel

//Este es el bloque de la pantalla Hoy
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoyScreen(
    navController: NavController,
    viewModel: HorasViewModel,
    usuario: Usuario
) {
    val hoy by viewModel.hoy.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    //Este es el bloque que carga los datos del servidor al entrar
    LaunchedEffect(usuario.id) {
        viewModel.cargarHoy(usuario.id)
    }

    //Este es el bloque que muestra el Snackbar
    LaunchedEffect(mensaje) {
        if (mensaje.isNotEmpty()) {
            snackbarHostState.showSnackbar(mensaje)
            viewModel.limpiarMensaje()
        }
    }

    //Este es el bloque de la jornada
    val jornadaMinutos = 540
    val faltan = jornadaMinutos - hoy.totalHoy
    val textoJornada = if (faltan > 0) "de 9h de jornada · faltan ${formatearHoras(faltan)}" else "de 9h de jornada · jornada completa"

    Scaffold(
        topBar = {
            TopAppBar(title = {
                //Este es el bloque del título con la fecha de hoy
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Hoy")
                    Text(fechaCorta(fechaDeHoy()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 12.dp, bottom = 2.dp))
                }
            })
        },
        bottomBar = { BarraInferior(navController, "hoy", usuario.perfil == "LEADER") },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            //Este es el bloque del botón flotante Registrar horas
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.nuevoRegistro(usuario.id)
                    navController.navigate("registro") { launchSingleTop = true }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Registrar horas", style = MaterialTheme.typography.titleMedium) }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            //Este es el bloque de los estados: cargando o sin conexión
            if (hoy.cargando && hoy.registrosHoy.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }
            if (hoy.error != null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MensajeError(hoy.error ?: "") { viewModel.cargarHoy(usuario.id) }
                }
                return@Column
            }

            //Este es el bloque del aviso de feriado
            hoy.feriadoHoy?.let {
                Text(text = "Hoy es feriado: $it", color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(top = 8.dp))
            }

            //Este es el bloque del resumen del día
            Text(text = "Registrado hoy",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp))
            CifraGrande(hoy.totalHoy)
            Text(text = textoJornada,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp))

            //Este es el bloque de la barra del día dividida por proyecto
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .height(8.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for ((proyectoId, minutos) in minutosPorProyecto(hoy.registrosHoy)) {
                    Box(
                        modifier = Modifier
                            .weight(minutos.toFloat())
                            .fillMaxHeight()
                            .background(colorDeProyecto(proyectoDe(hoy.proyectos, proyectoId).color), RoundedCornerShape(4.dp))
                    )
                }
                if (faltan > 0) {
                    Box(
                        modifier = Modifier
                            .weight(faltan.toFloat())
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(4.dp))
                    )
                }
            }

            //Este es el bloque del título de la lista con la cantidad de registros
            Row(modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 4.dp)) {
                Text(text = "Registros de hoy", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f))
                Text(text = "${hoy.registrosHoy.size}", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (hoy.registrosHoy.isEmpty()) {
                Text(text = "Aún no registras horas hoy.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp))
            }

            //Este es el bloque de la lista de registros, separados por una línea fina
            LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                itemsIndexed(hoy.registrosHoy, key = { _, registro -> registro.id ?: 0 }) { indice, registro ->
                    if (indice > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = 28.dp))
                    }
                    FilaRegistro(
                        registro = registro,
                        proyecto = proyectoDe(hoy.proyectos, registro.proyectoId),
                        tarea = nombreTarea(hoy.tareas, registro.tareaId),
                        onClick = {
                            viewModel.editarRegistro(registro)
                            navController.navigate("registro") { launchSingleTop = true }
                        },
                        onBorrar = { viewModel.eliminarRegistro(registro.id ?: 0, usuario.id) }
                    )
                }
            }

            //Este es el bloque de la fila de la semana, que lleva a Semana
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        navController.navigate("semana") {
                            popUpTo("hoy")
                            launchSingleTop = true
                        }
                    }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Esta semana", style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text(text = formatearHoras(hoy.totalSemana), style = MaterialTheme.typography.titleMedium)
                Text(text = " de ${formatearHoras(hoy.esperadoSemana)}", style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            //Este es el bloque del espacio para que el botón flotante no tape la fila de la semana
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
