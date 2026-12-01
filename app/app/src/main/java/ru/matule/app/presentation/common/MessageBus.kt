package ru.matule.app.presentation.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.matule.uikit.components.SnackbarData
import ru.matule.uikit.components.SnackbarType

/**
 * Общая шина уведомлений: экраны отправляют сюда ошибки сервера/сети и сообщения об успехе,
 * корневой экран показывает их в [ru.matule.uikit.components.MatuleSnackbar].
 */
class MessageBus {
    private val current = MutableStateFlow<SnackbarData?>(null)
    val message: StateFlow<SnackbarData?> = current.asStateFlow()

    fun error(text: String) {
        current.value = SnackbarData("Произошла ошибка", text, SnackbarType.Error)
    }

    fun success(title: String, text: String) {
        current.value = SnackbarData(title, text, SnackbarType.Success)
    }

    fun dismiss() {
        current.value = null
    }
}
