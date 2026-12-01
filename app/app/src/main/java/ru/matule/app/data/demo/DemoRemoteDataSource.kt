package ru.matule.app.data.demo

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.matule.app.data.remote.MatuleRemoteDataSource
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
import ru.matule.network.core.TokenStorage
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * Демо-реализация [MatuleRemoteDataSource] без сервера: данные хранятся в JSON-файле
 * на устройстве, ответы приходят с небольшой задержкой, как от настоящего сервера.
 *
 * Подключается в AppContainer при сборке с `-Pmatule.demo=true`. Экраны и репозитории
 * не меняются — это и есть смысл абстракции над сетевым слоем.
 *
 * Готовый аккаунт: [DEMO_EMAIL] / [DEMO_PASSWORD].
 */
class DemoRemoteDataSource(context: Context, private val tokens: TokenStorage) : MatuleRemoteDataSource {

    @Serializable
    private data class DemoUser(
        val id: String, val email: String, val password: String,
        val firstname: String = "", val lastname: String = "", val patronymic: String = "",
        val birthday: String? = null, val gender: String? = null,
    )

    @Serializable
    private data class DemoCartItem(val id: String, val userId: String, val productId: String, val count: Int)

    @Serializable
    private data class DemoProject(
        val id: String, val userId: String, val title: String, val type: String,
        val dateStart: String, val dateEnd: String, val recipient: String, val source: String,
        val category: String, val imagePath: String?, val created: String,
    )

    @Serializable
    private data class State(
        val users: List<DemoUser> = emptyList(),
        val cart: List<DemoCartItem> = emptyList(),
        val projects: List<DemoProject> = emptyList(),
        val orders: Int = 0,
    )

    private val json = Json { ignoreUnknownKeys = true }
    private val file = File(context.filesDir, "demo_state.json")
    private val imagesDir = File(context.filesDir, "demo_images")
    private val mutex = Mutex()
    private var cached: State? = null

    // ---- авторизация и профиль ----

    override suspend fun signIn(email: String, password: String): Outcome<Session> = respond {
        val user = state().users.firstOrNull { it.email == email && it.password == password }
            ?: return@respond Outcome.Error("Неверный email или пароль", ErrorKind.Validation)
        tokens.token = TOKEN_PREFIX + user.id
        Outcome.Success(Session(user.id, user.email))
    }

    override suspend fun refreshSession(): Outcome<Session> = respond {
        val id = tokens.token?.removePrefix(TOKEN_PREFIX)
        val user = state().users.firstOrNull { it.id == id }
            ?: return@respond Outcome.Error("Сессия истекла, войдите снова", ErrorKind.Unauthorized)
        Outcome.Success(Session(user.id, user.email))
    }

    override suspend fun signUp(email: String, password: String): Outcome<Unit> = respond {
        if (state().users.any { it.email == email }) {
            return@respond Outcome.Error("Пользователь с таким email уже существует", ErrorKind.Validation)
        }
        update { it.copy(users = it.users + DemoUser(newId(), email, password)) }
        Outcome.Success(Unit)
    }

    override suspend fun logout() {
        tokens.token = null
    }

    override suspend fun getProfile(userId: String): Outcome<User> = respond {
        state().users.firstOrNull { it.id == userId }?.let { Outcome.Success(it.toDomain()) } ?: notFound("Пользователь")
    }

    override suspend fun updateProfile(userId: String, draft: ProfileDraft): Outcome<User> = respond {
        var updated: DemoUser? = null
        update { s ->
            s.copy(users = s.users.map { u ->
                if (u.id != userId) u else u.copy(
                    firstname = draft.firstname, lastname = draft.lastname, patronymic = draft.patronymic,
                    birthday = draft.birthday?.toString(), gender = draft.gender?.apiValue,
                ).also { updated = it }
            })
        }
        updated?.let { Outcome.Success(it.toDomain()) } ?: notFound("Пользователь")
    }

    // ---- каталог ----

    override suspend fun getNews(): Outcome<List<News>> = respond { Outcome.Success(NEWS) }

    override suspend fun getCatalog(category: String?): Outcome<List<Product>> = respond {
        Outcome.Success(PRODUCTS.filter { category == null || it.category == category })
    }

    override suspend fun search(query: String): Outcome<List<Product>> = respond {
        Outcome.Success(PRODUCTS.filter { it.title.contains(query.trim(), ignoreCase = true) })
    }

    override suspend fun getProduct(id: String): Outcome<Product> = respond {
        PRODUCTS.firstOrNull { it.id == id }?.let { Outcome.Success(it) } ?: notFound("Товар")
    }

    // ---- корзина и заказы ----

    override suspend fun getCart(userId: String): Outcome<List<CartItem>> = respond {
        Outcome.Success(state().cart.filter { it.userId == userId }.mapNotNull { item ->
            PRODUCTS.firstOrNull { it.id == item.productId }?.let { CartItem(item.id, it, item.count) }
        })
    }

    override suspend fun addToCart(userId: String, productId: String, count: Int): Outcome<Unit> = respond {
        update { it.copy(cart = it.cart + DemoCartItem(newId(), userId, productId, count)) }
        Outcome.Success(Unit)
    }

    override suspend fun updateCartItem(itemId: String, count: Int): Outcome<Unit> = respond {
        update { s -> s.copy(cart = s.cart.map { if (it.id == itemId) it.copy(count = count) else it }) }
        Outcome.Success(Unit)
    }

    override suspend fun removeFromCart(itemId: String): Outcome<Unit> = respond {
        update { s -> s.copy(cart = s.cart.filterNot { it.id == itemId }) }
        Outcome.Success(Unit)
    }

    override suspend fun createOrder(userId: String, items: List<CartItem>): Outcome<Unit> = respond {
        update { it.copy(orders = it.orders + 1) }
        Outcome.Success(Unit)
    }

    // ---- проекты ----

    override suspend fun getProjects(userId: String): Outcome<List<Project>> = respond {
        Outcome.Success(state().projects.filter { it.userId == userId }.sortedByDescending { it.created }.map { it.toDomain() })
    }

    override suspend fun createProject(userId: String, project: NewProject): Outcome<Project> = respond {
        val id = newId()
        val imagePath = project.image?.let { image ->
            withContext(Dispatchers.IO) {
                imagesDir.mkdirs()
                File(imagesDir, "$id-${image.fileName}").apply { writeBytes(image.bytes) }.absolutePath
            }
        }
        val demo = DemoProject(
            id, userId, project.title, project.type, project.dateStart.toString(), project.dateEnd.toString(),
            project.recipient, project.descriptionSource, project.category, imagePath, LocalDateTime.now().toString(),
        )
        update { it.copy(projects = it.projects + demo) }
        Outcome.Success(demo.toDomain())
    }

    // ---- хранение ----

    /** Имитация сетевого запроса: задержка и последовательное выполнение. */
    private suspend fun <T> respond(block: suspend () -> Outcome<T>): Outcome<T> {
        delay(NETWORK_DELAY_MS)
        return mutex.withLock { block() }
    }

    private suspend fun state(): State = cached ?: withContext(Dispatchers.IO) {
        (if (file.exists()) runCatching { json.decodeFromString(State.serializer(), file.readText()) }.getOrNull() else null)
            ?: seed()
    }.also { cached = it }

    private suspend fun update(transform: (State) -> State) {
        val next = transform(state())
        cached = next
        withContext(Dispatchers.IO) { file.writeText(json.encodeToString(State.serializer(), next)) }
    }

    /** Начальные данные: демо-пользователь с одним проектом. */
    private fun seed(): State {
        val user = DemoUser(
            id = "demo-user", email = DEMO_EMAIL, password = DEMO_PASSWORD,
            firstname = "Эдуард", lastname = "Тищенко", patronymic = "Олегович",
            birthday = "1991-02-26", gender = Gender.Male.apiValue,
        )
        val project = DemoProject(
            "demo-project", user.id, "Мой первый проект", "Вязание спицами",
            LocalDate.now().minusDays(2).toString(), LocalDate.now().plusDays(12).toString(),
            "Себе", "example.com", "Мужчинам", null, LocalDateTime.now().minusDays(2).toString(),
        )
        return State(users = listOf(user), projects = listOf(project))
    }

    private fun DemoUser.toDomain() = User(
        id, email, firstname, lastname, patronymic,
        birthday?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        gender?.let(Gender::fromApi),
    )

    private fun DemoProject.toDomain() = Project(
        id, title, type,
        runCatching { LocalDate.parse(dateStart) }.getOrNull(),
        runCatching { LocalDate.parse(dateEnd) }.getOrNull(),
        recipient, source, category,
        imagePath?.let { File(it).toURI().toString() },
        runCatching { LocalDateTime.parse(created) }.getOrNull(),
    )

    private fun notFound(what: String) = Outcome.Error("$what не найден")

    private fun newId() = UUID.randomUUID().toString()

    companion object {
        const val DEMO_EMAIL = "demo@matule.ru"
        const val DEMO_PASSWORD = "Demo123!"
        private const val TOKEN_PREFIX = "demo-token-"
        private const val NETWORK_DELAY_MS = 300L

        private const val DESCRIPTION = "Мой выбор для этих шапок – кардные составы, которые раскрываются деликатным пушком. " +
            "Кашемиры, мериносы, смесовки с ними отлично подойдут на шапку.\n" +
            "Кардные составы берите в большое количество сложений, вязать будем резинку 1х1, плотненько.\n" +
            "Пряжу 1400-1500м в 100г в 4 сложения, пряжу 700м в 2 сложения. " +
            "Ориентир для конечной толщины – 300-350м в 100г.\n" +
            "Артикулы, из которых мы вязали эту модель: Zermatt Zegna Baruffa, Cashfive, Baby Cashmere Loro Piana, " +
            "Soft Donegal и другие."

        private val NEWS = listOf(
            News("n1", "Шорты\nВторник", 4000.0, null),
            News("n2", "Рубашка\nВоскресенье", 8000.0, null),
            News("n3", "Свитер\nПятница", 5600.0, null),
        )

        private val PRODUCTS = listOf(
            Product("p1", "Рубашка Воскресенье для машинного вязания", DESCRIPTION, 300.0, "Мужская одежда", "Мужчинам", "80-90 г"),
            Product("p2", "Шорты Вторник для машинного вязания", DESCRIPTION, 300.0, "Мужская одежда", "Мужчинам", "70-80 г"),
            Product("p3", "Свитер Пятница", DESCRIPTION, 690.0, "Мужская одежда", "Мужчинам", "300-350 г"),
            Product("p4", "Платье Суббота", DESCRIPTION, 750.0, "Женская одежда", "Женщинам", "250-300 г"),
            Product("p5", "Кардиган Среда", DESCRIPTION, 590.0, "Женская одежда", "Женщинам", "350-400 г"),
            Product("p6", "Топ Понедельник", DESCRIPTION, 350.0, "Женская одежда", "Женщинам", "120-150 г"),
            Product("p7", "Комбинезон Четверг", DESCRIPTION, 450.0, "Детская одежда", "Детям", "150-180 г"),
            Product("p8", "Шапка Воскресенье", DESCRIPTION, 250.0, "Аксессуары", "Аксессуары", "70-90 г"),
            Product("p9", "Шарф Выходной", DESCRIPTION, 280.0, "Аксессуары", "Аксессуары", "120-140 г"),
        )
    }
}
