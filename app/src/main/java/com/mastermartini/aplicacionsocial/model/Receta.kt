package com.mastermartini.aplicacionsocial.model

data class Receta(
    val titulo: String,
    val ingredientes: List<String>,
    val pasos: List<String>
)