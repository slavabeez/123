package ru.matule.app.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import ru.matule.app.domain.model.CartItem
import ru.matule.app.domain.model.HomeData
import ru.matule.app.domain.model.NewProject
import ru.matule.app.domain.model.News
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.model.ProfileDraft
import ru.matule.app.domain.model.Project
import ru.matule.app.domain.model.Session
import ru.matule.app.domain.model.User

/** Авторизация и сессия. */
interface AuthRepository {
    /** Текущая сохранённая сессия или `null`. */
    suspend fun currentSession(): Session?
    /** Проверка и продление сохранённой сессии на сервере. */
    suspend fun refreshSession(): Outcome<Session>
    suspend fun signIn(email: String, password: String): Outcome<Session>
    /** Создание пользователя с почтой и паролем. */
    suspend fun signUp(email: String, password: String): Outcome<Unit>
    /** Выход: удаляет сессию, PIN-код и локальные данные пользователя. */
    suspend fun logout()
}

/** PIN-код для быстрого входа. */
interface PinRepository {
    suspend fun hasPin(): Boolean
    suspend fun savePin(pin: String)
    suspend fun checkPin(pin: String): Boolean
}

/** Профиль пользователя. */
interface ProfileRepository {
    suspend fun getProfile(): Outcome<User>
    suspend fun updateProfile(draft: ProfileDraft): Outcome<User>
}

/** Каталог, акции и поиск. */
interface CatalogRepository {
    /** Закэшированные данные главной страницы или `null`. */
    suspend fun cachedHome(): HomeData?
    /** Загрузка главной страницы с сервера; при успехе обновляет кэш. */
    suspend fun loadHome(): Outcome<HomeData>
    suspend fun getNews(): Outcome<List<News>>
    suspend fun getCatalog(category: String? = null): Outcome<List<Product>>
    suspend fun search(query: String): Outcome<List<Product>>
    suspend fun getProduct(id: String): Outcome<Product>
}

/** Корзина. Состояние общее для всех экранов. */
interface CartRepository {
    val cart: StateFlow<List<CartItem>>
    suspend fun refresh(): Outcome<List<CartItem>>
    suspend fun add(product: Product): Outcome<Unit>
    suspend fun changeCount(item: CartItem, count: Int): Outcome<Unit>
    suspend fun remove(item: CartItem): Outcome<Unit>
    suspend fun clear(): Outcome<Unit>
    /** Оформление заказа из текущей корзины; после успеха корзина очищается. */
    suspend fun checkout(): Outcome<Unit>
}

/** Проекты пользователя. */
interface ProjectRepository {
    suspend fun getProjects(): Outcome<List<Project>>
    suspend fun getProject(id: String): Outcome<Project>
    suspend fun createProject(project: NewProject): Outcome<Project>
}

/** Локальные настройки и сохранённое состояние экранов. */
interface SettingsRepository {
    val notificationsEnabled: Flow<Boolean>
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun isNotificationsEnabled(): Boolean
    /** Последний открытый экран (маршрут навигации). */
    suspend fun lastRoute(): String?
    suspend fun saveLastRoute(route: String)
    suspend fun profileDraft(): ProfileDraft
    suspend fun saveProfileDraft(draft: ProfileDraft)
    suspend fun clearProfileDraft()
    /** Последний открытый проект (для напоминания о бездействии). */
    suspend fun lastOpenedProject(): Pair<String, String>?
    suspend fun saveLastOpenedProject(id: String, title: String)
}
