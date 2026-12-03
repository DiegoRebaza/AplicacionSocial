package com.mastermartini.aplicacionsocial.data.remote

import com.mastermartini.aplicacionsocial.respuestaError
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ResultadoTest {

    @Test
    fun llamar_respuestaExitosa_devuelveExitoConElCuerpo() = runTest {
        val r = llamar { Response.success("hola") }
        assertEquals(Resultado.Exito("hola"), r)
    }

    @Test
    fun llamar_exitoSinCuerpo_devuelveExitoUnit() = runTest {
        // Caso de DELETE: el servidor responde 204 sin cuerpo
        val r = llamar<Unit> { Response.success<Unit>(null) }
        assertEquals(Resultado.Exito(Unit), r)
    }

    @Test
    fun llamar_errorDelBackend_leeElMensajeDelCampoError() = runTest {
        val r = llamar<String> { respuestaError(401, "Credenciales inválidas") }
        assertEquals(Resultado.Error("Credenciales inválidas"), r)
    }

    @Test
    fun llamar_errorConCuerpoQueNoEsJson_usaElCodigoHttp() = runTest {
        val r = llamar<String> {
            Response.error(500, "no es json".toResponseBody(null))
        }
        assertEquals(Resultado.Error("Error 500"), r)
    }

    @Test
    fun llamar_errorConCuerpoVacio_usaElCodigoHttp() = runTest {
        val r = llamar<String> { Response.error(404, "".toResponseBody(null)) }
        assertEquals(Resultado.Error("Error 404"), r)
    }

    @Test
    fun llamar_sinRed_devuelveMensajeDeConexion() = runTest {
        val r = llamar<String> { throw IOException("sin red") }
        assertEquals(Resultado.Error("Sin conexión con el servidor"), r)
    }

    @Test
    fun llamar_excepcionInesperada_devuelveMensajeGenerico() = runTest {
        val r = llamar<String> { throw IllegalStateException("boom") }
        assertEquals(Resultado.Error("Error inesperado: boom"), r)
    }

    @Test
    fun mapear_enExito_transformaElDato() {
        val r: Resultado<Int> = Resultado.Exito(2)
        assertEquals(Resultado.Exito("4"), r.mapear { (it * 2).toString() })
    }

    @Test
    fun mapear_enError_conservaElError() {
        val error: Resultado<Int> = Resultado.Error("falló")
        assertSame(error, error.mapear { it.toString() })
    }
}