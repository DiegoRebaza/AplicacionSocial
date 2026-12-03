package com.mastermartini.aplicacionsocial.data.remote

import com.mastermartini.aplicacionsocial.model.Rol

data class RegisterRequest(val nombre: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class UpdateRequest(val nombre: String, val password: String? = null)
data class RecuperarRequest(val email: String)
data class ConfirmarRecuperacionRequest(val email: String, val codigo: String, val nuevaPassword: String)
data class CambiarRolRequest(val rol: Rol)

data class UsuarioResponse(val id: Long, val nombre: String, val email: String, val rol: Rol)

data class CursoRequest(
    val titulo: String,
    val descripcion: String,
    val duracion: String?,
    val categoria: String,
    val videoUrl: String,
    val autorEmail: String
)

data class CursoDto(
    val id: Long,
    val titulo: String?,
    val descripcion: String?,
    val duracion: String?,
    val categoria: String?,
    val estado: String?,
    val videoUrl: String?,
    val autorEmail: String?
)

data class EstadoRequest(val estado: String)

data class RecetaRequest(val titulo: String, val ingredientes: List<String>, val pasos: List<String>)
data class RecetaDto(
    val id: Long?,
    val cursoId: Long?,
    val titulo: String?,
    val ingredientes: List<String> = emptyList(),
    val pasos: List<String> = emptyList()
)