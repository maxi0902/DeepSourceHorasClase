package com.example.deepsourcehorasclase.model.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//Este es el bloque que configura Retrofit una sola vez para cada servidor
object RetrofitInstance {

    //Este es el bloque de ms-usuarios (10.0.2.2 es el computador visto desde el emulador)
    val usuarios: ApiUsuarios by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8081")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiUsuarios::class.java)
    }

    //Este es el bloque de ms-proyectos
    val proyectos: ApiProyectos by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8082")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiProyectos::class.java)
    }

    //Este es el bloque de la API externa de feriados
    val feriados: ApiFeriados by lazy {
        Retrofit.Builder()
            .baseUrl("https://date.nager.at")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiFeriados::class.java)
    }
}
