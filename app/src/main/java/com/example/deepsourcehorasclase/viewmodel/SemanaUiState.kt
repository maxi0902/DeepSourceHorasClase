package com.example.deepsourcehorasclase.viewmodel

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea

//Este es el bloque del estado de la pantalla Semana
data class SemanaUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val lunes: String = "",
    val dias: List<String> = emptyList(),
    val minutosPorDia: List<Int> = emptyList(),
    val total: Int = 0,
    val esperado: Int = 2700,
    val porProyecto: Map<Int, Int> = emptyMap(),
    val registros: List<Registro> = emptyList(),
    val proyectos: Map<Int, Proyecto> = emptyMap(),
    val tareas: Map<Int, Tarea> = emptyMap(),
    val diaElegido: String? = null,
    val sinFeriados: Boolean = false,
    val esSemanaActual: Boolean = true
)
