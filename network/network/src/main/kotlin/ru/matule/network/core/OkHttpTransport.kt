package ru.matule.network.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Реализация [HttpClient] на OkHttp.
 *
 * @param client настроенный OkHttpClient; по умолчанию с таймаутами 15 секунд.
 */
class OkHttpTransport(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) : HttpClient {

    override suspend fun execute(request: HttpRequest): HttpResponse = withContext(Dispatchers.IO) {
        val okRequest = Request.Builder()
            .url(request.url)
            .apply { request.headers.forEach { (name, value) -> header(name, value) } }
            .method(request.method.name, request.body?.toRequestBody() ?: emptyBodyFor(request.method))
            .build()
        client.newCall(okRequest).execute().use { response ->
            HttpResponse(response.code, response.body?.string().orEmpty())
        }
    }

    private fun emptyBodyFor(method: HttpMethod): RequestBody? =
        if (method == HttpMethod.POST || method == HttpMethod.PATCH) ByteArray(0).toRequestBody() else null

    private fun HttpBody.toRequestBody(): RequestBody = when (this) {
        is HttpBody.Json -> json.toRequestBody(JSON)
        is HttpBody.Multipart -> MultipartBody.Builder().setType(MultipartBody.FORM).apply {
            parts.forEach { part ->
                when (part) {
                    is MultipartPart.Field -> addFormDataPart(part.name, part.value)
                    is MultipartPart.File -> addFormDataPart(
                        part.name,
                        part.fileName,
                        part.bytes.toRequestBody(part.mimeType.toMediaType()),
                    )
                }
            }
        }.build()
    }

    private companion object {
        val JSON = "application/json; charset=utf-8".toMediaType()
    }
}
