package com.mastermartini.aplicacionsocial.util

import com.mastermartini.aplicacionsocial.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadoresTest {

    // ----- email -----
    @Test
    fun email_conFormatoValido_noDevuelveError() {
        assertNull(Validadores.email("antonia@test.com"))
    }

    @Test
    fun email_sinArroba_devuelveError() {
        assertEquals(R.string.err_email, Validadores.email("antonia.test.com"))
    }

    @Test
    fun email_sinDominio_devuelveError() {
        assertEquals(R.string.err_email, Validadores.email("antonia@test"))
    }

    @Test
    fun email_vacio_devuelveError() {
        assertEquals(R.string.err_email, Validadores.email(""))
    }

    @Test
    fun email_conEspacios_devuelveError() {
        assertEquals(R.string.err_email, Validadores.email("antonia @test.com"))
    }

    // ----- password -----
    @Test
    fun password_conSeisCaracteres_esValida() {
        assertNull(Validadores.password("123456"))
    }

    @Test
    fun password_concincoCaracteres_devuelveError() {
        assertEquals(R.string.err_password, Validadores.password("12345"))
    }

    @Test
    fun password_vacia_devuelveError() {
        assertEquals(R.string.err_password, Validadores.password(""))
    }

    @Test
    fun passwordOpcional_vacia_significaNoCambiar() {
        assertNull(Validadores.passwordOpcional(""))
    }

    @Test
    fun passwordOpcional_corta_devuelveError() {
        assertEquals(R.string.err_password, Validadores.passwordOpcional("abc"))
    }

    @Test
    fun passwordOpcional_valida_noDevuelveError() {
        assertNull(Validadores.passwordOpcional("abcdef"))
    }

    // ----- nombre -----
    @Test
    fun nombre_conTexto_esValido() {
        assertNull(Validadores.nombre("Antonia Jara"))
    }

    @Test
    fun nombre_soloEspacios_devuelveError() {
        assertEquals(R.string.err_nombre, Validadores.nombre("   "))
    }

    // ----- código de recuperación -----
    @Test
    fun codigo_seisDigitos_esValido() {
        assertNull(Validadores.codigo("123456"))
    }

    @Test
    fun codigo_conLetras_devuelveError() {
        assertEquals(R.string.err_codigo, Validadores.codigo("12a456"))
    }

    @Test
    fun codigo_largoIncorrecto_devuelveError() {
        assertEquals(R.string.err_codigo, Validadores.codigo("12345"))
        assertEquals(R.string.err_codigo, Validadores.codigo("1234567"))
    }

    // ----- formulario de video -----
    @Test
    fun tituloYDescripcionVideo_vacios_devuelvenError() {
        assertEquals(R.string.err_titulo_video, Validadores.tituloVideo(" "))
        assertEquals(R.string.err_descripcion_video, Validadores.descripcionVideo(""))
    }

    @Test
    fun enlaceYouTube_formatosValidos_noDevuelvenError() {
        assertNull(Validadores.enlaceYouTube("https://youtu.be/dQw4w9WgXcQ"))
        assertNull(Validadores.enlaceYouTube("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertNull(Validadores.enlaceYouTube("  https://youtu.be/dQw4w9WgXcQ  "))
    }

    @Test
    fun enlaceYouTube_invalido_devuelveError() {
        assertEquals(R.string.youtube_error, Validadores.enlaceYouTube("https://google.com"))
    }

    @Test
    fun videoValido_requiereLosTresCampos() {
        val enlace = "https://youtu.be/dQw4w9WgXcQ"
        assertTrue(Validadores.videoValido("Titulo", "Descripcion", enlace))
        assertFalse(Validadores.videoValido("", "Descripcion", enlace))
        assertFalse(Validadores.videoValido("Titulo", "", enlace))
        assertFalse(Validadores.videoValido("Titulo", "Descripcion", "nada"))
    }
}