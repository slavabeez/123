package ru.matule.network.core

/** HTTP-метод запроса. */
enum class HttpMethod { GET, POST, PATCH, DELETE }

/**
 * Часть multipart-запроса.
 */
sealed interface MultipartPart {
    /** Имя поля формы. */
    val name: String

    /** Текстовое поле [name] со значением [value]. */
    data class Field(override val name: String, val value: String) : MultipartPart

    /** Файл [fileName] типа [mimeType] с содержимым [bytes] в поле [name]. */
    class File(override val name: String, val fileName: String, val mimeType: String, val bytes: ByteArray) : MultipartPart
}

/** Тело запроса. */
sealed interface HttpBody {
    /** JSON-строка. */
    data class Json(val json: String) : HttpBody

    /** Multipart-форма из частей [parts] (нужна для загрузки файлов). */
    data class Multipart(val parts: List<MultipartPart>) : HttpBody
}

/**
 * Описание HTTP-запроса, не зависящее от конкретной HTTP-библиотеки.
 *
 * @property method HTTP-метод.
 * @property url полный адрес запроса.
 * @property headers заголовки.
 * @property body тело запроса; `null` — без тела.
 */
data class HttpRequest(
    val method: HttpMethod,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: HttpBody? = null,
)

/**
 * Ответ сервера.
 *
 * @property code HTTP-код ответа.
 * @property body тело ответа в виде строки (может быть пустым).
 */
data class HttpResponse(val code: Int, val body: String) {
    /** Успешен ли ответ (коды 2xx). */
    val isSuccessful: Boolean get() = code in 200..299
}

/**
 * Абстракция HTTP-транспорта. Позволяет заменить OkHttp на другую библиотеку,
 * не меняя остальной код (см. [OkHttpTransport]).
 */
interface HttpClient {
    /**
     * Выполняет запрос.
     *
     * @param request что отправить.
     * @return ответ сервера.
     * @throws java.io.IOException если сервер недоступен или нет соединения.
     */
    suspend fun execute(request: HttpRequest): HttpResponse
}
