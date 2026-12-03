package com.mastermartini.aplicacionsocial.data.local

import com.mastermartini.aplicacionsocial.model.Curso
import com.mastermartini.aplicacionsocial.model.EstadoCurso

fun Curso.aEntidad() = CursoEntity(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    duracion = duracion,
    categoria = categoria,
    estado = estado.name,
    videoUri = videoUri,
    autor = autor
)

fun CursoEntity.aModelo() = Curso(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    duracion = duracion,
    categoria = categoria,
    estado = runCatching { EstadoCurso.valueOf(estado) }.getOrDefault(EstadoCurso.PENDIENTE),
    videoUri = videoUri,
    autor = autor
)