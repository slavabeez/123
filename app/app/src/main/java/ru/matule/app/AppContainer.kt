package ru.matule.app

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import ru.matule.app.data.demo.DemoRemoteDataSource
import ru.matule.app.data.local.AppPreferences
import ru.matule.app.data.local.PersistentTokenStorage
import ru.matule.app.data.remote.MatuleRemoteDataSource
import ru.matule.app.data.remote.NetworkRemoteDataSource
import ru.matule.app.data.repository.AuthRepositoryImpl
import ru.matule.app.data.repository.CartRepositoryImpl
import ru.matule.app.data.repository.CatalogRepositoryImpl
import ru.matule.app.data.repository.PinRepositoryImpl
import ru.matule.app.data.repository.ProfileRepositoryImpl
import ru.matule.app.data.repository.ProjectRepositoryImpl
import ru.matule.app.data.repository.SettingsRepositoryImpl
import ru.matule.app.data.system.AppMetricaAnalytics
import ru.matule.app.data.system.WorkReminderScheduler
import ru.matule.app.domain.repository.AuthRepository
import ru.matule.app.domain.repository.CartRepository
import ru.matule.app.domain.repository.CatalogRepository
import ru.matule.app.domain.repository.PinRepository
import ru.matule.app.domain.repository.ProfileRepository
import ru.matule.app.domain.repository.ProjectRepository
import ru.matule.app.domain.repository.SettingsRepository
import ru.matule.app.domain.service.Analytics
import ru.matule.app.domain.service.ReminderScheduler
import ru.matule.app.domain.usecase.RegisterUseCase
import ru.matule.app.domain.usecase.ValidateEmailUseCase
import ru.matule.app.domain.usecase.ValidatePasswordUseCase
import ru.matule.app.presentation.common.MessageBus
import ru.matule.network.api.PocketBaseMatuleApi

/** Ручной DI: создаёт и хранит зависимости приложения. */
class AppContainer(app: Application) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val prefs = AppPreferences(app)
    private val tokens = PersistentTokenStorage(prefs, appScope)

    // Единственное место, где выбирается источник данных: сервер (сетевая библиотека) или демо без сервера.
    private val remote: MatuleRemoteDataSource =
        if (BuildConfig.DEMO) DemoRemoteDataSource(app, tokens)
        else NetworkRemoteDataSource(PocketBaseMatuleApi(BuildConfig.BASE_URL, tokens = tokens))

    val authRepository: AuthRepository = AuthRepositoryImpl(remote, prefs, tokens)
    val pinRepository: PinRepository = PinRepositoryImpl(prefs)
    val profileRepository: ProfileRepository = ProfileRepositoryImpl(remote, prefs)
    val catalogRepository: CatalogRepository = CatalogRepositoryImpl(remote, prefs)
    val cartRepository: CartRepository = CartRepositoryImpl(remote, prefs)
    val projectRepository: ProjectRepository = ProjectRepositoryImpl(remote, prefs)
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(prefs)

    val analytics: Analytics = AppMetricaAnalytics(app, BuildConfig.APPMETRICA_KEY)
    val reminders: ReminderScheduler = WorkReminderScheduler(app)
    val messages = MessageBus()

    val validateEmail = ValidateEmailUseCase()
    val validatePassword = ValidatePasswordUseCase()
    val register = RegisterUseCase(authRepository, profileRepository, settingsRepository)
}
