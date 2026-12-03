package com.mastermartini.aplicacionsocial.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val URL_USUARIOS = "http://localhost:8081/"
    private const val URL_CURSOS = "http://localhost:8082/"

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    private fun retrofit(baseUrl: String) = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuariosApi: UsuariosApi by lazy { retrofit(URL_USUARIOS).create(UsuariosApi::class.java) }
    val cursosApi: CursosApi by lazy { retrofit(URL_CURSOS).create(CursosApi::class.java) }
}