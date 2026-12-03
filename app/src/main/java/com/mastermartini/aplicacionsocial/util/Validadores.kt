package com.mastermartini.aplicacionsocial.util

import androidx.annotation.StringRes
import com.mastermartini.aplicacionsocial.R

object Validadores {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    @StringRes
    fun email(valor: String): Int? =
        if (EMAIL.matches(valor)) null else R.string.err_email

    @StringRes
    fun password(valor: String): Int? =
        if (valor.length >= 6) null else R.string.err_password

    // Para editar perfil: vacío significa "no cambiar la contraseña"
    @StringRes
    fun passwordOpcional(valor: String): Int? =
        if (valor.isEmpty() || valor.length >= 6) null else R.string.err_password

    @StringRes
    fun nombre(valor: String): Int? =
        if (valor.isBlank()) R.string.err_nombre else null

    @StringRes
    fun codigo(valor: String): Int? =
        if (valor.length == 6 && valor.all { it.isDigit() }) null else R.string.err_codigo

    // ----- Subir video -----
    @StringRes
    fun tituloVideo(valor: String): Int? =
        if (valor.isBlank()) R.string.err_titulo_video else null

    @StringRes
    fun descripcionVideo(valor: String): Int? =
        if (valor.isBlank()) R.string.err_descripcion_video else null

    @StringRes
    fun enlaceYouTube(valor: String): Int? =
        if (extraerIdYouTube(valor.trim()) != null) null else R.string.youtube_error

    fun videoValido(titulo: String, descripcion: String, enlace: String): Boolean =
        tituloVideo(titulo) == null &&
                descripcionVideo(descripcion) == null &&
                enlaceYouTube(enlace) == null
}