package com.mastermartini.aplicacionsocial.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuariosApi {

    @POST("api/usuarios/register")
    suspend fun register(@Body body: RegisterRequest): Response<UsuarioResponse>

    @POST("api/usuarios/login")
    suspend fun login(@Body body: LoginRequest): Response<UsuarioResponse>
    @POST("api/usuarios/register-empresa")
    suspend fun registrarEmpresa(@Body body: RegistroEmpresaRequest): Response<UsuarioResponse>
    @POST("api/usuarios/recuperar")
    suspend fun recuperar(@Body body: RecuperarRequest): Response<Map<String, String>>

    @POST("api/usuarios/recuperar/confirmar")
    suspend fun confirmarRecuperacion(@Body body: ConfirmarRecuperacionRequest): Response<Map<String, String>>

    @GET("api/usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<UsuarioResponse>

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body body: UpdateRequest): Response<UsuarioResponse>

    @GET("api/usuarios")
    suspend fun listar(@Header("X-Usuario-Rol") rol: String): Response<List<UsuarioResponse>>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Header("X-Usuario-Rol") rol: String,
        @Body body: CambiarRolRequest
    ): Response<UsuarioResponse>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long, @Header("X-Usuario-Rol") rol: String): Response<Unit>
}