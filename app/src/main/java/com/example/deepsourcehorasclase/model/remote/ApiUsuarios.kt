package com.example.deepsourcehorasclase.model.remote

import com.example.deepsourcehorasclase.model.LoginRequest
import com.example.deepsourcehorasclase.model.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

//Este es el bloque de los endpoints de ms-usuarios
interface ApiUsuarios {

    @POST("/api/v1/usuarios/login")
    suspend fun login(@Body datos: LoginRequest): Usuario

    @GET("/api/v1/usuarios/{id}")
    suspend fun usuario(@Path("id") id: Int): Usuario

    @GET("/api/v1/usuarios/{id}/equipo")
    suspend fun equipo(@Path("id") id: Int): List<Usuario>
}
