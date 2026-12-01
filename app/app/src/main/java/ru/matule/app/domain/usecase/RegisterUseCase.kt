package ru.matule.app.domain.usecase

import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.model.ProfileDraft
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.ProfileRepository
import ru.matule.app.domain.repository.SettingsRepository

/**
 * Регистрация: создание пользователя, вход и заполнение профиля
 * данными с экрана «Создание профиля».
 */
class RegisterUseCase(
    private val auth: AuthRepository,
    private val profile: ProfileRepository,
    private val settings: SettingsRepository,
) {
    suspend operator fun invoke(draft: ProfileDraft, password: String): Outcome<Unit> {
        auth.signUp(draft.email, password).let { if (it is Outcome.Error) return it }
        auth.signIn(draft.email, password).let { if (it is Outcome.Error) return it }
        profile.updateProfile(draft).let { if (it is Outcome.Error) return it }
        settings.clearProfileDraft()
        return Outcome.Success(Unit)
    }
}
