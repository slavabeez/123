package ru.matule.app.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.PinRepository
import ru.matule.app.domain.repository.SettingsRepository
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.app.presentation.navigation.Routes
import ru.matule.uikit.theme.MatuleTheme

/**
 * Решает, куда идти после заставки:
 * авторизован — на вход по PIN/биометрии (или создание PIN), иначе — на вход и регистрацию
 * (или на экран регистрации, где пользователь был до перезапуска).
 */
class SplashViewModel(
    private val auth: AuthRepository,
    private val pin: PinRepository,
    private val settings: SettingsRepository,
) : androidx.lifecycle.ViewModel() {
    suspend fun destination(): String {
        if (auth.currentSession() != null) {
            return if (pin.hasPin()) Routes.PIN_LOGIN else Routes.PIN_CREATE
        }
        val last = settings.lastRoute()
        return if (last in Routes.authRoutes) last!! else Routes.LOGIN
    }
}

/** «Заставка»: градиент и название приложения. */
@Composable
fun SplashScreen(onNavigate: (String) -> Unit) {
    val vm = matuleViewModel { SplashViewModel(it.authRepository, it.pinRepository, it.settingsRepository) }
    LaunchedEffect(Unit) {
        delay(1_500)
        onNavigate(vm.destination())
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF74C8E4), Color(0xFF2254F5), Color(0xFF74C8E4)))),
        contentAlignment = Alignment.Center,
    ) {
        Text("Matule", style = MatuleTheme.typography.title1Semibold.copy(fontSize = 40.sp, lineHeight = 48.sp), color = MatuleTheme.colors.white)
    }
}
