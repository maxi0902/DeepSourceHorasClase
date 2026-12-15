package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Resultado
import com.example.deepsourcehorasclase.model.Rol
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Este es el bloque del estado de la pantalla Usuarios (solo el administrador)
data class UsuariosUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val usuarios: List<Usuario> = emptyList(),
    val filtro: String? = null,
    val mensaje: String? = null
) {
    //Este es el bloque de la lista filtrada por rol (null = todos)
    val visibles: List<Usuario> get() = if (filtro == null) usuarios else usuarios.filter { it.perfil == filtro }
}

//Este es el bloque del ViewModel de Usuarios: lista, cambia roles y borra cuentas (open para poder probarlo)
open class UsuariosViewModel(application: Application) : AndroidViewModel(application) {
    protected open val repository = UsuarioRepository()

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    //Este es el bloque que carga todas las cuentas
    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            when (val resultado = repository.listar()) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, usuarios = resultado.dato) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun filtrar(codigoRol: String?) = _estado.update { it.copy(filtro = codigoRol) }

    //Este es el bloque que cambia el rol y reemplaza a la persona en la lista
    fun cambiarRol(usuario: Usuario, rol: Rol) {
        if (usuario.perfil == rol.codigo) return
        viewModelScope.launch {
            when (val resultado = repository.cambiarRol(usuario.id, rol.codigo)) {
                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(
                        usuarios = estado.usuarios.map { if (it.id == usuario.id) resultado.dato else it },
                        mensaje = "${usuario.nombre} ahora es ${rol.nombre}"
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = resultado.mensaje) }
            }
        }
    }

    //Este es el bloque que borra una cuenta; el administrador no se puede borrar a sí mismo
    fun eliminar(usuario: Usuario, adminId: Int) {
        if (usuario.id == adminId) {
            _estado.update { it.copy(mensaje = "No puedes borrar tu propia cuenta") }
            return
        }
        viewModelScope.launch {
            when (val resultado = repository.eliminar(usuario.id)) {
                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(usuarios = estado.usuarios.filter { it.id != usuario.id }, mensaje = "Cuenta de ${usuario.nombre} borrada")
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = resultado.mensaje) }
            }
        }
    }

    //Este es el bloque que limpia el mensaje cuando el Snackbar ya se mostró
    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
