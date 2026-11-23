package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.calcularMinutos
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.fechaDesdeMillis
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.millisDesdeFecha
import com.example.deepsourcehorasclase.model.textoTipoHora
import com.example.deepsourcehorasclase.view.components.BotonOpcion
import com.example.deepsourcehorasclase.view.components.BotonRegistrar
import com.example.deepsourcehorasclase.view.components.CampoTexto
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.viewmodel.HorasViewModel
import java.time.LocalDate

//Este es el bloque de la pantalla Registrar horas (o Corregir registro)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroHorasScreen(
    navController: NavController,
    viewModel: HorasViewModel,
    usuario: Usuario
) {
    val estado by viewModel.estado.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarCalendario by remember { mutableStateOf(false) }
    val corrigiendo = estado.registroId != null
    val hoy = fechaDeHoy()
    val ayer = LocalDate.parse(hoy).minusDays(1).toString()

    //Este es el bloque del texto del botón en tiempo real
    val total = calcularMinutos(estado.horas, estado.minutos)
    val textoBoton = if (corrigiendo) "Guardar cambios" else if (total > 0) "Registrar ${formatearHoras(total)}" else "Registrar"

    //Este es el bloque que dice si el formulario está listo
    val formularioListo by remember {
        derivedStateOf {
            estado.proyectoId != null && estado.tareaId != null && calcularMinutos(estado.horas, estado.minutos) > 0
        }
    }

    //Este es el bloque que vuelve a Hoy cuando el registro se guardó o se eliminó
    LaunchedEffect(estado.guardado) {
        if (estado.guardado) {
            viewModel.limpiarGuardado()
            navController.popBackStack()
        }
    }

    //Este es el bloque que muestra el error del servidor
    LaunchedEffect(estado.errorServidor) {
        estado.errorServidor?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (corrigiendo) "Corregir registro" else "Registrar horas") },
                actions = {
                    //Este es el bloque del botón Eliminar, solo al corregir
                    if (corrigiendo) {
                        IconButton(onClick = { viewModel.eliminarRegistro(estado.registroId ?: 0, usuario.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar registro")
                        }
                    }
                    //Este es el bloque del botón Cancelar
                    TextButton(onClick = {
                        viewModel.limpiarFormulario()
                        navController.popBackStack()
                    }) {
                        Text("Cancelar")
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
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            //Este es el bloque sin conexión: si no llegaron los proyectos, se muestra Reintentar
            if (estado.errorServidor != null && estado.proyectos.isEmpty()) {
                MensajeError(estado.errorServidor ?: "") { viewModel.cargarListas(usuario.id) }
                return@Column
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                //Este es el bloque del usuario, que siempre es quien inició sesión
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Usuario: ${usuario.nombre} (tú)")
                }
                Text("Las horas siempre quedan a tu nombre.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                //Este es el bloque del proyecto
                Text("Proyecto", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp))
                for (proyecto in estado.proyectos) {
                    BotonOpcion(
                        texto = proyecto.nombre,
                        elegido = estado.proyectoId == proyecto.id,
                        onClick = { viewModel.onProyectoChange(proyecto.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                estado.errores.proyecto?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                //Este es el bloque de la tarea: solo las tuyas abiertas o en curso de ese proyecto
                if (estado.proyectoId != null) {
                    Text("Tarea", style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp))
                    val tareasDelProyecto = estado.tareas.filter { it.proyectoId == estado.proyectoId }
                    if (tareasDelProyecto.isEmpty()) {
                        Text("No tienes tareas abiertas en este proyecto. Tómalas en Proyectos.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    for (tarea in tareasDelProyecto) {
                        BotonOpcion(
                            texto = tarea.nombre,
                            elegido = estado.tareaId == tarea.id,
                            onClick = { viewModel.onTareaChange(tarea.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                estado.errores.tarea?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                //Este es el bloque del día: Hoy, Ayer u Otro día con el calendario
                Text("Día", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = estado.fecha == hoy,
                        onClick = { viewModel.onFechaChange(hoy) },
                        label = { Text("Hoy") }
                    )
                    FilterChip(
                        selected = estado.fecha == ayer,
                        onClick = { viewModel.onFechaChange(ayer) },
                        label = { Text("Ayer") }
                    )
                    FilterChip(
                        selected = estado.fecha != hoy && estado.fecha != ayer,
                        onClick = { mostrarCalendario = true },
                        label = { Text("Otro día") }
                    )
                }
                Text("Día elegido: ${estado.fecha.split("-").reversed().joinToString("/")}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                estado.feriadoDelDia?.let {
                    Text("Feriado: $it", color = MaterialTheme.colorScheme.tertiary)
                }
                estado.errores.fecha?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                //Este es el bloque de las horas y los minutos
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    CampoTexto(
                        valor = estado.horas,
                        error = estado.errores.horas,
                        label = "Horas",
                        onChange = viewModel::onHorasChange,
                        modifier = Modifier.weight(1f)
                    )
                    CampoTexto(
                        valor = estado.minutos,
                        error = estado.errores.minutos,
                        label = "Minutos",
                        onChange = viewModel::onMinutosChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                estado.errores.duracion?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                //Este es el bloque del tipo de hora
                Text("Tipo de hora", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (codigo in listOf("REGULAR", "EXTRA", "NO_FACTURABLE")) {
                        BotonOpcion(
                            texto = textoTipoHora(codigo),
                            elegido = estado.tipoHora == codigo,
                            onClick = { viewModel.onTipoHoraChange(codigo) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                //Este es el bloque de la descripción (opcional, máximo 200 caracteres)
                OutlinedTextField(
                    value = estado.descripcion,
                    onValueChange = viewModel::onDescripcionChange,
                    label = { Text("Descripción (opcional)") },
                    minLines = 2,
                    supportingText = { Text("${estado.descripcion.length}/200") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            //Este es el bloque del botón Registrar
            BotonRegistrar(
                texto = textoBoton,
                listo = formularioListo,
                guardando = estado.guardando,
                onClick = { viewModel.guardarRegistro(usuario.id) }
            )
        }
    }

    //Este es el bloque del calendario: los días futuros no se pueden elegir
    if (mostrarCalendario) {
        val estadoCalendario = rememberDatePickerState(
            initialSelectedDateMillis = millisDesdeFecha(estado.fecha.ifBlank { hoy }),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= millisDesdeFecha(hoy)
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoCalendario.selectedDateMillis?.let { viewModel.onFechaChange(fechaDesdeMillis(it)) }
                    mostrarCalendario = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoCalendario)
        }
    }
}
