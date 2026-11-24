package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.calcularMinutos
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.esperadoDeLaSemana
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.formatearHoras
import com.example.deepsourcehorasclase.model.hayErrores
import com.example.deepsourcehorasclase.model.local.AppDatabase
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.registrosDelDia
import com.example.deepsourcehorasclase.model.repository.FeriadoRepository
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.totalMinutos
import com.example.deepsourcehorasclase.model.validarRegistro
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Este es el bloque del ViewModel compartido por Hoy y Registrar horas (open para poder probarlo, como en la guía 15)
open class HorasViewModel(application: Application) : AndroidViewModel(application) {

    //Este es el bloque de los repositorios: dos microservicios y los feriados (las pruebas los cambian por unos con la API simulada)
    protected open val registroRepository = RegistroRepository()
    protected open val proyectoRepository = ProyectoRepository()
    protected open val feriadoRepository: FeriadoRepository by lazy { FeriadoRepository(AppDatabase.get(application).feriadoDao()) }

    //Este es el bloque del estado de la pantalla Hoy
    private val _hoy = MutableStateFlow(HoyUiState())
    val hoy: StateFlow<HoyUiState> = _hoy

    //Este es el bloque del estado del formulario
    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado

    //Este es el bloque del mensaje del Snackbar
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje

    //Este es el bloque que carga Hoy: proyectos, tareas, registros de la semana y feriados
    fun cargarHoy(usuarioId: Int) {
        viewModelScope.launch {
            _hoy.update { it.copy(cargando = true, error = null) }
            try {
                val hoy = fechaDeHoy()
                val lunes = lunesDeLaSemana(hoy)
                val domingo = diasDeLaSemana(lunes).last()
                val proyectos = proyectoRepository.todos().associateBy { it.id }
                val tareas = proyectoRepository.tareas().associateBy { it.id }
                val semana = registroRepository.registros(usuarioId, lunes, domingo)
                val feriados = feriadoRepository.feriadosDelAnio(hoy.substring(0, 4).toInt())
                val registrosHoy = registrosDelDia(semana, hoy)

                _hoy.value = HoyUiState(
                    cargando = false,
                    registrosHoy = registrosHoy,
                    totalHoy = totalMinutos(registrosHoy),
                    totalSemana = totalMinutos(semana),
                    esperadoSemana = esperadoDeLaSemana(lunes, feriados.map { it.fecha }),
                    proyectos = proyectos,
                    tareas = tareas,
                    feriadoHoy = feriados.find { it.fecha == hoy }?.nombre
                )
            } catch (e: Exception) {
                _hoy.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor") }
            }
        }
    }

    //Este es el bloque que prepara el formulario vacío (o con proyecto y tarea ya elegidos)
    fun nuevoRegistro(usuarioId: Int, proyectoId: Int? = null, tareaId: Int? = null) {
        _estado.value = RegistroUiState(proyectoId = proyectoId, tareaId = tareaId, fecha = fechaDeHoy())
        cargarListas(usuarioId)
    }

    //Este es el bloque que llena el formulario con un registro para corregirlo
    fun editarRegistro(registro: Registro) {
        _estado.value = RegistroUiState(
            registroId = registro.id,
            proyectoId = registro.proyectoId,
            tareaId = registro.tareaId,
            fecha = registro.fecha,
            horas = (registro.minutos / 60).toString(),
            minutos = (registro.minutos % 60).toString(),
            tipoHora = registro.tipoHora,
            descripcion = registro.descripcion ?: ""
        )
        cargarListas(registro.usuarioId)
    }

    //Este es el bloque que carga los proyectos y las tareas abiertas de la persona (también lo usa Reintentar)
    fun cargarListas(usuarioId: Int) {
        viewModelScope.launch {
            try {
                val proyectos = proyectoRepository.delUsuario(usuarioId).filter { it.estado != "COMPLETADO" }
                val tareas = proyectoRepository.tareas().filter {
                    it.usuarioId == usuarioId && (it.estado == "TODO" || it.estado == "DOING")
                }
                _estado.update { it.copy(proyectos = proyectos, tareas = tareas, errorServidor = null) }
                actualizarFeriado(_estado.value.fecha)
            } catch (e: Exception) {
                _estado.update { it.copy(errorServidor = "No se pudo conectar con el servidor") }
            }
        }
    }

    //Este es el bloque que busca si el día elegido es feriado
    private suspend fun actualizarFeriado(fecha: String) {
        val feriados = feriadoRepository.feriadosDelAnio(fecha.substring(0, 4).toInt())
        _estado.update { it.copy(feriadoDelDia = feriados.find { feriado -> feriado.fecha == fecha }?.nombre) }
    }

    //Este es el bloque que actualiza el proyecto y borra la tarea
    fun onProyectoChange(id: Int) {
        _estado.update { it.copy(proyectoId = id, tareaId = null, errores = it.errores.copy(proyecto = null, tarea = null)) }
    }

    //Este es el bloque que actualiza los demás campos y borra su error
    fun onTareaChange(id: Int) {
        _estado.update { it.copy(tareaId = id, errores = it.errores.copy(tarea = null)) }
    }

    fun onFechaChange(fecha: String) {
        _estado.update { it.copy(fecha = fecha, errores = it.errores.copy(fecha = null, duracion = null)) }
        viewModelScope.launch { actualizarFeriado(fecha) }
    }

    fun onHorasChange(valor: String) {
        _estado.update { it.copy(horas = valor, errores = it.errores.copy(horas = null, duracion = null)) }
    }

    fun onMinutosChange(valor: String) {
        _estado.update { it.copy(minutos = valor, errores = it.errores.copy(minutos = null, duracion = null)) }
    }

    fun onTipoHoraChange(codigo: String) {
        _estado.update { it.copy(tipoHora = codigo) }
    }

    fun onDescripcionChange(valor: String) {
        _estado.update { it.copy(descripcion = valor.take(200)) }
    }

    //Este es el bloque que guarda o corrige el registro en ms-proyectos
    fun guardarRegistro(usuarioId: Int) {
        val actual = _estado.value
        if (actual.guardando) return

        //Este es el bloque que revisa primero lo que se puede revisar sin internet
        val erroresLocales = validarRegistro(actual.proyectoId, actual.tareaId, actual.horas, actual.minutos, actual.fecha, fechaDeHoy(), 0)
        if (hayErrores(erroresLocales)) {
            _estado.update { it.copy(errores = erroresLocales) }
            return
        }
        val proyectoId = actual.proyectoId ?: return
        val tareaId = actual.tareaId ?: return

        _estado.update { it.copy(guardando = true, errorServidor = null) }
        viewModelScope.launch {
            try {
                //Este es el bloque que revisa que el día no pase de 24 horas (sin contar el que se corrige)
                val delDia = registroRepository.registros(usuarioId, actual.fecha, actual.fecha)
                val yaEseDia = totalMinutos(delDia.filter { it.id != actual.registroId })
                val errores = validarRegistro(proyectoId, tareaId, actual.horas, actual.minutos, actual.fecha, fechaDeHoy(), yaEseDia)
                if (hayErrores(errores)) {
                    _estado.update { it.copy(errores = errores, guardando = false) }
                    return@launch
                }

                val total = calcularMinutos(actual.horas, actual.minutos)
                val registro = Registro(
                    id = actual.registroId,
                    usuarioId = usuarioId,
                    proyectoId = proyectoId,
                    tareaId = tareaId,
                    fecha = actual.fecha,
                    minutos = total,
                    tipoHora = actual.tipoHora,
                    descripcion = actual.descripcion.ifBlank { null }
                )
                delay(700)

                if (actual.registroId == null) {
                    registroRepository.crear(registro)
                    val nombre = actual.proyectos.find { it.id == proyectoId }?.nombre ?: "el proyecto"
                    _mensaje.value = "Registraste ${formatearHoras(total)} en $nombre"
                } else {
                    registroRepository.corregir(registro)
                    _mensaje.value = "Guardaste los cambios"
                }
                cargarHoy(usuarioId)
                _estado.value = RegistroUiState(guardado = true)
            } catch (e: Exception) {
                _estado.update { it.copy(guardando = false, errorServidor = "No se pudo conectar con el servidor") }
            }
        }
    }

    //Este es el bloque que borra un registro de ms-proyectos
    fun eliminarRegistro(id: Int, usuarioId: Int) {
        viewModelScope.launch {
            try {
                if (registroRepository.borrar(id)) {
                    _mensaje.value = "Eliminaste el registro"
                }
                cargarHoy(usuarioId)
                if (_estado.value.registroId == id) {
                    _estado.value = RegistroUiState(guardado = true)
                }
            } catch (e: Exception) {
                //Este es el bloque del error: si se borraba desde Corregir, el aviso sale en el formulario
                if (_estado.value.registroId == id) {
                    _estado.update { it.copy(errorServidor = "No se pudo conectar con el servidor") }
                } else {
                    _mensaje.value = "No se pudo conectar con el servidor"
                }
            }
        }
    }

    //Este es el bloque que avisa que ya se volvió a Hoy
    fun limpiarGuardado() {
        _estado.update { it.copy(guardado = false) }
    }

    //Este es el bloque que limpia el formulario
    fun limpiarFormulario() {
        _estado.value = RegistroUiState()
    }

    //Este es el bloque que limpia el mensaje
    fun limpiarMensaje() {
        _mensaje.value = ""
    }
}
