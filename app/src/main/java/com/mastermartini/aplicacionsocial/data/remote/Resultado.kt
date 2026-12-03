package com.mastermartini.aplicacionsocial.data.remote

import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

sealed class Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

// Ejecuta una llamada de Retrofit y la traduce a Resultado
suspend fun <T> llamar(bloque: suspend () -> Response<T>): Resultado<T> =
    try {
        val respuesta = bloque()
        if (respuesta.isSuccessful) {
            @Suppress("UNCHECKED_CAST")
            Resultado.Exito((respuesta.body() ?: Unit) as T)
        } else {
            Resultado.Error(leerError(respuesta))
        }
    } catch (e: IOException) {
        Resultado.Error("Sin conexión con el servidor")
    } catch (e: Exception) {
        Resultado.Error("Error inesperado: ${e.message}")
    }

private fun leerError(respuesta: Response<*>): String =
    try {
        val json = respuesta.errorBody()?.string()
        Gson().fromJson(json, Map::class.java)?.get("error")?.toString()
            ?: "Error ${respuesta.code()}"
    } catch (e: Exception) {
        "Error ${respuesta.code()}"
    }
inline fun <T, R> Resultado<T>.mapear(transformar: (T) -> R): Resultado<R> =
    when (this) {
        is Resultado.Exito -> Resultado.Exito(transformar(datos))
        is Resultado.Error -> this
    }