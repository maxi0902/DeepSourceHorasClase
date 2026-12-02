package com.example.deepsourcehorasclase.model.repository

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.remote.RetrofitInstance

//Este es el bloque del repositorio de proyectos y tareas: habla con ms-proyectos
open class ProyectoRepository(private val api: ApiProyectos = RetrofitInstance.proyectos) {

    //Este es el bloque que pide todos los proyectos (para los nombres y colores)
    open suspend fun todos(): List<Proyecto> = api.proyectos()

    //Este es el bloque que pide solo los proyectos donde está una persona
    open suspend fun delUsuario(usuarioId: Int): List<Proyecto> = api.proyectos(usuarioId)

    //Este es el bloque que pide un proyecto
    open suspend fun proyecto(id: Int): Proyecto = api.proyecto(id)

    //Este es el bloque que pide las tareas de un proyecto, o todas
    open suspend fun tareas(proyectoId: Int? = null): List<Tarea> = api.tareas(proyectoId)

    //Este es el bloque que toma una tarea; si otra persona ya la tomó, el servidor responde 409
    open suspend fun tomar(tareaId: Int, usuarioId: Int): Tarea = api.tomarTarea(tareaId, usuarioId)
}
