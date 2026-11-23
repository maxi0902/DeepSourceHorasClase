package com.example.deepsourcehorasclase.viewmodel

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Tarea

//Este es el bloque del modelo del formulario; registroId tiene valor solo al corregir
data class RegistroUiState(
    val registroId: Int? = null,
    val proyectoId: Int? = null,
    val tareaId: Int? = null,
    val fecha: String = "",
    val horas: String = "",
    val minutos: String = "",
    val tipoHora: String = "REGULAR",
    val descripcion: String = "",
    val proyectos: List<Proyecto> = emptyList(),
    val tareas: List<Tarea> = emptyList(),
    val feriadoDelDia: String? = null,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val errorServidor: String? = null,
    val errores: RegistroErrores = RegistroErrores()
)
