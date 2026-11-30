package ru.matule.app.presentation.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import ru.matule.app.domain.model.User
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.ProfileRepository
import ru.matule.app.domain.repository.SettingsRepository
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.ScrollScreen
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.MatuleToggle
import ru.matule.uikit.components.TextLink
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** «Профиль»: данные с сервера, настройка уведомлений, документы, выход. */
class ProfileViewModel(
    private val profile: ProfileRepository,
    private val auth: AuthRepository,
    private val settings: SettingsRepository,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()
    val notifications: StateFlow<Boolean> = settings.notificationsEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        launch { _user.value = profile.getProfile().dataOrReport() }
    }

    fun setNotifications(enabled: Boolean) = launch { settings.setNotificationsEnabled(enabled) }

    fun orders() = messages.success("Мои заказы", "История заказов появится в следующей версии")

    fun logout(onDone: () -> Unit) = launch {
        auth.logout()
        onDone()
    }
}

@Composable
fun ProfileScreen(onPolicy: () -> Unit, onAgreement: () -> Unit, onLoggedOut: () -> Unit) {
    val vm = matuleViewModel {
        ProfileViewModel(it.profileRepository, it.authRepository, it.settingsRepository, it.messages)
    }
    val user by vm.user.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val t = MatuleTheme.typography
    val c = MatuleTheme.colors

    ScrollScreen {
        Spacer(Modifier.height(MatuleDimens.xxl))
        Text(user?.firstname?.ifBlank { null } ?: "Профиль", style = t.title1ExtraBold, color = c.black)
        Text(user?.email.orEmpty(), style = t.headlineRegular, color = c.description)
        Spacer(Modifier.height(MatuleDimens.xxl))
        MenuRow("📋", "Мои заказы", Modifier.clickable(onClick = vm::orders))
        MenuRow("⚙️", "Уведомления") { MatuleToggle(notifications, vm::setNotifications) }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(MatuleDimens.xxl))
        androidx.compose.foundation.layout.Column(
            Modifier.fillMaxWidth().padding(bottom = MatuleDimens.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MatuleDimens.l),
        ) {
            TextLink("Политика конфиденциальности", onPolicy, color = c.placeholder)
            TextLink("Пользовательское соглашение", onAgreement, color = c.placeholder)
            TextLink("Выход", { vm.logout(onLoggedOut) }, color = c.error)
        }
    }
}

@Composable
private fun MenuRow(emoji: String, title: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(vertical = MatuleDimens.m), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, style = MatuleTheme.typography.title1Semibold)
        Spacer(Modifier.padding(horizontal = 10.dp))
        Text(title, style = MatuleTheme.typography.title3Semibold, color = MatuleTheme.colors.black, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}
