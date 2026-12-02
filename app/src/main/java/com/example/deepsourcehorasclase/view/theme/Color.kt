package com.example.deepsourcehorasclase.view.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

//Este es el bloque de los colores del modo oscuro
val FondoOscuro = Color(0xFF121117)
val SuperficieOscuro = Color(0xFF1A1820)
val Superficie2Oscuro = Color(0xFF221F2A)
val Superficie3Oscuro = Color(0xFF2A2733)
val LineaOscuro = Color(0xFF2D2A36)
val BordeOscuro = Color(0xFF736E87)
val TextoOscuro = Color(0xFFEDEAF3)
val Texto2Oscuro = Color(0xFFB3ADC2)
val AcentoOscuro = Color(0xFFB9ABFF)
val SobreAcentoOscuro = Color(0xFF1A1430)
val ContenedorOscuro = Color(0xFF2C2547)
val SobreContenedorOscuro = Color(0xFFDCD3FF)
val InversoOscuro = Color(0xFFE9E6F0)
val SobreInversoOscuro = Color(0xFF1C1A22)
val ErrorOscuro = Color(0xFFF4869A)
val AvisoOscuro = Color(0xFFE5B85C)
val EnCursoOscuro = Color(0xFF79BEEA)
val CompletadaOscuro = Color(0xFF6BCFA3)

//Este es el bloque de los colores del modo claro
val FondoClaro = Color(0xFFFBF8FF)
val SuperficieClaro = Color(0xFFF3EFF9)
val Superficie2Claro = Color(0xFFEDE8F4)
val Superficie3Claro = Color(0xFFE6E1EE)
val LineaClaro = Color(0xFFDAD5E3)
val BordeClaro = Color(0xFF7A748A)
val TextoClaro = Color(0xFF1C1A22)
val Texto2Claro = Color(0xFF4A4558)
val AcentoClaro = Color(0xFF5B48C2)
val SobreAcentoClaro = Color(0xFFFFFFFF)
val ContenedorClaro = Color(0xFFE6DEFF)
val SobreContenedorClaro = Color(0xFF1A1430)
val InversoClaro = Color(0xFF2F2C36)
val SobreInversoClaro = Color(0xFFF3EFF9)
val ErrorClaro = Color(0xFFB3264A)
val AvisoClaro = Color(0xFF8A5A00)
val EnCursoClaro = Color(0xFF1F6A99)
val CompletadaClaro = Color(0xFF1E7A52)

//Este es el bloque del color de cada estado de tarea: abierta, en curso o completada
@Composable
fun colorEstadoTarea(estado: String): Color {
    val oscuro = MaterialTheme.colorScheme.background == FondoOscuro
    return when (estado) {
        "TODO" -> if (oscuro) AvisoOscuro else AvisoClaro
        "DOING" -> if (oscuro) EnCursoOscuro else EnCursoClaro
        "DONE" -> if (oscuro) CompletadaOscuro else CompletadaClaro
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
