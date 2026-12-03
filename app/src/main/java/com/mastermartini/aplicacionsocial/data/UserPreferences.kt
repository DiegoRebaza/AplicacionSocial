package com.mastermartini.aplicacionsocial.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mastermartini.aplicacionsocial.model.Rol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "master_martini_prefs")

private val ID_KEY = longPreferencesKey("user_id")
private val NOMBRE_KEY = stringPreferencesKey("user_nombre")
private val EMAIL_KEY = stringPreferencesKey("user_email")
private val ROL_KEY = stringPreferencesKey("user_rol")

data class SesionGuardada(val id: Long, val nombre: String, val email: String, val rol: Rol)

class UserPreferences(context: Context) {

    private val dataStore = context.dataStore

    /** Sesión guardada con "Recordarme", o null si no hay ninguna. */
    val sesionFlow: Flow<SesionGuardada?> = dataStore.data.map { p ->
        val id = p[ID_KEY]
        val email = p[EMAIL_KEY]
        val rol = p[ROL_KEY]?.let { runCatching { Rol.valueOf(it) }.getOrNull() }
        if (id == null || email == null || rol == null) null
        else SesionGuardada(id, p[NOMBRE_KEY] ?: email, email, rol)
    }

    suspend fun guardarSesion(sesion: SesionGuardada) {
        dataStore.edit {
            it[ID_KEY] = sesion.id
            it[NOMBRE_KEY] = sesion.nombre
            it[EMAIL_KEY] = sesion.email
            it[ROL_KEY] = sesion.rol.name
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }
}