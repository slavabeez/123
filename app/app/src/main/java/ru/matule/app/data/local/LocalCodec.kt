package ru.matule.app.data.local

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.matule.app.domain.model.Gender
import ru.matule.app.domain.model.HomeData
import ru.matule.app.domain.model.News
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.model.ProfileDraft
import java.time.LocalDate

/** Сериализация локальных данных (кэш главной, черновик профиля) в JSON-строки. */
internal object LocalCodec {
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class NewsCache(val id: String, val title: String, val price: Double, val imageUrl: String?)

    @Serializable
    private data class ProductCache(
        val id: String, val title: String, val description: String, val price: Double,
        val type: String, val category: String, val approximateCost: String,
    )

    @Serializable
    private data class HomeCache(val news: List<NewsCache>, val products: List<ProductCache>)

    @Serializable
    private data class DraftCache(
        val firstname: String, val patronymic: String, val lastname: String,
        val birthday: String?, val gender: String?, val email: String,
    )

    fun encodeHome(data: HomeData): String = json.encodeToString(
        HomeCache.serializer(),
        HomeCache(
            data.news.map { NewsCache(it.id, it.title, it.price, it.imageUrl) },
            data.products.map { ProductCache(it.id, it.title, it.description, it.price, it.type, it.category, it.approximateCost) },
        ),
    )

    fun decodeHome(raw: String): HomeData? = runCatching {
        val cache = json.decodeFromString(HomeCache.serializer(), raw)
        HomeData(
            cache.news.map { News(it.id, it.title, it.price, it.imageUrl) },
            cache.products.map { Product(it.id, it.title, it.description, it.price, it.type, it.category, it.approximateCost) },
        )
    }.getOrNull()

    fun encodeDraft(d: ProfileDraft): String = json.encodeToString(
        DraftCache.serializer(),
        DraftCache(d.firstname, d.patronymic, d.lastname, d.birthday?.toString(), d.gender?.apiValue, d.email),
    )

    fun decodeDraft(raw: String): ProfileDraft? = runCatching {
        val c = json.decodeFromString(DraftCache.serializer(), raw)
        ProfileDraft(c.firstname, c.patronymic, c.lastname, c.birthday?.let(LocalDate::parse), c.gender?.let(Gender::fromApi), c.email)
    }.getOrNull()
}
