package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.local.borrarSesion
import com.example.deepsourcehorasclase.model.local.leerSesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

//Este es el bloque del ViewModel de la sesión, compartido por toda la app
class SesionViewModel(application: Application) : AndroidViewModel(application) {

    //Este es el bloque de la persona que inició sesión (null si no hay sesión)
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    //Este es el bloque que dice si todavía se está leyendo la sesión guardada
    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando

    //Este es el bloque que queda mirando la sesión guardada en DataStore
    init {
        viewModelScope.launch {
            leerSesion(application).collect {
                _usuario.value = it
                _cargando.value = false
            }
        }
    }

    //Este es el bloque que cierra la sesión
    fun cerrarSesion() {
        viewModelScope.launch {
            borrarSesion(getApplication())
        }
    }
}
