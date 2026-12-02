package com.example.deepsourcehorasclase.model.remote

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

//Este es el bloque de los endpoints de ms-proyectos
interface ApiProyectos {

    //Este es el bloque de proyectos y tareas
    @GET("/api/v1/proyectos")
    suspend fun proyectos(@Query("usuarioId") usuarioId: Int? = null): List<Proyecto>

    @GET("/api/v1/proyectos/{id}")
    suspend fun proyecto(@Path("id") id: Int): Proyecto

    @GET("/api/v1/tareas")
    suspend fun tareas(@Query("proyectoId") proyectoId: Int? = null): List<Tarea>

    @PUT("/api/v1/tareas/{id}/tomar/{usuarioId}")
    suspend fun tomarTarea(@Path("id") id: Int, @Path("usuarioId") usuarioId: Int): Tarea

    //Este es el bloque de los registros de horas
    @GET("/api/v1/registros")
    suspend fun registros(
        @Query("usuarioId") usuarioId: Int,
        @Query("desde") desde: String,
        @Query("hasta") hasta: String
    ): List<Registro>

    @POST("/api/v1/registros")
    suspend fun crearRegistro(@Body registro: Registro): Registro

    @PUT("/api/v1/registros/{id}")
    suspend fun corregirRegistro(@Path("id") id: Int, @Body registro: Registro): Registro

    @DELETE("/api/v1/registros/{id}")
    suspend fun borrarRegistro(@Path("id") id: Int): Response<Unit>
}
