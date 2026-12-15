package com.example.deepsourcehorasclase.model.remote

import com.example.deepsourcehorasclase.model.LoginRequest
import com.example.deepsourcehorasclase.model.PerfilRequest
import com.example.deepsourcehorasclase.model.RecuperarRequest
import com.example.deepsourcehorasclase.model.RecuperarRespuesta
import com.example.deepsourcehorasclase.model.RegistroUsuarioRequest
import com.example.deepsourcehorasclase.model.RestablecerRequest
import com.example.deepsourcehorasclase.model.RolRequest
import com.example.deepsourcehorasclase.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

//Este es el bloque de los endpoints de ms-usuarios
interface ApiUsuarios {

    @POST("/api/v1/usuarios/login")
    suspend fun login(@Body datos: LoginRequest): Usuario

    @GET("/api/v1/usuarios/{id}")
    suspend fun usuario(@Path("id") id: Int): Usuario

    @GET("/api/v1/usuarios/{id}/equipo")
    suspend fun equipo(@Path("id") id: Int): List<Usuario>

    //Este es el bloque del CRUD de cuentas
    @GET("/api/v1/usuarios")
    suspend fun listar(): List<Usuario>

    @POST("/api/v1/usuarios")
    suspend fun registrar(@Body datos: RegistroUsuarioRequest): Usuario

    @PUT("/api/v1/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body datos: PerfilRequest): Usuario

    @PUT("/api/v1/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Int, @Body datos: RolRequest): Usuario

    @DELETE("/api/v1/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Int)

    //Este es el bloque de recuperar la contraseña
    @POST("/api/v1/usuarios/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequest): RecuperarRespuesta

    @POST("/api/v1/usuarios/restablecer")
    suspend fun restablecer(@Body datos: RestablecerRequest)
}
