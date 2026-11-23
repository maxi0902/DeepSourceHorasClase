package com.example.deepsourcehorasclase.viewmodel

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea

//Este es el bloque del estado de la pantalla Hoy
data class HoyUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val registrosHoy: List<Registro> = emptyList(),
    val totalHoy: Int = 0,
    val totalSemana: Int = 0,
    val esperadoSemana: Int = 2700,
    val proyectos: Map<Int, Proyecto> = emptyMap(),
    val tareas: Map<Int, Tarea> = emptyMap(),
    val feriadoHoy: String? = null
)
