package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Usuario
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.registrosDelDia
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.model.totalMinutos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Este es el bloque de una fila del equipo: la persona y sus horas
data class FilaEquipo(
    val usuario: Usuario,
    val minutosSemana: Int,
    val minutosHoy: Int
)

//Este es el bloque del estado de la pantalla Equipo
data class EquipoUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val filas: List<FilaEquipo> = emptyList()
)

//Este es el bloque del ViewModel de Equipo (solo lo usa el líder; open para poder probarlo, como en la guía 15)
open class EquipoViewModel(application: Application) : AndroidViewModel(application) {

    //Este es el bloque de los repositorios: personas de ms-usuarios y horas de ms-proyectos (las pruebas los cambian)
    protected open val usuarioRepository = UsuarioRepository()
    protected open val registroRepository = RegistroRepository()

    private val _equipo = MutableStateFlow(EquipoUiState())
    val equipo: StateFlow<EquipoUiState> = _equipo

    //Este es el bloque que carga el equipo y las horas de cada integrante esta semana
    fun cargarEquipo(liderId: Int) {
        viewModelScope.launch {
            _equipo.update { it.copy(cargando = true, error = null) }
            try {
                val hoy = fechaDeHoy()
                val lunes = lunesDeLaSemana(hoy)
                val domingo = diasDeLaSemana(lunes).last()
                val filas = mutableListOf<FilaEquipo>()
                for (integrante in usuarioRepository.equipo(liderId)) {
                    val semana = registroRepository.registros(integrante.id, lunes, domingo)
                    filas.add(FilaEquipo(integrante, totalMinutos(semana), totalMinutos(registrosDelDia(semana, hoy))))
                }
                _equipo.value = EquipoUiState(cargando = false, filas = filas)
            } catch (e: Exception) {
                _equipo.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor") }
            }
        }
    }
}
