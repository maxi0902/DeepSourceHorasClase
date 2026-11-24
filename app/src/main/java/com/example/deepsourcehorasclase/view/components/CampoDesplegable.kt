package com.example.deepsourcehorasclase.view.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

//Este es el bloque de cada opción del menú: el texto que se ve y, si es un proyecto, su color
data class Opcion(val id: Int, val texto: String, val color: String? = null)

//Este es el bloque del campo con menú desplegable para elegir proyecto, tarea o tipo de hora
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoDesplegable(
    label: String,
    opciones: List<Opcion>,
    elegida: Int?,
    onElegir: (Int) -> Unit,
    ayuda: String? = null,
    error: String? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var abierto by remember { mutableStateOf(false) }
    val opcionElegida = opciones.find { it.id == elegida }

    ExposedDropdownMenuBox(
        expanded = abierto,
        onExpandedChange = { abierto = it },
        modifier = modifier
    ) {
        //Este es el bloque del campo que muestra la opción elegida
        OutlinedTextField(
            value = opcionElegida?.texto ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = opcionElegida?.color?.let { color -> { MarcaProyecto(color) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            isError = error != null,
            supportingText = when {
                error != null -> { { Text(error, color = MaterialTheme.colorScheme.error) } }
                ayuda != null -> { { Text(ayuda) } }
                else -> null
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )

        //Este es el bloque de la lista de opciones: muestra unas 4 y las demás se ven deslizando
        ExposedDropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            modifier = Modifier.heightIn(max = 230.dp)
        ) {
            for (opcion in opciones) {
                DropdownMenuItem(
                    text = { Text(opcion.texto) },
                    leadingIcon = opcion.color?.let { color -> { MarcaProyecto(color) } },
                    onClick = {
                        onElegir(opcion.id)
                        abierto = false
                    }
                )
            }
        }
    }
}
