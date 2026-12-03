package com.mastermartini.aplicacionsocial.util

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object IdiomaManager {
    const val ES = "es"
    const val EN = "en"

    private const val PREFS = "ajustes"
    private const val KEY = "idioma"

    fun actual(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, ES) ?: ES

    // Se llama desde attachBaseContext de la Activity
    fun aplicar(base: Context): Context {
        val locale = Locale.forLanguageTag(actual(base))
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    fun cambiar(activity: Activity, codigo: String) {
        if (codigo == actual(activity)) return
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, codigo).apply()
        activity.recreate()
    }
}