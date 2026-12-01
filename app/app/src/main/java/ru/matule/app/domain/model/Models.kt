package ru.matule.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/** Пользователь. */
data class User(
    val id: String,
    val email: String,
    val firstname: String,
    val lastname: String,
    val patronymic: String,
    val birthday: LocalDate?,
    val gender: Gender?,
)

/** Пол пользователя. [apiValue] — значение на сервере. */
enum class Gender(val apiValue: String, val title: String) {
    Male("male", "Мужской"),
    Female("female", "Женский");

    companion object {
        fun fromApi(value: String): Gender? = entries.firstOrNull { it.apiValue == value }
    }
}

/** Активная сессия: кто вошёл. */
data class Session(val userId: String, val email: String)

/** Акция / новость. [imageUrl] — полный адрес картинки или `null`. */
data class News(val id: String, val title: String, val price: Double, val imageUrl: String?)

/** Товар-описание из каталога. */
data class Product(
    val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val type: String,
    val category: String,
    val approximateCost: String,
)

/** Позиция корзины. */
data class CartItem(val id: String, val product: Product, val count: Int) {
    val total: Double get() = product.price * count
}

/** Проект пользователя. */
data class Project(
    val id: String,
    val title: String,
    val type: String,
    val dateStart: LocalDate?,
    val dateEnd: LocalDate?,
    val recipient: String,
    val descriptionSource: String,
    val category: String,
    val imageUrl: String?,
    val created: LocalDateTime?,
)

/** Картинка, выбранная пользователем (камера или галерея). */
class PickedImage(val fileName: String, val mimeType: String, val bytes: ByteArray)

/** Данные нового проекта. */
data class NewProject(
    val title: String,
    val type: String,
    val dateStart: LocalDate,
    val dateEnd: LocalDate,
    val recipient: String,
    val descriptionSource: String,
    val category: String,
    val image: PickedImage?,
)

/** Черновик экрана «Создание профиля»: переживает перезапуск приложения. */
data class ProfileDraft(
    val firstname: String = "",
    val patronymic: String = "",
    val lastname: String = "",
    val birthday: LocalDate? = null,
    val gender: Gender? = null,
    val email: String = "",
)

/** Данные главной страницы (кэшируются). */
data class HomeData(val news: List<News>, val products: List<Product>)
