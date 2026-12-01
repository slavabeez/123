package ru.matule.app.data.local

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.matule.network.core.TokenStorage

/**
 * Хранилище токена для сетевой библиотеки: держит токен в памяти
 * и сохраняет его в [AppPreferences], чтобы сессия пережила перезапуск.
 * Начальное значение загружается через [restore] при старте приложения.
 */
class PersistentTokenStorage(
    private val prefs: AppPreferences,
    private val scope: CoroutineScope,
) : TokenStorage {
    @Volatile private var cached: String? = null

    override var token: String?
        get() = cached
        set(value) {
            cached = value
            scope.launch { prefs.set(AppPreferences.Keys.token, value) }
        }

    /** Загружает сохранённый токен в память. */
    suspend fun restore() {
        cached = prefs.get(AppPreferences.Keys.token)
    }
}
