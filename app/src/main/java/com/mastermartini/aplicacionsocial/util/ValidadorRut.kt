package com.mastermartini.aplicacionsocial.util

object ValidadorRut {

    /** "12.345.678-5" -> "12345678-5" */
    fun normalizar(valor: String): String {
        val limpio = valor.filter { it != '.' && it != '-' && !it.isWhitespace() }.uppercase()
        return if (limpio.length < 2) limpio else "${limpio.dropLast(1)}-${limpio.last()}"
    }

    /** Valida formato y dígito verificador (módulo 11). */
    fun esValido(valor: String): Boolean {
        val rut = normalizar(valor)
        if (!Regex("^[0-9]{7,8}-[0-9K]$").matches(rut)) return false

        val (cuerpo, dv) = rut.split("-")
        var factor = 2
        var suma = 0
        for (c in cuerpo.reversed()) {
            suma += c.digitToInt() * factor
            factor = if (factor == 7) 2 else factor + 1
        }
        val esperado = when (val resto = 11 - suma % 11) {
            11 -> "0"
            10 -> "K"
            else -> resto.toString()
        }
        return dv == esperado
    }
}