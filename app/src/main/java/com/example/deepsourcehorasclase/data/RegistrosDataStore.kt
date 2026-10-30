package com.example.deepsourcehorasclase.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.deepsourcehorasclase.model.RegistroHoras
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

//Este es el bloque que crea el DataStore con nombre 'registros_horas'
val Context.dataStore by preferencesDataStore(name = "registros_horas")

//Este es el bloque del DataStore de los registros de horas
class RegistrosDataStore(private val context: Context) {

    //Este es el bloque de la clave donde se guardan los registros
    private val REGISTROS = stringPreferencesKey("registros")

    //Este es el bloque que guarda los registros en el teléfono
    suspend fun guardarRegistros(registros: List<RegistroHoras>) {
        context.dataStore.edit { preferencias ->
            preferencias[REGISTROS] = convertirATexto(registros)
        }
    }

    //Este es el bloque que lee los registros guardados
    fun obtenerRegistros(): Flow<List<RegistroHoras>> {
        return context.dataStore.data.map { preferencias ->
            convertirALista(preferencias[REGISTROS] ?: "")
        }
    }

    //Este es el bloque que convierte la lista de registros en texto
    private fun convertirATexto(registros: List<RegistroHoras>): String {
        return registros.joinToString("\n") { registro ->
            val descripcion = registro.descripcion.replace("\n", " ")
            "${registro.fecha}|${registro.proyecto}|${registro.tarea}|${registro.minutos}|${registro.tipoHora}|$descripcion"
        }
    }

    //Este es el bloque que convierte el texto de vuelta en la lista de registros
    private fun convertirALista(texto: String): List<RegistroHoras> {
        if (texto.isEmpty()) return emptyList()

        return texto.split("\n").map { linea ->
            val datos = linea.split("|", limit = 6)
            RegistroHoras(
                fecha = datos[0],
                proyecto = datos[1],
                tarea = datos[2],
                minutos = datos[3].toInt(),
                tipoHora = datos[4],
                descripcion = datos[5]
            )
        }
    }
}
