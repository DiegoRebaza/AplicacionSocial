package com.mastermartini.aplicacionsocial.data.remote

import com.mastermartini.aplicacionsocial.model.Categoria
import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.model.Usuario
import com.mastermartini.aplicacionsocial.model.Receta

fun UsuarioResponse.aModelo() = Usuario(id = id, nombre = nombre, email = email, rol = rol)

fun CursoDto.aModelo() = Curso(
    id = id.toInt(),
    titulo = titulo.orEmpty(),
    descripcion = descripcion.orEmpty(),
    duracion = duracion.orEmpty(),
    categoria = categoria ?: Categoria.GENERAL,
    estado = runCatching { EstadoCurso.valueOf(estado.orEmpty()) }
        .getOrDefault(EstadoCurso.PENDIENTE),
    videoUri = videoUrl,
    autor = autorEmail.orEmpty()
)

fun RecetaDto.aModelo() = Receta(
    titulo = titulo.orEmpty(),
    ingredientes = ingredientes,
    pasos = pasos
)