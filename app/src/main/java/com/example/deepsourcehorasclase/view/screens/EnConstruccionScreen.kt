package com.example.deepsourcehorasclase.view.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.deepsourcehorasclase.view.components.BarraInferior

//Este es el bloque de una pestaña que todavía no está lista
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnConstruccionScreen(navController: NavController, titulo: String, ruta: String, esLider: Boolean) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(titulo) }) },
        bottomBar = { BarraInferior(navController, ruta, esLider) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("En construcción")
        }
    }
}
