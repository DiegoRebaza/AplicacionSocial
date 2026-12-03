package com.mastermartini.aplicacionsocial

import com.mastermartini.aplicacionsocial.data.remote.Resultado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.Response

// Reemplaza el hilo principal de Android por uno de prueba, para que viewModelScope funcione en JVM
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

// Respuesta de error con el formato de nuestro backend: {"error": "mensaje"}
fun <T> respuestaError(codigo: Int, mensaje: String): Response<T> =
    Response.error(codigo, """{"error":"$mensaje"}""".toResponseBody("application/json".toMediaType()))

// Extrae el dato de un Exito o falla el test con un mensaje claro
fun <T> Resultado<T>.exitoOFalla(): T =
    (this as? Resultado.Exito)?.datos ?: error("Se esperaba Exito pero fue: $this")