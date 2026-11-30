package ru.matule.app.presentation.pin

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.matule.app.domain.model.ErrorKind
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.PinRepository
import ru.matule.app.domain.repository.SettingsRepository
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.ScrollScreen
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.app.presentation.navigation.Routes
import ru.matule.uikit.components.PinIndicator
import ru.matule.uikit.components.PinPad
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

private const val PIN_LENGTH = 4

data class PinState(val pin: String = "", val error: Boolean = false)

/**
 * Создание PIN-кода (после входа/регистрации) или вход по PIN-коду и биометрии.
 * После входа открывается последний экран до перезапуска приложения.
 */
class PinViewModel(
    private val createMode: Boolean,
    private val pins: PinRepository,
    private val auth: AuthRepository,
    private val settings: SettingsRepository,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _state = MutableStateFlow(PinState())
    val state: StateFlow<PinState> = _state.asStateFlow()

    fun onDigit(digit: Int, onDone: (String) -> Unit, onLogout: () -> Unit) {
        val pin = _state.value.pin + digit
        if (pin.length > PIN_LENGTH) return
        _state.update { PinState(pin) }
        if (pin.length < PIN_LENGTH) return
        launch {
            if (createMode) {
                pins.savePin(pin)
                onDone(Routes.HOME)
            } else if (pins.checkPin(pin)) {
                unlock(onDone, onLogout)
            } else {
                _state.update { it.copy(error = true) }
                delay(600)
                _state.value = PinState()
            }
        }
    }

    fun onBackspace() = _state.update { PinState(it.pin.dropLast(1)) }

    /** Успешная проверка PIN или биометрии: продлеваем сессию и открываем последний экран. */
    fun unlock(onDone: (String) -> Unit, onLogout: () -> Unit) = launch {
        val refresh = auth.refreshSession()
        if (refresh is Outcome.Error && refresh.kind == ErrorKind.Unauthorized) {
            auth.logout()
            messages.error(refresh.message)
            onLogout()
            return@launch
        }
        // Без сети пускаем в приложение: главная страница покажет кэш.
        val last = settings.lastRoute()
        onDone(if (last != null && Routes.isMainRoute(last)) last else Routes.HOME)
    }
}

/** Экраны «Создайте пароль» и «Вход» (PIN-код). */
@Composable
fun PinScreen(createMode: Boolean, onDone: (String) -> Unit, onLogout: () -> Unit) {
    val vm = matuleViewModel(key = "pin_$createMode") {
        PinViewModel(createMode, it.pinRepository, it.authRepository, it.settingsRepository, it.messages)
    }
    val state by vm.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current as FragmentActivity
    val biometricAvailable = !createMode &&
        BiometricManager.from(activity).canAuthenticate(BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    val showBiometric = { showBiometricPrompt(activity) { vm.unlock(onDone, onLogout) } }

    LaunchedEffect(Unit) { if (biometricAvailable) showBiometric() }

    ScrollScreen {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(72.dp))
            Text(
                if (createMode) "Создайте пароль" else "Вход",
                style = MatuleTheme.typography.title1ExtraBold,
                color = MatuleTheme.colors.black,
            )
            if (createMode) {
                Spacer(Modifier.height(MatuleDimens.s))
                Text(
                    "Для защиты ваших персональных данных",
                    style = MatuleTheme.typography.textRegular,
                    color = MatuleTheme.colors.description,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(56.dp))
            PinIndicator(state.pin.length, PIN_LENGTH, isError = state.error)
            Spacer(Modifier.height(60.dp))
            PinPad(
                onDigit = { vm.onDigit(it, onDone, onLogout) },
                onBackspace = vm::onBackspace,
                bottomLeft = if (biometricAvailable) {
                    {
                        MatuleIcon(
                            MatuleIcons.Fingerprint,
                            size = 32.dp,
                            tint = MatuleTheme.colors.accent,
                            modifier = Modifier.clickable { showBiometric() },
                        )
                    }
                } else null,
            )
        }
    }
}

private fun showBiometricPrompt(activity: FragmentActivity, onSuccess: () -> Unit) {
    val prompt = BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
        },
    )
    prompt.authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Вход в Matule")
            .setSubtitle("Подтвердите вход отпечатком или лицом")
            .setAllowedAuthenticators(BIOMETRIC_WEAK)
            .setNegativeButtonText("Ввести PIN-код")
            .build(),
    )
}
