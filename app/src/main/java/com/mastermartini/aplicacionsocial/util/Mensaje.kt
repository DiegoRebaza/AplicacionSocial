package com.mastermartini.aplicacionsocial.util

import androidx.annotation.StringRes

sealed interface Mensaje {
    data class Res(@StringRes val id: Int) : Mensaje
    data class Texto(val valor: String) : Mensaje
}