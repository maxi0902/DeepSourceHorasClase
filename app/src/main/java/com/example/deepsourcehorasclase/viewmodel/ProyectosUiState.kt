package com.example.deepsourcehorasclase.viewmodel

import com.example.deepsourcehorasclase.model.Proyecto

//Este es el bloque del estado de la pantalla Proyectos
data class ProyectosUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val proyectos: List<Proyecto> = emptyList(),
    val horasSemana: Map<Int, Int> = emptyMap(),
    val busqueda: String = "",
    val filtro: String = "EN_CURSO"
)
