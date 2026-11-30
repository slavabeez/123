package ru.matule.network.core

/** Ошибка сетевого запроса. [message] — текст для показа пользователю. */
sealed class NetworkError(open val message: String) {
    /** Нет соединения с интернетом или сервер недоступен. */
    data object NoConnection : NetworkError("Нет соединения с интернетом")

    /** Сессия недействительна или неверные данные входа (HTTP 401/403). */
    data class Unauthorized(override val message: String) : NetworkError(message)

    /** Запрос отклонён из-за неверных данных (HTTP 400); [fields] — ошибки по полям. */
    data class Validation(override val message: String, val fields: Map<String, String>) : NetworkError(message)

    /** Запрашиваемая запись не найдена (HTTP 404). */
    data class NotFound(override val message: String) : NetworkError(message)

    /** Прочие ошибки сервера с HTTP-кодом [code]. */
    data class Server(val code: Int, override val message: String) : NetworkError(message)

    /** Неожиданная ошибка: например, ответ сервера не удалось разобрать. */
    data class Unknown(override val message: String) : NetworkError(message)
}
