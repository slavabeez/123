package ru.matule.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Страница списка записей Pocketbase.
 *
 * @property page номер страницы.
 * @property perPage записей на странице.
 * @property totalItems всего записей.
 * @property items записи текущей страницы.
 */
@Serializable
data class PageDto<T>(
    val page: Int = 1,
    val perPage: Int = 0,
    val totalItems: Int = 0,
    val totalPages: Int = 0,
    val items: List<T> = emptyList(),
)

/**
 * Пользователь (коллекция `users`).
 *
 * @property birthday дата рождения в формате Pocketbase `yyyy-MM-dd HH:mm:ss.SSSZ`.
 * @property gender пол: `male` или `female`.
 */
@Serializable
data class UserDto(
    val id: String,
    val email: String = "",
    val firstname: String = "",
    val lastname: String = "",
    val patronymic: String = "",
    val birthday: String = "",
    val gender: String = "",
)

/**
 * Ответ на авторизацию.
 *
 * @property token токен сессии, передаётся в заголовке Authorization.
 * @property record авторизованный пользователь.
 */
@Serializable
data class AuthDto(val token: String, val record: UserDto)

/**
 * Акция или новость (коллекция `news`).
 *
 * @property image имя файла картинки; полный адрес даёт [ru.matule.network.api.MatuleApi.fileUrl].
 */
@Serializable
data class NewsDto(
    val id: String,
    val collectionId: String = "",
    val title: String = "",
    val price: Double = 0.0,
    val image: String = "",
)

/**
 * Товар-описание (коллекция `products`).
 *
 * @property type тип товара, например «Мужская одежда».
 * @property category категория для фильтрации, например «Мужчинам».
 * @property approximateCost примерный расход, например «80-90 г».
 */
@Serializable
data class ProductDto(
    val id: String,
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val type: String = "",
    val category: String = "",
    @SerialName("approximate_cost") val approximateCost: String = "",
)

/** Связанные записи, раскрытые параметром `expand`. */
@Serializable
data class CartExpandDto(val product: ProductDto? = null)

/**
 * Позиция корзины (коллекция `cart`).
 *
 * @property product идентификатор товара.
 * @property count количество.
 * @property expand раскрытый товар (если запрошен).
 */
@Serializable
data class CartItemDto(
    val id: String,
    val user: String = "",
    val product: String = "",
    val count: Int = 1,
    val expand: CartExpandDto? = null,
)

/**
 * Позиция заказа (хранится в JSON-поле `items` заказа).
 */
@Serializable
data class OrderItemDto(
    @SerialName("product_id") val productId: String,
    val title: String,
    val price: Double,
    val count: Int,
)

/** Заказ (коллекция `orders`). */
@Serializable
data class OrderDto(
    val id: String,
    val user: String = "",
    val items: List<OrderItemDto> = emptyList(),
    val total: Double = 0.0,
    val created: String = "",
)

/**
 * Проект (коллекция `projects`).
 *
 * @property dateStart дата начала (формат Pocketbase).
 * @property recipient «Кому» предназначен проект.
 * @property descriptionSource ссылка-источник описания.
 * @property image имя файла обложки.
 */
@Serializable
data class ProjectDto(
    val id: String,
    val collectionId: String = "",
    val user: String = "",
    val title: String = "",
    val type: String = "",
    @SerialName("date_start") val dateStart: String = "",
    @SerialName("date_end") val dateEnd: String = "",
    val recipient: String = "",
    @SerialName("description_source") val descriptionSource: String = "",
    val category: String = "",
    val image: String = "",
    val created: String = "",
)

/** Тело ошибки Pocketbase. */
@Serializable
internal data class ErrorDto(
    val code: Int = 0,
    val message: String = "",
    val data: Map<String, FieldErrorDto> = emptyMap(),
)

/** Ошибка конкретного поля в ответе Pocketbase. */
@Serializable
internal data class FieldErrorDto(val code: String = "", val message: String = "")
