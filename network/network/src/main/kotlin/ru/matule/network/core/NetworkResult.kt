package ru.matule.network.core

/**
 * Результат сетевого запроса: либо данные, либо ошибка.
 * Исключения наружу библиотеки не пробрасываются.
 *
 * @param T тип данных успешного ответа.
 */
sealed interface NetworkResult<out T> {
    /** Успешный ответ с данными [data]. */
    data class Success<T>(val data: T) : NetworkResult<T>

    /** Ошибка [error]: сервер вернул код ошибки или запрос не дошёл до сервера. */
    data class Failure(val error: NetworkError) : NetworkResult<Nothing>
}

/** Преобразует данные успешного результата, ошибку пропускает без изменений. */
inline fun <T, R> NetworkResult<T>.map(transform: (T) -> R): NetworkResult<R> = when (this) {
    is NetworkResult.Success -> NetworkResult.Success(transform(data))
    is NetworkResult.Failure -> this
}

/** Данные успешного результата или `null`. */
fun <T> NetworkResult<T>.getOrNull(): T? = (this as? NetworkResult.Success)?.data
