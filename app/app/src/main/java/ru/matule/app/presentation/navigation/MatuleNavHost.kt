package ru.matule.app.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay
import ru.matule.app.MatuleApp
import ru.matule.app.presentation.auth.CreatePasswordScreen
import ru.matule.app.presentation.auth.CreateProfileScreen
import ru.matule.app.presentation.auth.LoginScreen
import ru.matule.app.presentation.cart.CartScreen
import ru.matule.app.presentation.catalog.CatalogScreen
import ru.matule.app.presentation.documents.AgreementScreen
import ru.matule.app.presentation.documents.PolicyScreen
import ru.matule.app.presentation.home.HomeScreen
import ru.matule.app.presentation.pin.PinScreen
import ru.matule.app.presentation.profile.ProfileScreen
import ru.matule.app.presentation.projects.CreateProjectScreen
import ru.matule.app.presentation.projects.ProjectDetailsScreen
import ru.matule.app.presentation.projects.ProjectsScreen
import ru.matule.app.presentation.splash.SplashScreen
import ru.matule.uikit.components.MatuleSnackbar
import ru.matule.uikit.components.MatuleTabBar
import ru.matule.uikit.components.TabItem
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleTheme

private val tabs = listOf(
    TabItem(Routes.HOME, "Главная", MatuleIcons.Home),
    TabItem(Routes.CATALOG, "Каталог", MatuleIcons.Catalog),
    TabItem(Routes.PROJECTS, "Проекты", MatuleIcons.Projects),
    TabItem(Routes.PROFILE, "Профиль", MatuleIcons.Profile),
)

/** Корень интерфейса: навигация, нижняя панель и общий снэкбар уведомлений. */
@Composable
fun MatuleNavHost(nav: NavHostController = rememberNavController()) {
    val container = (LocalContext.current.applicationContext as MatuleApp).container
    val message by container.messages.message.collectAsStateWithLifecycle()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    // Сохранение последнего открытого экрана для восстановления после перезапуска.
    LaunchedEffect(entry) {
        val actual = entry?.actualRoute() ?: return@LaunchedEffect
        if (Routes.isRestorable(route.orEmpty())) container.settingsRepository.saveLastRoute(actual)
    }
    // Уведомление закрывается само через 5 секунд или по нажатию на крестик.
    LaunchedEffect(message) {
        if (message != null) {
            delay(5_000)
            container.messages.dismiss()
        }
    }

    Box(Modifier.fillMaxSize().background(MatuleTheme.colors.white)) {
        Column(Modifier.fillMaxSize()) {
            NavHost(nav, startDestination = Routes.SPLASH, modifier = Modifier.weight(1f)) {
                composable(Routes.SPLASH) { SplashScreen(onNavigate = { nav.replaceAll(it) }) }
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onRegister = { nav.navigate(Routes.CREATE_PROFILE) },
                        onSignedIn = { nav.replaceAll(Routes.PIN_CREATE) },
                    )
                }
                composable(Routes.CREATE_PROFILE) {
                    CreateProfileScreen(onBack = { nav.backOr(Routes.LOGIN) }, onNext = { nav.navigate(Routes.CREATE_PASSWORD) })
                }
                composable(Routes.CREATE_PASSWORD) {
                    CreatePasswordScreen(onBack = { nav.backOr(Routes.CREATE_PROFILE) }, onRegistered = { nav.replaceAll(Routes.PIN_CREATE) })
                }
                composable(Routes.PIN_CREATE) { PinScreen(createMode = true, onDone = { nav.replaceAll(it) }, onLogout = { nav.replaceAll(Routes.LOGIN) }) }
                composable(Routes.PIN_LOGIN) { PinScreen(createMode = false, onDone = { nav.replaceAll(it) }, onLogout = { nav.replaceAll(Routes.LOGIN) }) }
                composable(Routes.HOME) {
                    HomeScreen(
                        onSearch = { nav.navigateTab(Routes.CATALOG) },
                        onCart = { nav.navigate(Routes.CART) },
                    )
                }
                composable(Routes.CATALOG) {
                    CatalogScreen(onCart = { nav.navigate(Routes.CART) }, onProfile = { nav.navigateTab(Routes.PROFILE) })
                }
                composable(Routes.CART) { CartScreen(onBack = { nav.backOr(Routes.HOME) }, onOrdered = { nav.navigateTab(Routes.HOME) }) }
                composable(Routes.PROJECTS) {
                    ProjectsScreen(onCreate = { nav.navigate(Routes.PROJECT_CREATE) }, onOpen = { nav.navigate(Routes.project(it)) })
                }
                composable(Routes.PROJECT_CREATE) { CreateProjectScreen(onCreated = { nav.backOr(Routes.PROJECTS) }) }
                composable(Routes.PROJECT, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    ProjectDetailsScreen(id = it.arguments?.getString("id").orEmpty(), onBack = { nav.backOr(Routes.PROJECTS) })
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        onPolicy = { nav.navigate(Routes.POLICY) },
                        onAgreement = { nav.navigate(Routes.AGREEMENT) },
                        onLoggedOut = { nav.replaceAll(Routes.LOGIN) },
                    )
                }
                composable(Routes.POLICY) { PolicyScreen(onBack = { nav.backOr(Routes.PROFILE) }) }
                composable(Routes.AGREEMENT) { AgreementScreen(onBack = { nav.backOr(Routes.PROFILE) }) }
            }
            if (route in Routes.tabRoutes) {
                val selected = if (route == Routes.PROJECT_CREATE) Routes.PROJECTS else route.orEmpty()
                MatuleTabBar(tabs, selected, onSelect = { nav.navigateTab(it.id) })
            }
        }
        MatuleSnackbar(message, onDismiss = container.messages::dismiss)
    }
}

/** Переход с очисткой стека (после входа, выхода и т.п.). */
fun NavHostController.replaceAll(route: String) = navigate(route) {
    popUpTo(0) { inclusive = true }
    launchSingleTop = true
}

/** Переключение вкладки нижней панели с сохранением их состояния. */
fun NavHostController.navigateTab(route: String) = navigate(route) {
    popUpTo(Routes.HOME) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/** «Назад», а если стек пуст (экран восстановлен после перезапуска) — на [fallback]. */
fun NavHostController.backOr(fallback: String) {
    if (!popBackStack()) replaceAll(fallback)
}
