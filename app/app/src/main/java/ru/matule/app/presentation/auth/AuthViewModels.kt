package ru.matule.app.presentation.auth

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.matule.app.domain.model.Gender
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.model.ProfileDraft
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.SettingsRepository
import ru.matule.app.domain.usecase.RegisterUseCase
import ru.matule.app.domain.usecase.ValidateEmailUseCase
import ru.matule.app.domain.usecase.ValidatePasswordUseCase
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.MessageBus
import java.time.LocalDate

/** Состояние экрана «Вход и регистрация». */
data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val loading: Boolean = false,
) {
    val canSubmit get() = email.isNotBlank() && password.isNotBlank() && !loading
}

class LoginViewModel(
    private val auth: AuthRepository,
    private val validateEmail: ValidateEmailUseCase,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onEmail(value: String) = _state.update { it.copy(email = value.trim(), emailError = null) }
    fun onPassword(value: String) = _state.update { it.copy(password = value) }

    fun submit(onSuccess: () -> Unit) {
        val s = _state.value
        validateEmail(s.email)?.let { error -> _state.update { it.copy(emailError = error) }; return }
        _state.update { it.copy(loading = true) }
        launch {
            val result = auth.signIn(s.email, s.password)
            _state.update { it.copy(loading = false) }
            if (result.dataOrReport() != null) onSuccess()
        }
    }

    fun socialUnavailable(service: String) = messages.error("Вход через $service пока недоступен")
}

/** Экран «Создание профиля»: черновик сохраняется и восстанавливается после перезапуска. */
class CreateProfileViewModel(
    private val settings: SettingsRepository,
    private val validateEmail: ValidateEmailUseCase,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _draft = MutableStateFlow(ProfileDraft())
    val draft: StateFlow<ProfileDraft> = _draft.asStateFlow()
    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    init {
        viewModelScope.launch { _draft.value = settings.profileDraft() }
    }

    fun update(transform: ProfileDraft.() -> ProfileDraft) {
        _draft.update(transform)
        _emailError.value = null
        viewModelScope.launch { settings.saveProfileDraft(_draft.value) }
    }

    fun onFirstname(v: String) = update { copy(firstname = v) }
    fun onPatronymic(v: String) = update { copy(patronymic = v) }
    fun onLastname(v: String) = update { copy(lastname = v) }
    fun onBirthday(v: LocalDate) = update { copy(birthday = v) }
    fun onGender(v: Gender) = update { copy(gender = v) }
    fun onEmail(v: String) = update { copy(email = v.trim()) }

    val ProfileDraft.isComplete
        get() = firstname.isNotBlank() && patronymic.isNotBlank() && lastname.isNotBlank() &&
            birthday != null && gender != null && email.isNotBlank()

    fun next(onValid: () -> Unit) {
        val error = validateEmail(_draft.value.email)
        _emailError.value = error
        if (error == null && _draft.value.isComplete) onValid()
    }
}

/** Состояние экрана «Создание пароля». */
data class PasswordState(
    val password: String = "",
    val repeat: String = "",
    val passwordError: String? = null,
    val repeatError: String? = null,
    val loading: Boolean = false,
) {
    val canSubmit get() = password.isNotEmpty() && repeat.isNotEmpty() && !loading
}

class CreatePasswordViewModel(
    private val settings: SettingsRepository,
    private val validatePassword: ValidatePasswordUseCase,
    private val register: RegisterUseCase,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _state = MutableStateFlow(PasswordState())
    val state: StateFlow<PasswordState> = _state.asStateFlow()

    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null) }
    fun onRepeat(v: String) = _state.update { it.copy(repeat = v, repeatError = null) }

    fun save(onSuccess: () -> Unit) {
        val s = _state.value
        val passwordError = validatePassword(s.password)
        val repeatError = if (s.password != s.repeat) "Пароли не совпадают" else null
        if (passwordError != null || repeatError != null) {
            _state.update { it.copy(passwordError = passwordError, repeatError = repeatError) }
            return
        }
        _state.update { it.copy(loading = true) }
        launch {
            val result = register(settings.profileDraft(), s.password)
            _state.update { it.copy(loading = false) }
            if (result is Outcome.Success) onSuccess() else result.dataOrReport()
        }
    }
}
