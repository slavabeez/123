package ru.matule.app.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import ru.matule.app.data.local.AppPreferences
import ru.matule.app.data.local.AppPreferences.Keys
import ru.matule.app.data.local.LocalCodec
import ru.matule.app.data.local.PersistentTokenStorage
import ru.matule.app.data.remote.MatuleRemoteDataSource
import ru.matule.app.domain.model.CartItem
import ru.matule.app.domain.model.ErrorKind
import ru.matule.app.domain.model.HomeData
import ru.matule.app.domain.model.NewProject
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.model.ProfileDraft
import ru.matule.app.domain.model.Project
import ru.matule.app.domain.model.Session
import ru.matule.app.domain.model.User
import ru.matule.app.domain.model.map
import ru.matule.app.domain.model.onSuccess
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.CartRepository
import ru.matule.app.domain.repository.CatalogRepository
import ru.matule.app.domain.repository.PinRepository
import ru.matule.app.domain.repository.ProfileRepository
import ru.matule.app.domain.repository.ProjectRepository
import ru.matule.app.domain.repository.SettingsRepository
import java.security.MessageDigest

/** Ошибка «нет сессии» для операций, требующих входа. */
private val notAuthorized = Outcome.Error("Сессия истекла, войдите снова", ErrorKind.Unauthorized)

/** Выполняет [block] от имени текущего пользователя или возвращает ошибку авторизации. */
private suspend fun <T> AppPreferences.withUser(block: suspend (String) -> Outcome<T>): Outcome<T> =
    get(Keys.userId)?.let { block(it) } ?: notAuthorized

class AuthRepositoryImpl(
    private val remote: MatuleRemoteDataSource,
    private val prefs: AppPreferences,
    private val tokens: PersistentTokenStorage,
) : AuthRepository {

    override suspend fun currentSession(): Session? {
        tokens.restore()
        val id = prefs.get(Keys.userId) ?: return null
        if (tokens.token == null) return null
        return Session(id, prefs.get(Keys.email).orEmpty())
    }

    override suspend fun refreshSession() = remote.refreshSession().onSuccess { save(it) }

    override suspend fun signIn(email: String, password: String) = remote.signIn(email, password).onSuccess { save(it) }

    override suspend fun signUp(email: String, password: String) = remote.signUp(email, password)

    override suspend fun logout() {
        remote.logout()
        prefs.remove(Keys.token, Keys.userId, Keys.email, Keys.pinHash, Keys.homeCache, Keys.lastRoute, Keys.lastProjectId, Keys.lastProjectTitle)
    }

    private suspend fun save(session: Session) {
        prefs.set(Keys.userId, session.userId)
        prefs.set(Keys.email, session.email)
    }
}

class PinRepositoryImpl(private val prefs: AppPreferences) : PinRepository {
    override suspend fun hasPin() = prefs.get(Keys.pinHash) != null
    override suspend fun savePin(pin: String) = prefs.set(Keys.pinHash, hash(pin))
    override suspend fun checkPin(pin: String) = prefs.get(Keys.pinHash) == hash(pin)

    /** PIN хранится только в виде хэша SHA-256 с привязкой к пользователю. */
    private suspend fun hash(pin: String): String {
        val salt = prefs.get(Keys.userId).orEmpty()
        return MessageDigest.getInstance("SHA-256").digest("$salt:$pin".toByteArray()).joinToString("") { "%02x".format(it) }
    }
}

class ProfileRepositoryImpl(
    private val remote: MatuleRemoteDataSource,
    private val prefs: AppPreferences,
) : ProfileRepository {
    override suspend fun getProfile(): Outcome<User> = prefs.withUser { remote.getProfile(it) }
    override suspend fun updateProfile(draft: ProfileDraft): Outcome<User> = prefs.withUser { remote.updateProfile(it, draft) }
}

class CatalogRepositoryImpl(
    private val remote: MatuleRemoteDataSource,
    private val prefs: AppPreferences,
) : CatalogRepository {

    override suspend fun cachedHome(): HomeData? = prefs.get(Keys.homeCache)?.let(LocalCodec::decodeHome)

    override suspend fun loadHome(): Outcome<HomeData> {
        val news = remote.getNews()
        if (news is Outcome.Error) return news
        val products = remote.getCatalog(null)
        if (products is Outcome.Error) return products
        val data = HomeData((news as Outcome.Success).data, (products as Outcome.Success).data)
        prefs.set(Keys.homeCache, LocalCodec.encodeHome(data))
        return Outcome.Success(data)
    }

    override suspend fun getNews() = remote.getNews()
    override suspend fun getCatalog(category: String?) = remote.getCatalog(category)
    override suspend fun search(query: String) = remote.search(query)
    override suspend fun getProduct(id: String) = remote.getProduct(id)
}

class CartRepositoryImpl(
    private val remote: MatuleRemoteDataSource,
    private val prefs: AppPreferences,
) : CartRepository {
    private val state = MutableStateFlow<List<CartItem>>(emptyList())
    override val cart: StateFlow<List<CartItem>> = state.asStateFlow()

    override suspend fun refresh() = prefs.withUser { remote.getCart(it) }.onSuccess { state.value = it }

    override suspend fun add(product: Product): Outcome<Unit> {
        val existing = state.value.firstOrNull { it.product.id == product.id }
        if (existing != null) return changeCount(existing, existing.count + 1)
        return prefs.withUser { remote.addToCart(it, product.id, 1) }.andRefresh()
    }

    override suspend fun changeCount(item: CartItem, count: Int) =
        remote.updateCartItem(item.id, count.coerceAtLeast(1)).andRefresh()

    override suspend fun remove(item: CartItem) = remote.removeFromCart(item.id).andRefresh()

    override suspend fun clear(): Outcome<Unit> {
        state.value.forEach { item -> remote.removeFromCart(item.id).let { if (it is Outcome.Error) return it } }
        return refresh().map { }
    }

    override suspend fun checkout(): Outcome<Unit> {
        val items = state.value
        if (items.isEmpty()) return Outcome.Error("Корзина пуста")
        prefs.withUser { remote.createOrder(it, items) }.let { if (it is Outcome.Error) return it }
        return clear()
    }

    private suspend fun Outcome<Unit>.andRefresh(): Outcome<Unit> =
        if (this is Outcome.Error) this else refresh().map { }
}

class ProjectRepositoryImpl(
    private val remote: MatuleRemoteDataSource,
    private val prefs: AppPreferences,
) : ProjectRepository {
    private var cache: List<Project> = emptyList()

    override suspend fun getProjects() = prefs.withUser { remote.getProjects(it) }.onSuccess { cache = it }

    override suspend fun getProject(id: String): Outcome<Project> {
        cache.firstOrNull { it.id == id }?.let { return Outcome.Success(it) }
        return getProjects().let { result ->
            when (result) {
                is Outcome.Error -> result
                is Outcome.Success -> result.data.firstOrNull { it.id == id }?.let { Outcome.Success(it) }
                    ?: Outcome.Error("Проект не найден")
            }
        }
    }

    override suspend fun createProject(project: NewProject) = prefs.withUser { remote.createProject(it, project) }
}

class SettingsRepositoryImpl(private val prefs: AppPreferences) : SettingsRepository {
    override val notificationsEnabled: Flow<Boolean> = prefs.observe(Keys.notifications).map { it ?: true }
    override suspend fun setNotificationsEnabled(enabled: Boolean) = prefs.set(Keys.notifications, enabled)
    override suspend fun isNotificationsEnabled() = prefs.get(Keys.notifications) ?: true
    override suspend fun lastRoute() = prefs.get(Keys.lastRoute)
    override suspend fun saveLastRoute(route: String) = prefs.set(Keys.lastRoute, route)
    override suspend fun profileDraft() = prefs.get(Keys.profileDraft)?.let(LocalCodec::decodeDraft) ?: ProfileDraft()
    override suspend fun saveProfileDraft(draft: ProfileDraft) = prefs.set(Keys.profileDraft, LocalCodec.encodeDraft(draft))
    override suspend fun clearProfileDraft() = prefs.remove(Keys.profileDraft)

    override suspend fun lastOpenedProject(): Pair<String, String>? {
        val id = prefs.get(Keys.lastProjectId) ?: return null
        return id to prefs.get(Keys.lastProjectTitle).orEmpty()
    }

    override suspend fun saveLastOpenedProject(id: String, title: String) {
        prefs.set(Keys.lastProjectId, id)
        prefs.set(Keys.lastProjectTitle, title)
    }
}
