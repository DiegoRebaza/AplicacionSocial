package com.mastermartini.aplicacionsocial.model

enum class Rol { USUARIO, ADMIN, MODERADOR, EMPRESA }

data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: Rol = Rol.USUARIO
)