package com.mastermartini.aplicacionsocial.model

enum class Rol { USUARIO, ADMIN }

data class Usuario(
    val nombre: String,
    val email: String,
    val password: String,
    val rol: Rol = Rol.USUARIO
)
