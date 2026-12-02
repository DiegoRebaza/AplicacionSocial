package com.mastermartini.aplicacionsocial.model

enum class EstadoCurso(val etiqueta: String) {
    PENDIENTE("En revisión"),
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado")
}

data class Curso(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val duracion: String,
    val categoria: String = Categoria.GENERAL,
    val estado: EstadoCurso = EstadoCurso.APROBADO,
    // Uri del video subido por el usuario; null usa el video de demostración
    val videoUri: String? = null,
    // Email de quien subió el curso; vacío en los cursos iniciales
    val autor: String = ""
)

object Categoria {
    const val GENERAL = "General"
    const val PANADERIA = "Panadería y Pastelería"
    const val HELADERIA = "Heladería"
    const val FOOD_SERVICE = "Food Service"
    const val RETAIL = "Retail"

    /** Categorías que se pueden elegir pa subir un video */
    val seleccionables = listOf(PANADERIA, HELADERIA, FOOD_SERVICE, RETAIL)
}
