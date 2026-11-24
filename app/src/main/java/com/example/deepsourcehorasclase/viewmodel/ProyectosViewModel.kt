package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.minutosPorProyecto
import com.example.deepsourcehorasclase.model.minutosPorTarea
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.repository.UsuarioRepository
import com.example.deepsourcehorasclase.model.totalMinutos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

//Este es el bloque del ViewModel de Proyectos y del Detalle del proyecto (open para poder probarlo, como en la guía 15)
open class ProyectosViewModel(application: Application) : AndroidViewModel(application) {

    //Este es el bloque de los repositorios (las pruebas los cambian por unos con la API simulada)
    protected open val proyectoRepository = ProyectoRepository()
    protected open val registroRepository = RegistroRepository()
    protected open val usuarioRepository = UsuarioRepository()

    //Este es el bloque del estado de la lista de proyectos
    private val _lista = MutableStateFlow(ProyectosUiState())
    val lista: StateFlow<ProyectosUiState> = _lista

    //Este es el bloque del estado del detalle de un proyecto
    private val _detalle = MutableStateFlow(DetalleUiState())
    val detalle: StateFlow<DetalleUiState> = _detalle

    //Este es el bloque que carga los proyectos de la persona y sus horas de esta semana
    fun cargarProyectos(usuarioId: Int) {
        viewModelScope.launch {
            _lista.update { it.copy(cargando = true, error = null) }
            try {
                val lunes = lunesDeLaSemana(fechaDeHoy())
                val proyectos = proyectoRepository.delUsuario(usuarioId)
                val semana = registroRepository.registros(usuarioId, lunes, diasDeLaSemana(lunes).last())
                _lista.update {
                    it.copy(cargando = false, proyectos = proyectos, horasSemana = minutosPorProyecto(semana))
                }
            } catch (e: Exception) {
                _lista.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor") }
            }
        }
    }

    //Este es el bloque del buscador y del filtro por estado
    fun onBusquedaChange(texto: String) {
        _lista.update { it.copy(busqueda = texto) }
    }

    fun onFiltroChange(estado: String) {
        _lista.update { it.copy(filtro = estado) }
    }

    //Este es el bloque que carga el detalle: datos, líder, tareas y horas de la persona
    fun cargarDetalle(proyectoId: Int, usuarioId: Int) {
        viewModelScope.launch {
            _detalle.update { it.copy(cargando = true, error = null) }
            try {
                val hoy = fechaDeHoy()
                val lunes = lunesDeLaSemana(hoy)
                val proyecto = proyectoRepository.proyecto(proyectoId)
                val tareas = proyectoRepository.tareas(proyectoId)
                val misRegistros = registroRepository.registros(usuarioId, "2000-01-01", hoy)
                    .filter { it.proyectoId == proyectoId }

                //Este es el bloque del nombre del líder; si ms-usuarios está apagado, no se cae
                val lider = try {
                    usuarioRepository.usuario(proyecto.liderId).nombre
                } catch (e: Exception) {
                    "—"
                }

                _detalle.update {
                    it.copy(
                        cargando = false,
                        proyecto = proyecto,
                        lider = lider,
                        misTareas = tareas.filter { tarea -> tarea.usuarioId == usuarioId },
                        disponibles = tareas.filter { tarea -> tarea.usuarioId == null && tarea.estado != "DONE" },
                        horasPorTarea = minutosPorTarea(misRegistros),
                        horasSemana = totalMinutos(misRegistros.filter { registro -> registro.fecha >= lunes })
                    )
                }
            } catch (e: Exception) {
                _detalle.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor") }
            }
        }
    }

    //Este es el bloque que toma una tarea disponible
    fun tomarTarea(tareaId: Int, usuarioId: Int) {
        if (_detalle.value.tomando) return
        val nombre = _detalle.value.disponibles.find { it.id == tareaId }?.nombre ?: "la tarea"
        val proyectoId = _detalle.value.proyecto?.id ?: return

        _detalle.update { it.copy(tomando = true) }
        viewModelScope.launch {
            val mensaje = try {
                proyectoRepository.tomar(tareaId, usuarioId)
                "Tomaste «$nombre»"
            } catch (e: HttpException) {
                "Otra persona ya tomó esta tarea"
            } catch (e: Exception) {
                "No se pudo conectar con el servidor"
            }
            _detalle.update { it.copy(tomando = false, mensaje = mensaje) }
            cargarDetalle(proyectoId, usuarioId)
        }
    }

    //Este es el bloque que limpia el mensaje del Snackbar
    fun limpiarMensaje() {
        _detalle.update { it.copy(mensaje = "") }
    }
}
