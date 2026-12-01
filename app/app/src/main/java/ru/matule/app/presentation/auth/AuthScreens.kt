package ru.matule.app.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.matule.app.BuildConfig
import ru.matule.app.data.demo.DemoRemoteDataSource
import ru.matule.app.domain.model.Gender
import ru.matule.app.presentation.common.DateField
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.ScrollScreen
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.LoginButton
import ru.matule.uikit.components.MatuleButton
import ru.matule.uikit.components.MatuleInput
import ru.matule.uikit.components.MatuleSelect
import ru.matule.uikit.components.SelectOption
import ru.matule.uikit.components.TextLink
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** Заголовок экранов авторизации со смайликом и подзаголовком. */
@Composable
private fun AuthTitle(title: String, subtitle: String, emoji: String? = "✋") {
    Spacer(Modifier.height(MatuleDimens.xxl))
    Text(
        listOfNotNull(emoji, title).joinToString(" "),
        style = MatuleTheme.typography.title1ExtraBold,
        color = MatuleTheme.colors.black,
    )
    Spacer(Modifier.height(MatuleDimens.l))
    Text(subtitle, style = MatuleTheme.typography.textRegular, color = MatuleTheme.colors.black)
    Spacer(Modifier.height(MatuleDimens.xxl + MatuleDimens.l))
}

@Composable
private fun ColumnScope.Fields(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(MatuleDimens.l), content = content)

/** «Вход и регистрация». */
@Composable
fun LoginScreen(onRegister: () -> Unit, onSignedIn: () -> Unit) {
    val vm = matuleViewModel { LoginViewModel(it.authRepository, it.validateEmail, it.messages) }
    val state by vm.state.collectAsStateWithLifecycle()
    ScrollScreen {
        AuthTitle("Добро пожаловать!", "Войдите, чтобы пользоваться функциями приложения")
        if (BuildConfig.DEMO) {
            Text(
                "Демо-режим без сервера\n${DemoRemoteDataSource.DEMO_EMAIL} / ${DemoRemoteDataSource.DEMO_PASSWORD}",
                style = MatuleTheme.typography.captionRegular,
                color = MatuleTheme.colors.accent,
                modifier = Modifier.padding(bottom = MatuleDimens.l),
            )
        }
        Fields {
            MatuleInput(
                state.email, vm::onEmail,
                label = "Вход по E-mail",
                placeholder = "example@mail.com",
                error = state.emailError,
                keyboardType = KeyboardType.Email,
            )
            MatuleInput(state.password, vm::onPassword, label = "Пароль", placeholder = "Введите пароль", isPassword = true)
        }
        Spacer(Modifier.height(MatuleDimens.xxl))
        MatuleButton("Далее", { vm.submit(onSignedIn) }, Modifier.fillMaxWidth(), enabled = state.canSubmit)
        Spacer(Modifier.height(MatuleDimens.m))
        TextLink("Зарегистрироваться", onRegister, Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(MatuleDimens.xxl))
        Spacer(Modifier.weight(1f))
        Text(
            "Или войдите с помощью",
            style = MatuleTheme.typography.captionRegular,
            color = MatuleTheme.colors.description,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(MatuleDimens.l))
        Column(Modifier.navigationBarsPadding().padding(bottom = MatuleDimens.l), verticalArrangement = Arrangement.spacedBy(MatuleDimens.m)) {
            LoginButton("Войти с VK", "VK", Color(0xFF0077FF), { vm.socialUnavailable("VK") })
            LoginButton("Войти с Yandex", "Я", Color(0xFFFC3F1D), { vm.socialUnavailable("Yandex") })
        }
    }
}

private val genderOptions = Gender.entries.map { SelectOption(it.apiValue, it.title, if (it == Gender.Male) "👨" else "👩") }

/** «Создание профиля»: все поля обязательны, состояние сохраняется после перезапуска. */
@Composable
fun CreateProfileScreen(onBack: () -> Unit, onNext: () -> Unit) {
    val vm = matuleViewModel { CreateProfileViewModel(it.settingsRepository, it.validateEmail, it.messages) }
    val draft by vm.draft.collectAsStateWithLifecycle()
    val emailError by vm.emailError.collectAsStateWithLifecycle()
    androidx.activity.compose.BackHandler(onBack = onBack)
    ScrollScreen {
        Spacer(Modifier.height(MatuleDimens.xxl))
        Text("Создание Профиля", style = MatuleTheme.typography.title1ExtraBold, color = MatuleTheme.colors.black)
        Spacer(Modifier.height(MatuleDimens.m))
        Text(
            "Без профиля вы не сможете создавать проекты.\nВ профиле будут храниться результаты проектов и ваши описания.",
            style = MatuleTheme.typography.captionRegular,
            color = MatuleTheme.colors.description,
        )
        Spacer(Modifier.height(MatuleDimens.xxl))
        Fields {
            MatuleInput(draft.firstname, vm::onFirstname, placeholder = "Имя")
            MatuleInput(draft.patronymic, vm::onPatronymic, placeholder = "Отчество")
            MatuleInput(draft.lastname, vm::onLastname, placeholder = "Фамилия")
            DateField(draft.birthday, vm::onBirthday, placeholder = "Дата рождения", format = Formatters::longDate)
            MatuleSelect(
                genderOptions,
                genderOptions.firstOrNull { it.id == draft.gender?.apiValue },
                { option -> Gender.fromApi(option.id)?.let(vm::onGender) },
                placeholder = "Пол",
            )
            MatuleInput(draft.email, vm::onEmail, placeholder = "Почта", error = emailError, keyboardType = KeyboardType.Email)
        }
        Spacer(Modifier.height(MatuleDimens.xxl))
        Spacer(Modifier.weight(1f))
        val complete = with(vm) { draft.isComplete }
        MatuleButton(
            "Далее",
            { vm.next(onNext) },
            Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = MatuleDimens.l),
            enabled = complete,
        )
    }
}

/** «Создание пароля» с требованиями к надёжности. */
@Composable
fun CreatePasswordScreen(onBack: () -> Unit, onRegistered: () -> Unit) {
    val vm = matuleViewModel {
        CreatePasswordViewModel(it.settingsRepository, it.validatePassword, it.register, it.messages)
    }
    val state by vm.state.collectAsStateWithLifecycle()
    androidx.activity.compose.BackHandler(onBack = onBack)
    ScrollScreen {
        AuthTitle("Создание пароля", "Введите новый пароль")
        Fields {
            MatuleInput(state.password, vm::onPassword, label = "Новый Пароль", placeholder = "Введите пароль", isPassword = true, error = state.passwordError)
            MatuleInput(state.repeat, vm::onRepeat, label = "Повторите пароль", placeholder = "Повторите пароль", isPassword = true, error = state.repeatError)
        }
        Spacer(Modifier.height(MatuleDimens.xxl))
        MatuleButton("Сохранить", { vm.save(onRegistered) }, Modifier.fillMaxWidth(), enabled = state.canSubmit)
    }
}
