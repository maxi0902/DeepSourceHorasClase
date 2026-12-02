package com.example.deepsourcehorasclase.model.remote

import com.example.deepsourcehorasclase.model.Feriado
import retrofit2.http.GET
import retrofit2.http.Path

//Este es el bloque del endpoint de la API externa de feriados de Chile
interface ApiFeriados {

    @GET("/api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriados(@Path("anio") anio: Int): List<Feriado>
}
