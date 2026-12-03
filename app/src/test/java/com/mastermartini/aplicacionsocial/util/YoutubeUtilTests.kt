package com.mastermartini.aplicacionsocial.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeUtilTest {

    @Test
    fun extraerId_deUrlWatch() {
        assertEquals("dQw4w9WgXcQ", extraerIdYouTube("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
    }

    @Test
    fun extraerId_deUrlCortaConParametros() {
        assertEquals("dQw4w9WgXcQ", extraerIdYouTube("https://youtu.be/dQw4w9WgXcQ?t=10"))
    }

    @Test
    fun extraerId_deShortsYEmbed() {
        assertEquals("abcdefghijk", extraerIdYouTube("https://www.youtube.com/shorts/abcdefghijk"))
        assertEquals("dQw4w9WgXcQ", extraerIdYouTube("https://www.youtube.com/embed/dQw4w9WgXcQ"))
    }

    @Test
    fun extraerId_sinIdDevuelveNull() {
        assertNull(extraerIdYouTube("https://youtube.com"))
    }

    @Test
    fun extraerId_idDeLargoIncorrectoDevuelveNull() {
        assertNull(extraerIdYouTube("https://youtu.be/corto"))
    }

    @Test
    fun extraerId_textoCualquieraDevuelveNull() {
        assertNull(extraerIdYouTube("REEMPLAZAR_ID"))
    }
}