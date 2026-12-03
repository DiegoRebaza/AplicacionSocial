package com.mastermartini.aplicacionsocial.navigation

object Rutas {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val UPLOAD = "upload"
    const val PERFIL = "perfil"
    const val ADMIN = "admin"

    const val CATALOGO = "catalogo"

    const val REGISTER_EMPRESA = "register_empresa"
    const val CONTACTO = "contacto"
    const val SPLASH = "splash"

    const val RECUPERAR = "recuperar"

    const val ARG_CURSO_ID = "cursoId"
    const val VIDEO = "video/{$ARG_CURSO_ID}"
    const val RECETA = "receta/{$ARG_CURSO_ID}"

    fun video(cursoId: Int) = "video/$cursoId"
    fun receta(cursoId: Int) = "receta/$cursoId"
}
