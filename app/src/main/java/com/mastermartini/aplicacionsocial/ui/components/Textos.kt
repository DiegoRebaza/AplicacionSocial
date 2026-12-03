package com.mastermartini.aplicacionsocial.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.model.Categoria
import com.mastermartini.aplicacionsocial.model.EstadoCurso
import com.mastermartini.aplicacionsocial.util.Mensaje

@Composable
fun Mensaje.texto(): String = when (this) {
    is Mensaje.Res -> stringResource(id)
    is Mensaje.Texto -> valor
}

@Composable
fun String.categoriaTexto(): String = when (this) {
    Categoria.GENERAL -> stringResource(R.string.cat_general)
    Categoria.PANADERIA -> stringResource(R.string.cat_panaderia)
    Categoria.HELADERIA -> stringResource(R.string.cat_heladeria)
    Categoria.FOOD_SERVICE -> stringResource(R.string.cat_food_service)
    Categoria.RETAIL -> stringResource(R.string.cat_retail)
    else -> this
}

@Composable
fun EstadoCurso.texto(): String = stringResource(
    when (this) {
        EstadoCurso.PENDIENTE -> R.string.estado_pendiente
        EstadoCurso.APROBADO -> R.string.estado_aprobado
        EstadoCurso.RECHAZADO -> R.string.estado_rechazado
    }
)