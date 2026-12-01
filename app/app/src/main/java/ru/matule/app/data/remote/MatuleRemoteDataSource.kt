package ru.matule.app.data.remote

import ru.matule.app.domain.model.CartItem
import ru.matule.app.domain.model.NewProject
import ru.matule.app.domain.model.News
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.model.ProfileDraft
import ru.matule.app.domain.model.Project
import ru.matule.app.domain.model.Session
import ru.matule.app.domain.model.User

/**
 * Уровень абстракции над сетевой библиотекой. Репозитории зависят только
 * от этого интерфейса, поэтому библиотеку сетевого слоя можно заменить,
 * написав другую реализацию (сейчас — [NetworkRemoteDataSource]).
 */
interface MatuleRemoteDataSource {
    suspend fun signIn(email: String, password: String): Outcome<Session>
    suspend fun refreshSession(): Outcome<Session>
    suspend fun signUp(email: String, password: String): Outcome<Unit>
    suspend fun logout()
    suspend fun getProfile(userId: String): Outcome<User>
    suspend fun updateProfile(userId: String, draft: ProfileDraft): Outcome<User>
    suspend fun getNews(): Outcome<List<News>>
    suspend fun getCatalog(category: String?): Outcome<List<Product>>
    suspend fun search(query: String): Outcome<List<Product>>
    suspend fun getProduct(id: String): Outcome<Product>
    suspend fun getCart(userId: String): Outcome<List<CartItem>>
    suspend fun addToCart(userId: String, productId: String, count: Int): Outcome<Unit>
    suspend fun updateCartItem(itemId: String, count: Int): Outcome<Unit>
    suspend fun removeFromCart(itemId: String): Outcome<Unit>
    suspend fun createOrder(userId: String, items: List<CartItem>): Outcome<Unit>
    suspend fun getProjects(userId: String): Outcome<List<Project>>
    suspend fun createProject(userId: String, project: NewProject): Outcome<Project>
}
