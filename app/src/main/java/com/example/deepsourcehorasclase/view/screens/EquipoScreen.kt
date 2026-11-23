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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.iniciales
import com.example.deepsourcehorasclase.model.textoFaltan
import com.example.deepsourcehorasclase.view.components.BarraInferior
import com.example.deepsourcehorasclase.view.components.MensajeError
import com.example.deepsourcehorasclase.viewmodel.EquipoViewModel

//Este es el bloque de la pantalla Equipo: quién registró hoy y las horas de la semana
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipoScreen(
    navController: NavController,
    viewModel: EquipoViewModel,
    usuario: Usuario
) {
    val estado by viewModel.equipo.collectAsState()

    //Este es el bloque que carga el equipo al entrar
    LaunchedEffect(usuario.id) {
        viewModel.cargarEquipo(usuario.id)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Equipo") }) },
        bottomBar = { BarraInferior(navController, "equipo", true) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //Este es el bloque de los estados: cargando, sin conexión o sin integrantes
            if (estado.cargando && estado.filas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }
            if (estado.error != null) {
                MensajeError(estado.error ?: "") { viewModel.cargarEquipo(usuario.id) }
                return@Column
            }
            if (estado.filas.isEmpty()) {
                Text("No tienes integrantes a cargo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                return@Column
            }

            //Este es el bloque del resumen de hoy
            val registraron = estado.filas.count { it.minutosHoy > 0 }
            val faltan = estado.filas.filter { it.minutosHoy == 0 }.map { it.usuario.nombre }
            Text("$registraron de ${estado.filas.size} registraron hoy", style = MaterialTheme.typography.titleLarge)
            if (faltan.isNotEmpty()) {
                Text(textoFaltan(faltan), color = MaterialTheme.colorScheme.tertiary)
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Integrantes", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("Horas de esta semana", style = MaterialTheme.typography.labelMedium)
            }

            //Este es el bloque de la lista de integrantes
            LazyColumn {
                items(estado.filas, key = { it.usuario.id }) { fila ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        //Este es el bloque del círculo con las iniciales
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(iniciales(fila.usuario.nombre), color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fila.usuario.nombre)
                            Text("${fila.usuario.perfil} · ${fila.usuario.cargo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (fila.minutosHoy > 0) "hoy ${formatearHoras(fila.minutosHoy)}" else "hoy sin registros",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (fila.minutosHoy > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(formatearHoras(fila.minutosSemana))
                    }
                }
            }
        }
    }
}
