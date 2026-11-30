package ru.matule.app.domain.model

/** Результат операции домена: данные или ошибка с текстом для пользователя. */
sealed interface Outcome<out T> {
    data class Success<T>(val data: T) : Outcome<T>
    data class Error(val message: String, val kind: ErrorKind = ErrorKind.Other) : Outcome<Nothing>
}

/** Вид ошибки: от него зависит реакция экрана (например, выход при истёкшей сессии). */
enum class ErrorKind { NoConnection, Unauthorized, Validation, Other }

inline fun <T, R> Outcome<T>.map(transform: (T) -> R): Outcome<R> = when (this) {
    is Outcome.Success -> Outcome.Success(transform(data))
    is Outcome.Error -> this
}

inline fun <T> Outcome<T>.onSuccess(block: (T) -> Unit): Outcome<T> = also { if (it is Outcome.Success) block(it.data) }

inline fun <T> Outcome<T>.onError(block: (Outcome.Error) -> Unit): Outcome<T> = also { if (it is Outcome.Error) block(it) }
