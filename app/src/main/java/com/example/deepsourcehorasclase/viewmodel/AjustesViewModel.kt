package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.local.guardarModoOscuro
import com.example.deepsourcehorasclase.model.local.guardarRecordatorio
import com.example.deepsourcehorasclase.model.local.leerRecordatorio
import com.example.deepsourcehorasclase.model.notificacion.cancelarRecordatorio
import com.example.deepsourcehorasclase.model.notificacion.probarRecordatorio
import com.example.deepsourcehorasclase.model.notificacion.programarRecordatorio
import com.example.deepsourcehorasclase.model.local.leerModoOscuro
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

//Este es el bloque del ViewModel de los ajustes
class AjustesViewModel(application: Application) : AndroidViewModel(application) {

    //Este es el bloque del modo oscuro guardado en DataStore
    val modoOscuro = leerModoOscuro(application).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), true
    )

    //Este es el bloque que guarda el modo oscuro cuando se cambia el Switch
    fun cambiarModoOscuro(activo: Boolean) {
        viewModelScope.launch {
            guardarModoOscuro(getApplication(), activo)
        }
    }

    //Este es el bloque del recordatorio guardado en DataStore
    val recordatorio = leerRecordatorio(application).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    //Este es el bloque que prende o apaga el recordatorio y lo programa en WorkManager
    fun cambiarRecordatorio(activo: Boolean) {
        viewModelScope.launch {
            guardarRecordatorio(getApplication(), activo)
            if (activo) {
                programarRecordatorio(getApplication())
            } else {
                cancelarRecordatorio(getApplication())
            }
        }
    }

    //Este es el bloque del botón Probar ahora
    fun probarAhora() {
        probarRecordatorio(getApplication())
    }
}
