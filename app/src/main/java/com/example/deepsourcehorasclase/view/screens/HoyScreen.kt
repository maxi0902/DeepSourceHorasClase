package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.minutosPorProyecto
import com.example.deepsourcehorasclase.model.nombreTarea
import com.example.deepsourcehorasclase.model.proyectoDe
import com.example.deepsourcehorasclase.view.components.BarraInferior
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
        topBar = { TopAppBar(title = { Text("Hoy") }) },
        bottomBar = { BarraInferior(navController, "hoy", usuario.perfil == "LEADER") },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            //Este es el bloque de los estados: cargando o sin conexión
            if (hoy.cargando && hoy.registrosHoy.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (hoy.error != null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MensajeError(hoy.error ?: "") { viewModel.cargarHoy(usuario.id) }
                }
            } else {
                //Este es el bloque del resumen del día
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    //Este es el bloque del aviso de feriado
                    hoy.feriadoHoy?.let {
                        Text(text = "Hoy es feriado: $it", color = MaterialTheme.colorScheme.tertiary)
                    }

                    Text(text = "Registrado hoy",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Text(text = formatearHoras(hoy.totalHoy),
                        style = MaterialTheme.typography.displaySmall)

                    Text(text = textoJornada,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)

                    //Este es el bloque de la barra del día dividida por proyecto
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        for ((proyectoId, minutos) in minutosPorProyecto(hoy.registrosHoy)) {
                            Box(
                                modifier = Modifier
                                    .weight(minutos.toFloat())
                                    .fillMaxHeight()
                                    .background(colorDeProyecto(proyectoDe(hoy.proyectos, proyectoId).color))
                            )
                        }
                        if (faltan > 0) {
                            Box(modifier = Modifier.weight(faltan.toFloat()).fillMaxHeight())
                        }
                    }

                    //Este es el bloque de la fila de la semana, que lleva a Semana
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("semana") {
                                    popUpTo("hoy")
                                    launchSingleTop = true
                                }
                            }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(text = "Esta semana", modifier = Modifier.weight(1f))
                        Text(text = "${formatearHoras(hoy.totalSemana)} de ${formatearHoras(hoy.esperadoSemana)} ›",
                            color = MaterialTheme.colorScheme.primary)
                    }

                    Text(text = "Registros de hoy (${hoy.registrosHoy.size})",
                        style = MaterialTheme.typography.titleMedium)

                    if (hoy.registrosHoy.isEmpty()) {
                        Text(text = "Aún no registras horas hoy.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    //Este es el bloque de la lista de registros
                    LazyColumn {
                        items(hoy.registrosHoy, key = { it.id ?: 0 }) { registro ->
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
                }
            }

            //Este es el bloque del botón Registrar horas
            Button(
                onClick = {
                    viewModel.nuevoRegistro(usuario.id)
                    navController.navigate("registro") { launchSingleTop = true }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar horas")
            }
        }
    }
}
