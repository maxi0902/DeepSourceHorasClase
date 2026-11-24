package com.example.deepsourcehorasclase.view.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

//Este es el bloque de la cifra grande del prototipo: "5h 30m" con los números grandes y las letras chicas
@Composable
fun CifraGrande(minutos: Int) {
    val horas = minutos / 60
    val resto = minutos % 60

    Row {
        Text(text = "$horas", style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.alignByBaseline())
        Text(text = "h", style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alignByBaseline().padding(start = 2.dp, end = 10.dp))
        Text(text = if (resto < 10) "0$resto" else "$resto", style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.alignByBaseline())
        Text(text = "m", style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alignByBaseline().padding(start = 2.dp))
    }
}
