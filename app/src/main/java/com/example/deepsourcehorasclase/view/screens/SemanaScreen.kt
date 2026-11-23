package com.example.deepsourcehorasclase.view.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.FileProvider
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.haySemanaSiguiente
import com.example.deepsourcehorasclase.model.nombreTarea
import com.example.deepsourcehorasclase.model.proyectoDe
import com.example.deepsourcehorasclase.model.rangoSemana
import com.example.deepsourcehorasclase.model.registrosDelDia
import com.example.deepsourcehorasclase.view.components.BarraInferior
import com.example.deepsourcehorasclase.view.components.GraficoSemana
import com.example.deepsourcehorasclase.view.components.MarcaProyecto
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.viewmodel.SemanaViewModel

//Este es el bloque de la pantalla Semana
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemanaScreen(
    navController: NavController,
    viewModel: SemanaViewModel,
    usuario: Usuario
) {
    val estado by viewModel.semana.collectAsState()
    val hoy = fechaDeHoy()
    val context = LocalContext.current

    //Este es el bloque que carga la semana actual al entrar
    LaunchedEffect(usuario.id) {
        viewModel.cargarSemana(usuario.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Semana") },
                actions = {
                    //Este es el bloque del botón Exportar: arma el CSV y abre el menú de compartir
                    TextButton(
                        onClick = {
                            val archivo = viewModel.crearCsv()
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", archivo)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Exportar semana"))
                        },
                        enabled = !estado.cargando && estado.error == null && estado.registros.isNotEmpty()
                    ) {
                        Text("Exportar")
                    }
                }
            )
        },
        bottomBar = { BarraInferior(navController, "semana", usuario.perfil == "LEADER") }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //Este es el bloque de las flechas para cambiar de semana
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.semanaAnterior(usuario.id) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Semana anterior")
                }
                Text(
                    text = if (estado.lunes.isNotEmpty()) rangoSemana(estado.lunes) else "",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { viewModel.semanaSiguiente(usuario.id) },
                    enabled = haySemanaSiguiente(estado.lunes, hoy)
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Semana siguiente")
                }
            }

            //Este es el bloque de los estados: cargando o sin conexión
            if (estado.cargando && estado.dias.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }
            if (estado.error != null) {
                MensajeError(estado.error ?: "") { viewModel.cargarSemana(usuario.id, estado.lunes) }
                return@Column
            }

            //Este es el bloque del total de la semana y lo esperado
            Text(formatearHoras(estado.total), style = MaterialTheme.typography.displaySmall)
            val porcentaje = if (estado.esperado > 0) estado.total * 100 / estado.esperado else 0
            Text("de ${formatearHoras(estado.esperado)} esperadas · $porcentaje%",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (estado.sinFeriados) {
                Text("Sin conexión: la meta no descuenta feriados.", color = MaterialTheme.colorScheme.tertiary)
            }

            //Este es el bloque del gráfico; tocar un día muestra su detalle
            GraficoSemana(
                dias = estado.dias,
                minutos = estado.minutosPorDia,
                hoy = hoy,
                diaElegido = estado.diaElegido,
                onDia = { viewModel.elegirDia(it) }
            )

            //Este es el bloque del detalle del día elegido
            estado.diaElegido?.let { dia ->
                Text("Detalle del ${dia.split("-").reversed().joinToString("/")}",
                    style = MaterialTheme.typography.titleMedium)
                val delDia = registrosDelDia(estado.registros, dia)
                if (delDia.isEmpty()) {
                    Text("Sin horas registradas ese día.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                for (registro in delDia) {
                    val proyecto = proyectoDe(estado.proyectos, registro.proyectoId)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MarcaProyecto(proyecto.color)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(nombreTarea(estado.tareas, registro.tareaId))
                            Text(proyecto.nombre, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(formatearHoras(registro.minutos))
                    }
                }
            }

            //Este es el bloque de la tabla por proyecto: horas y porcentaje
            Text("Por proyecto", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Proyecto", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                Text("Horas", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(80.dp))
                Text("%", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(56.dp))
            }
            HorizontalDivider()
            for ((proyectoId, minutos) in estado.porProyecto.entries.sortedByDescending { it.value }) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(proyectoDe(estado.proyectos, proyectoId).nombre, modifier = Modifier.weight(1f))
                    Text(formatearHoras(minutos), modifier = Modifier.width(80.dp))
                    Text("${if (estado.total > 0) minutos * 100 / estado.total else 0}%", modifier = Modifier.width(56.dp))
                }
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Total", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(formatearHoras(estado.total), fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
                Text("100%", fontWeight = FontWeight.Bold, modifier = Modifier.width(56.dp))
            }
        }
    }
}
