package com.example.deepsourcehorasclase.model.repository

import com.example.deepsourcehorasclase.model.local.dao.FeriadoDao
import com.example.deepsourcehorasclase.model.local.entity.FeriadoEntity
import com.example.deepsourcehorasclase.model.remote.ApiFeriados
import com.example.deepsourcehorasclase.model.remote.RetrofitInstance

//Este es el bloque del repositorio de feriados: primero Room y, si no hay, la API externa
open class FeriadoRepository(
    private val dao: FeriadoDao,
    private val api: ApiFeriados = RetrofitInstance.feriados
) {

    open suspend fun feriadosDelAnio(anio: Int): List<FeriadoEntity> {
        //Este es el bloque que usa la copia guardada si ya existe
        val guardados = dao.delAnio(anio.toString())
        if (guardados.isNotEmpty()) {
            return guardados
        }

        //Este es el bloque que pide a la API, guarda solo los feriados nacionales y los entrega
        return try {
            val nuevos = api.feriados(anio)
                .filter { it.global }
                .map { FeriadoEntity(it.date, it.localName) }
            dao.insertar(nuevos)
            nuevos
        } catch (e: Exception) {
            emptyList()
        }
    }
}
