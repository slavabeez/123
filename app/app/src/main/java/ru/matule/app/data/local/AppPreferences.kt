package ru.matule.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "matule")

/**
 * Локальное хранилище приложения на DataStore: сессия, PIN, настройки,
 * последний экран, черновики и кэш. Переживает перезапуск приложения.
 */
class AppPreferences(context: Context) {
    private val store = context.dataStore

    object Keys {
        val token = stringPreferencesKey("token")
        val userId = stringPreferencesKey("user_id")
        val email = stringPreferencesKey("email")
        val pinHash = stringPreferencesKey("pin_hash")
        val notifications = booleanPreferencesKey("notifications")
        val lastRoute = stringPreferencesKey("last_route")
        val profileDraft = stringPreferencesKey("profile_draft")
        val homeCache = stringPreferencesKey("home_cache")
        val lastProjectId = stringPreferencesKey("last_project_id")
        val lastProjectTitle = stringPreferencesKey("last_project_title")
    }

    suspend fun <T> get(key: Preferences.Key<T>): T? = store.data.first()[key]

    fun <T> observe(key: Preferences.Key<T>): Flow<T?> = store.data.map { it[key] }

    suspend fun <T> set(key: Preferences.Key<T>, value: T?) {
        store.edit { prefs -> if (value == null) prefs.remove(key) else prefs[key] = value }
    }

    suspend fun remove(vararg keys: Preferences.Key<*>) {
        store.edit { prefs -> keys.forEach { prefs.remove(it) } }
    }
}
