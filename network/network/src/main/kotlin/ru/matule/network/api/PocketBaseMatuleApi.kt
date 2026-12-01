package ru.matule.network.api

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import ru.matule.network.core.HttpBody
import ru.matule.network.core.HttpClient
import ru.matule.network.core.HttpMethod
import ru.matule.network.core.HttpRequest
import ru.matule.network.core.InMemoryTokenStorage
import ru.matule.network.core.MultipartPart
import ru.matule.network.core.NetworkError
import ru.matule.network.core.NetworkResult
import ru.matule.network.core.OkHttpTransport
import ru.matule.network.core.TokenStorage
import ru.matule.network.core.map
import ru.matule.network.model.AuthDto
import ru.matule.network.model.CartCreateBody
import ru.matule.network.model.CartItemDto
import ru.matule.network.model.CartUpdateBody
import ru.matule.network.model.CreateProjectRequest
import ru.matule.network.model.ErrorDto
import ru.matule.network.model.NewsDto
import ru.matule.network.model.OrderCreateBody
import ru.matule.network.model.OrderDto
import ru.matule.network.model.OrderItemDto
import ru.matule.network.model.PageDto
import ru.matule.network.model.ProductDto
import ru.matule.network.model.ProjectDto
import ru.matule.network.model.SignInBody
import ru.matule.network.model.SignUpRequest
import ru.matule.network.model.UpdateProfileRequest
import ru.matule.network.model.UserDto
import java.io.IOException
import java.net.URLEncoder

/**
 * Реализация [MatuleApi] поверх REST API Pocketbase.
 *
 * @param baseUrl адрес сервера, например `http://10.0.2.2:8090`.
 * @param http HTTP-транспорт; по умолчанию [OkHttpTransport].
 * @param tokens хранилище токена; по умолчанию в памяти.
 */
class PocketBaseMatuleApi(
    baseUrl: String,
    private val http: HttpClient = OkHttpTransport(),
    private val tokens: TokenStorage = InMemoryTokenStorage(),
) : MatuleApi {

    private val base = baseUrl.trimEnd('/')
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; encodeDefaults = true }

    override suspend fun signIn(email: String, password: String) =
        send(HttpMethod.POST, "/api/collections/users/auth-with-password", AuthDto.serializer(), jsonBody(SignInBody(email, password), SignInBody.serializer()))
            .also { if (it is NetworkResult.Success) tokens.token = it.data.token }

    override suspend fun refreshSession() =
        send(HttpMethod.POST, "/api/collections/users/auth-refresh", AuthDto.serializer())
            .also {
                when (it) {
                    is NetworkResult.Success -> tokens.token = it.data.token
                    is NetworkResult.Failure -> if (it.error is NetworkError.Unauthorized) tokens.token = null
                }
            }

    override suspend fun signUp(request: SignUpRequest) =
        send(HttpMethod.POST, "/api/collections/users/records", UserDto.serializer(), jsonBody(request, SignUpRequest.serializer()))

    override suspend fun getProfile(userId: String) =
        send(HttpMethod.GET, "/api/collections/users/records/$userId", UserDto.serializer())

    override suspend fun updateProfile(userId: String, request: UpdateProfileRequest) =
        send(HttpMethod.PATCH, "/api/collections/users/records/$userId", UserDto.serializer(), jsonBody(request, UpdateProfileRequest.serializer()))

    override suspend fun getNews() = list("news", NewsDto.serializer(), sort = "-created")

    override suspend fun getCatalog(category: String?) =
        list("products", ProductDto.serializer(), filter = category?.let { "category = ${quote(it)}" }, sort = "title")

    override suspend fun search(query: String) =
        list("products", ProductDto.serializer(), filter = "title ~ ${quote(query.trim())}", sort = "title")

    override suspend fun getProduct(productId: String) =
        send(HttpMethod.GET, "/api/collections/products/records/$productId", ProductDto.serializer())

    override suspend fun getCart(userId: String) =
        list("cart", CartItemDto.serializer(), filter = "user = ${quote(userId)}", sort = "created", expand = "product")

    override suspend fun addToCart(userId: String, productId: String, count: Int) =
        send(HttpMethod.POST, "/api/collections/cart/records?expand=product", CartItemDto.serializer(), jsonBody(CartCreateBody(userId, productId, count), CartCreateBody.serializer()))

    override suspend fun updateCartItem(cartItemId: String, count: Int) =
        send(HttpMethod.PATCH, "/api/collections/cart/records/$cartItemId?expand=product", CartItemDto.serializer(), jsonBody(CartUpdateBody(count), CartUpdateBody.serializer()))

    override suspend fun removeFromCart(cartItemId: String) =
        sendRaw(HttpMethod.DELETE, "/api/collections/cart/records/$cartItemId").map { }

    override suspend fun createOrder(userId: String, items: List<OrderItemDto>) =
        send(
            HttpMethod.POST,
            "/api/collections/orders/records",
            OrderDto.serializer(),
            jsonBody(OrderCreateBody(userId, items, items.sumOf { it.price * it.count }), OrderCreateBody.serializer()),
        )

    override suspend fun getProjects(userId: String) =
        list("projects", ProjectDto.serializer(), filter = "user = ${quote(userId)}", sort = "-created")

    override suspend fun createProject(userId: String, request: CreateProjectRequest): NetworkResult<ProjectDto> {
        val parts = buildList {
            add(MultipartPart.Field("user", userId))
            add(MultipartPart.Field("title", request.title))
            add(MultipartPart.Field("type", request.type))
            add(MultipartPart.Field("date_start", request.dateStart))
            add(MultipartPart.Field("date_end", request.dateEnd))
            add(MultipartPart.Field("recipient", request.recipient))
            add(MultipartPart.Field("description_source", request.descriptionSource))
            add(MultipartPart.Field("category", request.category))
            request.image?.let { add(MultipartPart.File("image", it.fileName, it.mimeType, it.bytes)) }
        }
        return send(HttpMethod.POST, "/api/collections/projects/records", ProjectDto.serializer(), HttpBody.Multipart(parts))
    }

    override suspend fun logout(): NetworkResult<Unit> {
        tokens.token = null
        return NetworkResult.Success(Unit)
    }

    override fun fileUrl(collectionId: String, recordId: String, fileName: String) =
        "$base/api/files/$collectionId/$recordId/$fileName"

    // ---- внутренние помощники (DRY: все запросы идут через send/sendRaw) ----

    private suspend fun <T> list(
        collection: String,
        serializer: KSerializer<T>,
        filter: String? = null,
        sort: String? = null,
        expand: String? = null,
    ): NetworkResult<List<T>> {
        val query = listOfNotNull(
            "perPage=200",
            filter?.let { "filter=${encode(it)}" },
            sort?.let { "sort=${encode(it)}" },
            expand?.let { "expand=${encode(it)}" },
        ).joinToString("&")
        return send(HttpMethod.GET, "/api/collections/$collection/records?$query", PageDto.serializer(serializer)).map { it.items }
    }

    private fun <B> jsonBody(body: B, serializer: KSerializer<B>) = HttpBody.Json(json.encodeToString(serializer, body))

    private suspend fun <T> send(method: HttpMethod, path: String, serializer: KSerializer<T>, body: HttpBody? = null): NetworkResult<T> =
        when (val raw = sendRaw(method, path, body)) {
            is NetworkResult.Failure -> raw
            is NetworkResult.Success -> try {
                NetworkResult.Success(json.decodeFromString(serializer, raw.data))
            } catch (e: IllegalArgumentException) {
                NetworkResult.Failure(NetworkError.Unknown("Не удалось разобрать ответ сервера"))
            }
        }

    private suspend fun sendRaw(method: HttpMethod, path: String, body: HttpBody? = null): NetworkResult<String> {
        val headers = buildMap { tokens.token?.let { put("Authorization", it) } }
        val response = try {
            http.execute(HttpRequest(method, base + path, headers, body))
        } catch (e: IOException) {
            return NetworkResult.Failure(NetworkError.NoConnection)
        }
        return if (response.isSuccessful) NetworkResult.Success(response.body) else NetworkResult.Failure(parseError(response.code, response.body))
    }

    private fun parseError(code: Int, body: String): NetworkError {
        val error = runCatching { json.decodeFromString(ErrorDto.serializer(), body) }.getOrNull()
        val message = error?.message?.takeIf { it.isNotBlank() } ?: "Ошибка сервера ($code)"
        return when (code) {
            400 -> NetworkError.Validation(message, error?.data.orEmpty().mapValues { it.value.message })
            401, 403 -> NetworkError.Unauthorized(message)
            404 -> NetworkError.NotFound(message)
            else -> NetworkError.Server(code, message)
        }
    }

    /** Строка в кавычках для фильтра Pocketbase с экранированием кавычек. */
    private fun quote(value: String) = "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'"

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

}
