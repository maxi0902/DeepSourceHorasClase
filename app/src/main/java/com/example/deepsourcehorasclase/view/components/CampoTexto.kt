package com.example.deepsourcehorasclase.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

//Este es el bloque del mensaje de error bajo un campo: ícono rojo + texto
@Composable
fun TextoError(mensaje: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null,
            tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
        Text(mensaje, color = MaterialTheme.colorScheme.error)
    }
}

//Este es el bloque del campo de texto con su ícono y su error.
//Si es una clave tiene el ojo para mostrarla; si no, muestra un ícono rojo cuando hay error
//y uno verde cuando el campo ya tiene algo y está bien (si se pide con mostrarOk).
@Composable
fun CampoTexto(
    valor: String,
    error: String?,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    esClave: Boolean = false,
    mostrarOk: Boolean = false,
    iconoInicio: ImageVector? = null,
    tipoTeclado: KeyboardType = KeyboardType.Text
) {
    var verClave by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        leadingIcon = iconoInicio?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = {
            when {
                esClave -> IconButton(onClick = { verClave = !verClave }) {
                    Icon(
                        imageVector = if (verClave) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (verClave) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
                error != null -> Icon(Icons.Outlined.ErrorOutline, contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error)
                mostrarOk && valor.isNotBlank() -> Icon(Icons.Outlined.CheckCircle, contentDescription = "Correcto",
                    tint = MaterialTheme.colorScheme.primary)
            }
        },
        supportingText = error?.let { { TextoError(it) } },
        visualTransformation = if (esClave && !verClave) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else tipoTeclado),
        singleLine = true,
        modifier = modifier
    )
}
