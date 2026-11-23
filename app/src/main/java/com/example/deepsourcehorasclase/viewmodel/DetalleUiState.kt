package com.example.deepsourcehorasclase.viewmodel

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Tarea

//Este es el bloque del estado de la pantalla Detalle del proyecto
data class DetalleUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val proyecto: Proyecto? = null,
    val lider: String = "",
    val misTareas: List<Tarea> = emptyList(),
    val disponibles: List<Tarea> = emptyList(),
    val horasPorTarea: Map<Int, Int> = emptyMap(),
    val horasSemana: Int = 0,
    val tomando: Boolean = false,
    val mensaje: String = ""
)
