package com.mastermartini.aplicacionsocial.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Instancia única del DataStore (solo se usa dentro de este archivo)
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "master_martini_prefs")

private val EMAIL_KEY = stringPreferencesKey("user_email")

class UserPreferences(context: Context) {

    private val dataStore = context.dataStore

    /** Email de la sesión guardada, o null si no hay ninguna. */
    val userEmailFlow: Flow<String?> = dataStore.data.map { it[EMAIL_KEY] }

    suspend fun saveUserEmail(email: String) {
        dataStore.edit { it[EMAIL_KEY] = email }
    }

    suspend fun clearSession() {
        dataStore.edit { it.remove(EMAIL_KEY) }
    }
}
