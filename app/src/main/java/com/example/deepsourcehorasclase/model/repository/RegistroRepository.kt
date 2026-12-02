package com.example.deepsourcehorasclase.model.repository

import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.remote.ApiProyectos
import com.example.deepsourcehorasclase.model.remote.RetrofitInstance

//Este es el bloque del repositorio de registros: ahora los registros viven en ms-proyectos
open class RegistroRepository(private val api: ApiProyectos = RetrofitInstance.proyectos) {

    //Este es el bloque que pide los registros de una persona entre dos fechas
    open suspend fun registros(usuarioId: Int, desde: String, hasta: String): List<Registro> =
        api.registros(usuarioId, desde, hasta)

    //Este es el bloque que crea un registro (POST)
    open suspend fun crear(registro: Registro): Registro = api.crearRegistro(registro)

    //Este es el bloque que corrige un registro (PUT) usando su id
    open suspend fun corregir(registro: Registro): Registro =
        api.corregirRegistro(registro.id ?: 0, registro)

    //Este es el bloque que borra un registro (DELETE); true si el servidor respondió bien
    open suspend fun borrar(id: Int): Boolean = api.borrarRegistro(id).isSuccessful
}
