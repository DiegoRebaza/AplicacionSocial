package com.mastermartini.aplicacionsocial.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CursosApi {

    @GET("api/cursos")
    suspend fun listar(@Query("estado") estado: String? = null): Response<List<CursoDto>>

    @GET("api/cursos/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<CursoDto>

    @POST("api/cursos")
    suspend fun crear(@Header("X-Usuario-Rol") rol: String, @Body body: CursoRequest): Response<CursoDto>

    @PUT("api/cursos/{id}")
    suspend fun editar(@Path("id") id: Long, @Body body: CursoRequest): Response<CursoDto>

    @PATCH("api/cursos/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Header("X-Usuario-Rol") rol: String,
        @Body body: EstadoRequest
    ): Response<CursoDto>

    @DELETE("api/cursos/{id}")
    suspend fun eliminar(@Path("id") id: Long, @Header("X-Usuario-Rol") rol: String): Response<Unit>

    @GET("api/cursos/{id}/receta")
    suspend fun receta(@Path("id") id: Long): Response<RecetaDto>

    @PUT("api/cursos/{id}/receta")
    suspend fun guardarReceta(@Path("id") id: Long, @Body body: RecetaRequest): Response<RecetaDto>
}