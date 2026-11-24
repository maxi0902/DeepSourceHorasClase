package com.example.deepsourcehorasclase.view.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.deepsourcehorasclase.model.horasCortas

//Este es el bloque del gráfico de barras de la semana, de lunes a domingo, con la línea de la meta de 9h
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
    val altoMeta = 2 + jornada * (altoGrafico - 2) / maximo
    val altoCaja = altoGrafico + 12
    val colorMeta = MaterialTheme.colorScheme.outline

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.fillMaxWidth().height(altoCaja.dp)) {
                //Este es el bloque de la línea de la meta diaria, a la altura de 9h
                Box(
                    modifier = Modifier
                        .padding(top = (altoCaja - altoMeta).dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colorMeta)
                )

                //Este es el bloque de las barras de cada día
                Row(modifier = Modifier.fillMaxWidth().align(Alignment.BottomStart)) {
                    for (i in dias.indices) {
                        val dia = dias[i]
                        val valor = minutos.getOrElse(i) { 0 }

                        //Este es el bloque del alto animado de cada barra (mínimo 2 dp para que se vea la línea)
                        val alto by animateDpAsState((2 + valor * (altoGrafico - 2) / maximo).dp, label = "barra")

                        val color = when {
                            dia == diaElegido -> MaterialTheme.colorScheme.primary
                            dia == hoy -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(altoGrafico.dp)
                                .clickable { onDia(dia) }
                                .semantics { contentDescription = "${letras[i]}: ${horasCortas(valor)}" },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .fillMaxWidth()
                                    .height(alto)
                                    .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            )
                        }
                    }
                }
            }

            //Este es el bloque de la línea de abajo del gráfico
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            //Este es el bloque de las letras de los días y sus horas
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                for (i in dias.indices) {
                    val dia = dias[i]
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onDia(dia) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            letras[i],
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (dia == hoy || dia == diaElegido) FontWeight.Bold else FontWeight.Normal,
                            color = if (dia == hoy || dia == diaElegido) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(horasCortas(minutos.getOrElse(i) { 0 }), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        //Este es el bloque del texto 9h al lado de la línea de la meta
        Box(modifier = Modifier.width(32.dp).height(altoCaja.dp)) {
            Text(
                "${jornada / 60}h",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = (altoCaja - altoMeta - 8).dp)
            )
        }
    }
}
