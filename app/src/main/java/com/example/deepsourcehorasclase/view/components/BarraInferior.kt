package com.example.deepsourcehorasclase.view.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

//Este es el bloque de cada pestaña: su ruta, su texto y su ícono
data class Pestana(val ruta: String, val texto: String, val icono: ImageVector)

//Este es el bloque de la barra inferior; la pestaña Equipo solo la ve el líder
@Composable
fun BarraInferior(navController: NavController, rutaActual: String, esLider: Boolean) {
    val pestanas = mutableListOf(
        Pestana("hoy", "Hoy", Icons.Outlined.CalendarToday),
        Pestana("proyectos", "Proyectos", Icons.Outlined.Folder),
        Pestana("semana", "Semana", Icons.Outlined.BarChart)
    )
    if (esLider) {
        pestanas.add(Pestana("equipo", "Equipo", Icons.Outlined.Groups))
    }
    pestanas.add(Pestana("perfil", "Perfil", Icons.Outlined.Person))

    Column {
        //Este es el bloque de la línea fina que separa la barra del contenido
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            for (pestana in pestanas) {
                NavigationBarItem(
                    selected = rutaActual == pestana.ruta,
                    onClick = {
                        navController.navigate(pestana.ruta) {
                            popUpTo("hoy")
                            launchSingleTop = true
                        }
                    },
                    label = { Text(pestana.texto) },
                    icon = { Icon(imageVector = pestana.icono, contentDescription = null) }
                )
            }
        }
    }
}
