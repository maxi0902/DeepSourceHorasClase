package com.example.deepsourcehorasclase.view.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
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
        Pestana("hoy", "Hoy", Icons.Default.Home),
        Pestana("proyectos", "Proyectos", Icons.Default.List),
        Pestana("semana", "Semana", Icons.Default.DateRange)
    )
    if (esLider) {
        pestanas.add(Pestana("equipo", "Equipo", Icons.Default.Face))
    }
    pestanas.add(Pestana("perfil", "Perfil", Icons.Default.Person))

    NavigationBar {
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
