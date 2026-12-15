package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.local.guardarSesion
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.model.validarCargo
import com.example.deepsourcehorasclase.model.validarNombre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Este es el bloque del estado de Editar perfil
data class EditarPerfilUiState(
    val nombre: String = "",
    val cargo: String = "",
    val nombreError: String? = null,
    val cargoError: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val guardado: Boolean = false
)

//Este es el bloque del ViewModel de Editar perfil (open para poder probarlo)
open class EditarPerfilViewModel(application: Application) : AndroidViewModel(application) {
    protected open val repository = UsuarioRepository()

    private val _estado = MutableStateFlow(EditarPerfilUiState())
    val estado: StateFlow<EditarPerfilUiState> = _estado.asStateFlow()

    //Este es el bloque que llena el formulario con los datos actuales
    fun cargar(usuario: Usuario) {
        _estado.value = EditarPerfilUiState(nombre = usuario.nombre, cargo = usuario.cargo)
    }

    fun onNombreChange(valor: String) = _estado.update { it.copy(nombre = valor, nombreError = null, guardado = false) }
    fun onCargoChange(valor: String) = _estado.update { it.copy(cargo = valor, cargoError = null, guardado = false) }

    //Este es el bloque que valida, guarda en ms-usuarios y actualiza la sesión local
    fun guardar(usuarioId: Int) {
        val e = _estado.value
        _estado.update { it.copy(nombreError = validarNombre(e.nombre), cargoError = validarCargo(e.cargo)) }
        if (_estado.value.nombreError != null || _estado.value.cargoError != null) return

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = repository.actualizarPerfil(usuarioId, e.nombre, e.cargo)) {
                is Resultado.Exito -> {
                    guardarEnSesion(resultado.dato)
                    _estado.update { it.copy(cargando = false, guardado = true) }
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
            }
        }
    }

    //Este es el bloque que guarda los datos nuevos en DataStore (las pruebas lo cambian porque no hay teléfono)
    protected open suspend fun guardarEnSesion(usuario: Usuario) {
        guardarSesion(getApplication(), usuario)
    }
}
