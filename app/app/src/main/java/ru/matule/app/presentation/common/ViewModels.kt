package ru.matule.app.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import ru.matule.app.AppContainer
import ru.matule.app.MatuleApp
import ru.matule.app.domain.model.Outcome

/** Получение ViewModel с зависимостями из [AppContainer]. */
@Composable
inline fun <reified VM : ViewModel> matuleViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val container = (LocalContext.current.applicationContext as MatuleApp).container
    return viewModel(key = key, factory = viewModelFactory { initializer { create(container) } })
}

/** Базовая ViewModel: ошибки операций отправляются в общую шину уведомлений. */
abstract class BaseViewModel(protected val messages: MessageBus) : ViewModel() {

    /** Запускает корутину во viewModelScope. */
    protected fun launch(block: suspend () -> Unit): Job = viewModelScope.launch { block() }

    /** Показывает ошибку, если результат неуспешный; возвращает данные или `null`. */
    protected fun <T> Outcome<T>.dataOrReport(): T? = when (this) {
        is Outcome.Success -> data
        is Outcome.Error -> {
            messages.error(message)
            null
        }
    }
}
