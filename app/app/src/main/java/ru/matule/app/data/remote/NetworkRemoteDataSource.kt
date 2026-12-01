package ru.matule.app.data.remote

import ru.matule.app.domain.model.CartItem
import ru.matule.app.domain.model.ErrorKind
import ru.matule.app.domain.model.Gender
import ru.matule.app.domain.model.NewProject
import ru.matule.app.domain.model.News
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.model.ProfileDraft
import ru.matule.app.domain.model.Project
import ru.matule.app.domain.model.Session
import ru.matule.app.domain.model.User
import ru.matule.network.api.MatuleApi
import ru.matule.network.core.NetworkError
import ru.matule.network.core.NetworkResult
import ru.matule.network.model.AuthDto
import ru.matule.network.model.CreateProjectRequest
import ru.matule.network.model.ImageUpload
import ru.matule.network.model.NewsDto
import ru.matule.network.model.OrderItemDto
import ru.matule.network.model.ProductDto
import ru.matule.network.model.ProjectDto
import ru.matule.network.model.SignUpRequest
import ru.matule.network.model.UpdateProfileRequest
import ru.matule.network.model.UserDto
import java.time.LocalDate
import java.time.LocalDateTime

/** Реализация [MatuleRemoteDataSource] на библиотеке ru.matule:network. */
class NetworkRemoteDataSource(private val api: MatuleApi) : MatuleRemoteDataSource {

    override suspend fun signIn(email: String, password: String) = api.signIn(email, password).toOutcome { it.toSession() }

    override suspend fun refreshSession() = api.refreshSession().toOutcome { it.toSession() }

    override suspend fun signUp(email: String, password: String) =
        api.signUp(SignUpRequest(email, password, password, "", "", "", "", "")).toOutcome { }

    override suspend fun logout() {
        api.logout()
    }

    override suspend fun getProfile(userId: String) = api.getProfile(userId).toOutcome { it.toDomain() }

    override suspend fun updateProfile(userId: String, draft: ProfileDraft) = api.updateProfile(
        userId,
        UpdateProfileRequest(
            firstname = draft.firstname,
            lastname = draft.lastname,
            patronymic = draft.patronymic,
            birthday = draft.birthday?.toString(),
            gender = draft.gender?.apiValue,
        ),
    ).toOutcome { it.toDomain() }

    override suspend fun getNews() = api.getNews().toOutcome { list -> list.map { it.toDomain() } }

    override suspend fun getCatalog(category: String?) = api.getCatalog(category).toOutcome { list -> list.map { it.toDomain() } }

    override suspend fun search(query: String) = api.search(query).toOutcome { list -> list.map { it.toDomain() } }

    override suspend fun getProduct(id: String) = api.getProduct(id).toOutcome { it.toDomain() }

    override suspend fun getCart(userId: String) = api.getCart(userId).toOutcome { list ->
        list.mapNotNull { item -> item.expand?.product?.let { CartItem(item.id, it.toDomain(), item.count) } }
    }

    override suspend fun addToCart(userId: String, productId: String, count: Int) =
        api.addToCart(userId, productId, count).toOutcome { }

    override suspend fun updateCartItem(itemId: String, count: Int) = api.updateCartItem(itemId, count).toOutcome { }

    override suspend fun removeFromCart(itemId: String) = api.removeFromCart(itemId).toOutcome { }

    override suspend fun createOrder(userId: String, items: List<CartItem>) = api.createOrder(
        userId,
        items.map { OrderItemDto(it.product.id, it.product.title, it.product.price, it.count) },
    ).toOutcome { }

    override suspend fun getProjects(userId: String) = api.getProjects(userId).toOutcome { list -> list.map { it.toDomain() } }

    override suspend fun createProject(userId: String, project: NewProject) = api.createProject(
        userId,
        CreateProjectRequest(
            title = project.title,
            type = project.type,
            dateStart = project.dateStart.toString(),
            dateEnd = project.dateEnd.toString(),
            recipient = project.recipient,
            descriptionSource = project.descriptionSource,
            category = project.category,
            image = project.image?.let { ImageUpload(it.fileName, it.mimeType, it.bytes) },
        ),
    ).toOutcome { it.toDomain() }

    // ---- преобразование DTO -> модели домена ----

    private fun AuthDto.toSession() = Session(record.id, record.email)

    private fun UserDto.toDomain() = User(
        id = id,
        email = email,
        firstname = firstname,
        lastname = lastname,
        patronymic = patronymic,
        birthday = birthday.toLocalDate(),
        gender = Gender.fromApi(gender),
    )

    private fun NewsDto.toDomain() = News(
        id = id,
        title = title,
        price = price,
        imageUrl = image.takeIf { it.isNotBlank() }?.let { api.fileUrl(collectionId, id, it) },
    )

    private fun ProductDto.toDomain() = Product(id, title, description.stripHtml(), price, type, category, approximateCost)

    private fun ProjectDto.toDomain() = Project(
        id = id,
        title = title,
        type = type,
        dateStart = dateStart.toLocalDate(),
        dateEnd = dateEnd.toLocalDate(),
        recipient = recipient,
        descriptionSource = descriptionSource,
        category = category,
        imageUrl = image.takeIf { it.isNotBlank() }?.let { api.fileUrl(collectionId, id, it) },
        created = created.toLocalDateTime(),
    )

    private fun String.toLocalDate(): LocalDate? = runCatching { LocalDate.parse(take(10)) }.getOrNull()

    private fun String.toLocalDateTime(): LocalDateTime? = runCatching { LocalDateTime.parse(take(19).replace(' ', 'T')) }.getOrNull()

    /** Описание в Pocketbase хранится в редакторе (HTML) — показываем как текст. */
    private fun String.stripHtml() = replace(Regex("<br\\s*/?>|</p>"), "\n").replace(Regex("<[^>]+>"), "").trim()

    private inline fun <T, R> NetworkResult<T>.toOutcome(transform: (T) -> R): Outcome<R> = when (this) {
        is NetworkResult.Success -> Outcome.Success(transform(data))
        is NetworkResult.Failure -> error.toOutcome()
    }

    private fun NetworkError.toOutcome(): Outcome.Error = when (this) {
        NetworkError.NoConnection -> Outcome.Error(message, ErrorKind.NoConnection)
        is NetworkError.Unauthorized -> Outcome.Error(
            if (message.contains("authenticate", ignoreCase = true)) "Неверный email или пароль" else "Сессия истекла, войдите снова",
            ErrorKind.Unauthorized,
        )
        is NetworkError.Validation -> Outcome.Error(
            when {
                fields["email"]?.contains("unique", ignoreCase = true) == true -> "Пользователь с таким email уже существует"
                message.contains("authenticate", ignoreCase = true) -> "Неверный email или пароль"
                fields.isNotEmpty() -> fields.entries.joinToString("\n") { "${it.key}: ${it.value}" }
                else -> message
            },
            ErrorKind.Validation,
        )
        else -> Outcome.Error(message)
    }
}
