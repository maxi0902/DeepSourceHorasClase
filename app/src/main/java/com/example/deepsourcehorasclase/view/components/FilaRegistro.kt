package com.example.deepsourcehorasclase.view.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.textoTipoHora

//Este es el bloque de una fila de registro: tocarla la corrige y el basurero la borra
@Composable
fun FilaRegistro(registro: Registro, proyecto: Proyecto, tarea: String, onClick: () -> Unit, onBorrar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        MarcaProyecto(proyecto.color, Modifier.padding(top = 6.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = tarea, style = MaterialTheme.typography.titleMedium)
            Text(text = "${proyecto.nombre} · ${textoTipoHora(registro.tipoHora)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(text = formatearHoras(registro.minutos), style = MaterialTheme.typography.titleMedium)

        //Este es el bloque del botón para borrar el registro
        IconButton(onClick = onBorrar, modifier = Modifier.offset(x = 8.dp, y = (-12).dp)) {
            Icon(Icons.Outlined.Delete, contentDescription = "Borrar registro",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
