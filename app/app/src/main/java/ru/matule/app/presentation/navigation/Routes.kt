package ru.matule.app.presentation.navigation

import androidx.navigation.NavBackStackEntry

/** Маршруты навигации. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CREATE_PROFILE = "create_profile"
    const val CREATE_PASSWORD = "create_password"
    const val PIN_CREATE = "pin_create"
    const val PIN_LOGIN = "pin_login"
    const val HOME = "home"
    const val CATALOG = "catalog"
    const val CART = "cart"
    const val PROJECTS = "projects"
    const val PROJECT_CREATE = "project_create"
    const val PROJECT = "project/{id}"
    const val PROFILE = "profile"
    const val POLICY = "policy"
    const val AGREEMENT = "agreement"

    fun project(id: String) = "project/$id"

    /** Экраны регистрации и входа, на которые можно вернуться после перезапуска без сессии. */
    val authRoutes = setOf(LOGIN, CREATE_PROFILE, CREATE_PASSWORD)

    /** Экраны, на которых видна нижняя панель. */
    val tabRoutes = setOf(HOME, CATALOG, PROJECTS, PROJECT_CREATE, PROFILE)

    /** Экраны, которые не запоминаются как «последний экран». */
    private val transient = setOf(SPLASH, PIN_CREATE, PIN_LOGIN)

    /** Нужно ли запоминать маршрут для восстановления после перезапуска. */
    fun isRestorable(route: String) = route !in transient

    /** Является ли маршрут экраном авторизованной части приложения. */
    fun isMainRoute(route: String) = route !in transient && route !in authRoutes
}

/** Фактический маршрут записи стека с подставленными аргументами, например `project/abc`. */
fun NavBackStackEntry.actualRoute(): String? {
    val pattern = destination.route ?: return null
    return Regex("\\{(\\w+)\\}").replace(pattern) { arguments?.getString(it.groupValues[1]).orEmpty() }
}
