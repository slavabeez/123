package ru.matule.network.api

import ru.matule.network.core.NetworkResult
import ru.matule.network.model.AuthDto
import ru.matule.network.model.CartItemDto
import ru.matule.network.model.CreateProjectRequest
import ru.matule.network.model.NewsDto
import ru.matule.network.model.OrderDto
import ru.matule.network.model.OrderItemDto
import ru.matule.network.model.ProductDto
import ru.matule.network.model.ProjectDto
import ru.matule.network.model.SignUpRequest
import ru.matule.network.model.UpdateProfileRequest
import ru.matule.network.model.UserDto

/**
 * Запросы к серверу Matule. Все методы возвращают [NetworkResult] и не бросают исключений.
 * Реализация по умолчанию — [PocketBaseMatuleApi].
 */
interface MatuleApi {

    /**
     * Авторизация по email и паролю. При успехе токен сохраняется в TokenStorage.
     *
     * @param email почта пользователя.
     * @param password пароль.
     */
    suspend fun signIn(email: String, password: String): NetworkResult<AuthDto>

    /**
     * Продление сохранённой сессии. Используется при запуске приложения,
     * чтобы проверить, что сохранённый токен ещё действителен.
     */
    suspend fun refreshSession(): NetworkResult<AuthDto>

    /**
     * Создание пользователя.
     *
     * @param request данные профиля и пароль.
     */
    suspend fun signUp(request: SignUpRequest): NetworkResult<UserDto>

    /**
     * Получение информации о профиле.
     *
     * @param userId идентификатор пользователя.
     */
    suspend fun getProfile(userId: String): NetworkResult<UserDto>

    /**
     * Изменение профиля.
     *
     * @param userId идентификатор пользователя.
     * @param request изменяемые поля.
     */
    suspend fun updateProfile(userId: String, request: UpdateProfileRequest): NetworkResult<UserDto>

    /** Получение акций и новостей. */
    suspend fun getNews(): NetworkResult<List<NewsDto>>

    /**
     * Получение каталога.
     *
     * @param category категория для фильтра; `null` — все товары.
     */
    suspend fun getCatalog(category: String? = null): NetworkResult<List<ProductDto>>

    /**
     * Поиск по названию товара (без учёта регистра).
     *
     * @param query строка поиска.
     */
    suspend fun search(query: String): NetworkResult<List<ProductDto>>

    /**
     * Получение описания товара.
     *
     * @param productId идентификатор товара.
     */
    suspend fun getProduct(productId: String): NetworkResult<ProductDto>

    /**
     * Получение корзины пользователя с раскрытыми товарами.
     *
     * @param userId идентификатор пользователя.
     */
    suspend fun getCart(userId: String): NetworkResult<List<CartItemDto>>

    /**
     * Добавление товара в корзину.
     *
     * @param userId владелец корзины.
     * @param productId товар.
     * @param count количество.
     */
    suspend fun addToCart(userId: String, productId: String, count: Int = 1): NetworkResult<CartItemDto>

    /**
     * Изменение количества товара в корзине.
     *
     * @param cartItemId позиция корзины.
     * @param count новое количество.
     */
    suspend fun updateCartItem(cartItemId: String, count: Int): NetworkResult<CartItemDto>

    /**
     * Удаление позиции из корзины.
     *
     * @param cartItemId позиция корзины.
     */
    suspend fun removeFromCart(cartItemId: String): NetworkResult<Unit>

    /**
     * Оформление заказа.
     *
     * @param userId покупатель.
     * @param items позиции заказа.
     */
    suspend fun createOrder(userId: String, items: List<OrderItemDto>): NetworkResult<OrderDto>

    /**
     * Список проектов пользователя (новые сверху).
     *
     * @param userId владелец проектов.
     */
    suspend fun getProjects(userId: String): NetworkResult<List<ProjectDto>>

    /**
     * Создание проекта (multipart, с необязательной картинкой).
     *
     * @param userId владелец проекта.
     * @param request данные проекта.
     */
    suspend fun createProject(userId: String, request: CreateProjectRequest): NetworkResult<ProjectDto>

    /** Выход: токен удаляется из TokenStorage. */
    suspend fun logout(): NetworkResult<Unit>

    /**
     * Полный адрес файла записи.
     *
     * @param collectionId идентификатор коллекции.
     * @param recordId идентификатор записи.
     * @param fileName имя файла.
     */
    fun fileUrl(collectionId: String, recordId: String, fileName: String): String
}
