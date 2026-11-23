package com.example.deepsourcehorasclase.model.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.deepsourcehorasclase.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

//Este es el bloque que crea el DataStore con nombre 'sesion'
val Context.sesionStore by preferencesDataStore(name = "sesion")

//Este es el bloque de las claves de la sesión
private val USUARIO_ID = intPreferencesKey("usuario_id")
private val NOMBRE = stringPreferencesKey("nombre")
private val CORREO = stringPreferencesKey("correo")
private val PERFIL = stringPreferencesKey("perfil")
private val CARGO = stringPreferencesKey("cargo")
private val LIDER_ID = intPreferencesKey("lider_id")

//Este es el bloque que guarda a la persona que inició sesión
suspend fun guardarSesion(context: Context, usuario: Usuario) {
    context.sesionStore.edit {
        it[USUARIO_ID] = usuario.id
        it[NOMBRE] = usuario.nombre
        it[CORREO] = usuario.correo
        it[PERFIL] = usuario.perfil
        it[CARGO] = usuario.cargo
        it[LIDER_ID] = usuario.liderId ?: 0
    }
}

//Este es el bloque que lee la sesión; si no hay id guardado, entrega null
fun leerSesion(context: Context): Flow<Usuario?> =
    context.sesionStore.data.map {
        val id = it[USUARIO_ID]
        if (id == null) {
            null
        } else {
            Usuario(
                id = id,
                nombre = it[NOMBRE] ?: "",
                correo = it[CORREO] ?: "",
                perfil = it[PERFIL] ?: "DEV",
                cargo = it[CARGO] ?: "",
                liderId = it[LIDER_ID]?.takeIf { lider -> lider != 0 }
            )
        }
    }

//Este es el bloque que borra la sesión al cerrar sesión
suspend fun borrarSesion(context: Context) {
    context.sesionStore.edit { it.clear() }
}
