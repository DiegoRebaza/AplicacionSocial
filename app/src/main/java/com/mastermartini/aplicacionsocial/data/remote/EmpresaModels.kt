package com.mastermartini.aplicacionsocial.data.remote

// El rol NO se envía: lo debe asignar el backend en este endpoint
data class RegistroEmpresaRequest(
    val nombre: String,          // persona de contacto
    val email: String,
    val password: String,
    val rut: String,             // formato 12345678-9
    val razonSocial: String,
    val nombreFantasia: String?,
    val giro: String,
    val direccion: String,
    val comuna: String,
    val ciudad: String,
    val region: String,
    val telefono: String,
    val tipoNegocio: String      // PANADERIA_PASTELERIA, GELATERIA, FOOD_SERVICE, RETAIL
)