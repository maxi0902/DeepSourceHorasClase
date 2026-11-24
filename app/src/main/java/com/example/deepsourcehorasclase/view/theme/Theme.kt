package com.example.deepsourcehorasclase.view.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

//Este es el bloque del esquema de colores oscuro
private val DarkColorScheme = darkColorScheme(
    primary = AcentoOscuro,
    onPrimary = SobreAcentoOscuro,
    primaryContainer = ContenedorOscuro,
    onPrimaryContainer = SobreContenedorOscuro,
    secondaryContainer = ContenedorOscuro,
    onSecondaryContainer = SobreContenedorOscuro,
    tertiary = AvisoOscuro,
    background = FondoOscuro,
    surface = FondoOscuro,
    surfaceContainerLow = SuperficieOscuro,
    surfaceContainer = SuperficieOscuro,
    surfaceContainerHigh = Superficie2Oscuro,
    surfaceContainerHighest = Superficie3Oscuro,
    onBackground = TextoOscuro,
    onSurface = TextoOscuro,
    onSurfaceVariant = Texto2Oscuro,
    outline = BordeOscuro,
    outlineVariant = LineaOscuro,
    inverseSurface = InversoOscuro,
    inverseOnSurface = SobreInversoOscuro,
    error = ErrorOscuro
)

//Este es el bloque del esquema de colores claro
private val LightColorScheme = lightColorScheme(
    primary = AcentoClaro,
    onPrimary = SobreAcentoClaro,
    primaryContainer = ContenedorClaro,
    onPrimaryContainer = SobreContenedorClaro,
    secondaryContainer = ContenedorClaro,
    onSecondaryContainer = SobreContenedorClaro,
    tertiary = AvisoClaro,
    background = FondoClaro,
    surface = FondoClaro,
    surfaceContainerLow = SuperficieClaro,
    surfaceContainer = SuperficieClaro,
    surfaceContainerHigh = Superficie2Claro,
    surfaceContainerHighest = Superficie3Claro,
    onBackground = TextoClaro,
    onSurface = TextoClaro,
    onSurfaceVariant = Texto2Claro,
    outline = BordeClaro,
    outlineVariant = LineaClaro,
    inverseSurface = InversoClaro,
    inverseOnSurface = SobreInversoClaro,
    error = ErrorClaro
)

//Este es el bloque de los bordes redondeados: 8 dp en botones y campos, 16 dp en el botón flotante
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

//Este es el bloque del tema de la app: parte en modo oscuro
@Composable
fun DeepSourceHorasTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}
