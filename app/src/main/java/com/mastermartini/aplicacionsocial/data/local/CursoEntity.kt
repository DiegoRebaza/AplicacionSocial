package com.mastermartini.aplicacionsocial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cursos")
data class CursoEntity(
    @PrimaryKey val id: Int,
    val titulo: String,
    val descripcion: String,
    val duracion: String,
    val categoria: String,
    val estado: String,
    val videoUri: String?,
    val autor: String
)