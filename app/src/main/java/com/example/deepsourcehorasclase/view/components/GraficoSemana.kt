package com.example.deepsourcehorasclase.view.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.deepsourcehorasclase.model.horasCortas

//Este es el bloque del gráfico de barras de la semana, de lunes a domingo
@Composable
fun GraficoSemana(
    dias: List<String>,
    minutos: List<Int>,
    hoy: String,
    jornada: Int = 540,
    diaElegido: String?,
    onDia: (String) -> Unit
) {
    val letras = listOf("L", "M", "X", "J", "V", "S", "D")
    val maximo = maxOf(jornada, minutos.maxOrNull() ?: 0)
    val altoGrafico = 140

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        for (i in dias.indices) {
            val dia = dias[i]
            val valor = minutos.getOrElse(i) { 0 }

            //Este es el bloque del alto animado de cada barra (mínimo 4 dp para que se vea la línea)
            val alto by animateDpAsState((4 + valor * altoGrafico / maximo).dp, label = "barra")

            val color = when {
                dia == diaElegido -> MaterialTheme.colorScheme.tertiary
                dia == hoy -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onDia(dia) }
                    .semantics { contentDescription = "${letras[i]}: ${horasCortas(valor)}" }
                    .padding(horizontal = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height((altoGrafico + 4).dp)
                        .width(28.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(alto)
                            .background(color, RoundedCornerShape(6.dp))
                    )
                }
                Text(letras[i], style = MaterialTheme.typography.labelMedium)
                Text(horasCortas(valor), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
