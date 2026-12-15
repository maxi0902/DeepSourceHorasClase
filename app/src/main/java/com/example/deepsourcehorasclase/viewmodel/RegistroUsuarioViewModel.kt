package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.model.validarCargo
import com.example.deepsourcehorasclase.model.validarClave
import com.example.deepsourcehorasclase.model.validarConfirmacion
import com.example.deepsourcehorasclase.model.validarCorreo
import com.example.deepsourcehorasclase.model.validarNombre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Este es el bloque del estado del formulario Crear cuenta
data class RegistroUsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val cargo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val nombreError: String? = null,
    val correoError: String? = null,
    val cargoError: String? = null,
    val claveError: String? = null,
    val confirmacionError: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val cuentaCreada: Boolean = false
)

//Este es el bloque del ViewModel de Crear cuenta (open para poder probarlo)
open class RegistroUsuarioViewModel(application: Application) : AndroidViewModel(application) {
    protected open val repository = UsuarioRepository()

    private val _estado = MutableStateFlow(RegistroUsuarioUiState())
    val estado: StateFlow<RegistroUsuarioUiState> = _estado.asStateFlow()

    //Este es el bloque que guarda lo que se escribe y borra el error de ese campo
    fun onNombreChange(valor: String) = _estado.update { it.copy(nombre = valor, nombreError = null) }
    fun onCorreoChange(valor: String) = _estado.update { it.copy(correo = valor, correoError = null) }
    fun onCargoChange(valor: String) = _estado.update { it.copy(cargo = valor, cargoError = null) }
    fun onClaveChange(valor: String) = _estado.update { it.copy(clave = valor, claveError = null) }
    fun onConfirmacionChange(valor: String) = _estado.update { it.copy(confirmacion = valor, confirmacionError = null) }

    //Este es el bloque que valida todos los campos con las funciones de model/ValidacionesUsuario
    fun validarFormulario(): Boolean {
        val e = _estado.value
        _estado.update {
            it.copy(
                nombreError = validarNombre(e.nombre),
                correoError = validarCorreo(e.correo),
                cargoError = validarCargo(e.cargo),
                claveError = validarClave(e.clave),
                confirmacionError = validarConfirmacion(e.clave, e.confirmacion)
            )
        }
        val r = _estado.value
        return listOf(r.nombreError, r.correoError, r.cargoError, r.claveError, r.confirmacionError).all { it == null }
    }

    //Este es el bloque que crea la cuenta en ms-usuarios
    fun registrar() {
        if (!validarFormulario()) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val e = _estado.value
            when (val resultado = repository.registrar(e.nombre, e.correo, e.clave, e.cargo)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, cuentaCreada = true) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
            }
        }
    }
}
