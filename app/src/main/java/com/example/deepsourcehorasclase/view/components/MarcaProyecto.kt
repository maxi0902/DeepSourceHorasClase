package com.example.deepsourcehorasclase.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

//Este es el bloque que convierte el color del proyecto ("#9B87F5") en un Color; si falla, gris
fun colorDeProyecto(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color.Gray
    }
}

//Este es el bloque de la barrita de color que identifica a cada proyecto
@Composable
fun MarcaProyecto(hex: String) {
    Box(
        modifier = Modifier
            .width(4.dp)
            .height(32.dp)
            .background(colorDeProyecto(hex), RoundedCornerShape(2.dp))
    )
}
