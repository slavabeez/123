package ru.matule.network.core

/**
 * Хранилище токена авторизации. Приложение может передать собственную
 * реализацию (например, на DataStore), чтобы сессия переживала перезапуск.
 */
interface TokenStorage {
    /** Текущий токен или `null`, если пользователь не авторизован. */
    var token: String?
}

/** Хранилище токена в памяти; используется по умолчанию. */
class InMemoryTokenStorage(override var token: String? = null) : TokenStorage
