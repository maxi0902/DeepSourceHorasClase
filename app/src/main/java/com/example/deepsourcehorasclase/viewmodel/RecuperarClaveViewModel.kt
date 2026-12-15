package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.model.validarClave
import com.example.deepsourcehorasclase.model.validarCodigo
import com.example.deepsourcehorasclase.model.validarConfirmacion
import com.example.deepsourcehorasclase.model.validarCorreo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Este es el bloque del estado de Recuperar contraseña: paso 1 pide el correo, paso 2 el código y la clave nueva
data class RecuperarClaveUiState(
    val paso: Int = 1,
    val correo: String = "",
    val codigo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val codigoEnviado: String? = null,
    val correoError: String? = null,
    val codigoError: String? = null,
    val claveError: String? = null,
    val confirmacionError: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val claveCambiada: Boolean = false
)

//Este es el bloque del ViewModel de Recuperar contraseña (open para poder probarlo)
open class RecuperarClaveViewModel(application: Application) : AndroidViewModel(application) {
    protected open val repository = UsuarioRepository()

    private val _estado = MutableStateFlow(RecuperarClaveUiState())
    val estado: StateFlow<RecuperarClaveUiState> = _estado.asStateFlow()

    fun onCorreoChange(valor: String) = _estado.update { it.copy(correo = valor, correoError = null) }
    fun onCodigoChange(valor: String) = _estado.update { it.copy(codigo = valor.filter { c -> c.isDigit() }.take(6), codigoError = null) }
    fun onClaveChange(valor: String) = _estado.update { it.copy(clave = valor, claveError = null) }
    fun onConfirmacionChange(valor: String) = _estado.update { it.copy(confirmacion = valor, confirmacionError = null) }

    //Este es el bloque del paso 1: valida el correo y pide el código
    fun pedirCodigo() {
        val error = validarCorreo(_estado.value.correo)
        if (error != null) {
            _estado.update { it.copy(correoError = error) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = repository.pedirCodigo(_estado.value.correo)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, paso = 2, codigoEnviado = resultado.dato) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
            }
        }
    }

    //Este es el bloque del paso 2: valida el código y la clave nueva, y la guarda
    fun restablecer() {
        val e = _estado.value
        _estado.update {
            it.copy(
                codigoError = validarCodigo(e.codigo),
                claveError = validarClave(e.clave),
                confirmacionError = validarConfirmacion(e.clave, e.confirmacion)
            )
        }
        val r = _estado.value
        if (r.codigoError != null || r.claveError != null || r.confirmacionError != null) return

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = repository.restablecerClave(r.correo, r.codigo, r.clave)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, claveCambiada = true) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
            }
        }
    }

    //Este es el bloque que vuelve al paso 1 para cambiar el correo
    fun volverAlPaso1() = _estado.update { RecuperarClaveUiState(correo = it.correo) }
}
