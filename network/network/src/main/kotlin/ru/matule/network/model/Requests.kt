package ru.matule.network.model

import kotlinx.serialization.Serializable

/**
 * Данные для создания пользователя.
 *
 * @property passwordConfirm повтор пароля (Pocketbase проверяет совпадение).
 * @property birthday дата рождения в формате `yyyy-MM-dd`.
 * @property gender `male` или `female`.
 */
@Serializable
data class SignUpRequest(
    val email: String,
    val password: String,
    val passwordConfirm: String,
    val firstname: String,
    val lastname: String,
    val patronymic: String,
    val birthday: String,
    val gender: String,
)

/** Изменяемые поля профиля; `null` — поле не меняется. */
@Serializable
data class UpdateProfileRequest(
    val firstname: String? = null,
    val lastname: String? = null,
    val patronymic: String? = null,
    val birthday: String? = null,
    val gender: String? = null,
)

/**
 * Картинка для загрузки на сервер.
 *
 * @property fileName имя файла.
 * @property mimeType MIME-тип, например `image/jpeg`.
 * @property bytes содержимое файла.
 */
class ImageUpload(val fileName: String, val mimeType: String, val bytes: ByteArray)

/**
 * Данные нового проекта.
 *
 * @property dateStart дата начала `yyyy-MM-dd`.
 * @property dateEnd дата окончания `yyyy-MM-dd`.
 * @property image обложка проекта; `null` — без картинки.
 */
data class CreateProjectRequest(
    val title: String,
    val type: String,
    val dateStart: String,
    val dateEnd: String,
    val recipient: String,
    val descriptionSource: String,
    val category: String,
    val image: ImageUpload?,
)

@Serializable
internal data class SignInBody(val identity: String, val password: String)

@Serializable
internal data class CartCreateBody(val user: String, val product: String, val count: Int)

@Serializable
internal data class CartUpdateBody(val count: Int)

@Serializable
internal data class OrderCreateBody(val user: String, val items: List<OrderItemDto>, val total: Double)
