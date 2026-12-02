package com.example.deepsourcehorasclase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehorasclase.model.csvDeLaSemana
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.esperadoDeLaSemana
import com.example.deepsourcehorasclase.model.fechaDeHoy
import com.example.deepsourcehorasclase.model.haySemanaSiguiente
import com.example.deepsourcehorasclase.model.local.AppDatabase
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.minutosPorDia
import com.example.deepsourcehorasclase.model.minutosPorProyecto
import com.example.deepsourcehorasclase.model.repository.FeriadoRepository
import com.example.deepsourcehorasclase.model.repository.ProyectoRepository
import com.example.deepsourcehorasclase.model.repository.RegistroRepository
import com.example.deepsourcehorasclase.model.totalMinutos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

//Este es el bloque del ViewModel de la pantalla Semana (open para poder probarlo, como en la guía 15)
open class SemanaViewModel(application: Application) : AndroidViewModel(application) {

    //Este es el bloque de los repositorios (las pruebas los cambian por unos con la API simulada)
    protected open val registroRepository = RegistroRepository()
    protected open val proyectoRepository = ProyectoRepository()
    protected open val feriadoRepository: FeriadoRepository by lazy { FeriadoRepository(AppDatabase.get(application).feriadoDao()) }

    //Este es el bloque del estado de la semana
    private val _semana = MutableStateFlow(SemanaUiState())
    val semana: StateFlow<SemanaUiState> = _semana

    //Este es el bloque que carga una semana: registros, proyectos, tareas y feriados
    fun cargarSemana(usuarioId: Int, lunes: String = lunesDeLaSemana(fechaDeHoy())) {
        viewModelScope.launch {
            _semana.update { it.copy(cargando = true, error = null, lunes = lunes) }
            try {
                val dias = diasDeLaSemana(lunes)
                val registros = registroRepository.registros(usuarioId, lunes, dias.last())
                val proyectos = proyectoRepository.todos().associateBy { it.id }
                val tareas = proyectoRepository.tareas().associateBy { it.id }

                //Este es el bloque de los feriados de los años que toca la semana (puede cruzar de año)
                val feriados = feriadoRepository.feriadosDelAnio(dias.first().substring(0, 4).toInt()) +
                    if (dias.last().substring(0, 4) != dias.first().substring(0, 4))
                        feriadoRepository.feriadosDelAnio(dias.last().substring(0, 4).toInt()) else emptyList()

                //Este es el bloque que descarta la respuesta si mientras tanto se pidió otra semana
                if (_semana.value.lunes != lunes) return@launch

                _semana.value = SemanaUiState(
                    cargando = false,
                    lunes = lunes,
                    dias = dias,
                    minutosPorDia = minutosPorDia(registros, dias),
                    total = totalMinutos(registros),
                    esperado = esperadoDeLaSemana(lunes, feriados.map { it.fecha }),
                    porProyecto = minutosPorProyecto(registros),
                    registros = registros,
                    proyectos = proyectos,
                    tareas = tareas,
                    sinFeriados = feriados.isEmpty(),
                    esSemanaActual = lunes == lunesDeLaSemana(fechaDeHoy())
                )
            } catch (e: Exception) {
                _semana.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor") }
            }
        }
    }

    //Este es el bloque de las flechas para cambiar de semana
    fun semanaAnterior(usuarioId: Int) {
        val lunes = LocalDate.parse(_semana.value.lunes).minusDays(7).toString()
        cargarSemana(usuarioId, lunes)
    }

    fun semanaSiguiente(usuarioId: Int) {
        if (!haySemanaSiguiente(_semana.value.lunes, fechaDeHoy())) return
        val lunes = LocalDate.parse(_semana.value.lunes).plusDays(7).toString()
        cargarSemana(usuarioId, lunes)
    }

    //Este es el bloque que escribe el CSV de la semana en la carpeta caché y entrega el archivo
    fun crearCsv(): File {
        val estado = _semana.value
        val carpeta = File(getApplication<Application>().cacheDir, "informes")
        carpeta.mkdirs()
        val archivo = File(carpeta, "semana-${estado.lunes}.csv")
        archivo.writeText(csvDeLaSemana(estado.registros, estado.proyectos, estado.tareas))
        return archivo
    }

    //Este es el bloque que elige un día del gráfico (tocar el mismo día lo cierra)
    fun elegirDia(fecha: String?) {
        _semana.update { it.copy(diaElegido = if (it.diaElegido == fecha) null else fecha) }
    }
}
