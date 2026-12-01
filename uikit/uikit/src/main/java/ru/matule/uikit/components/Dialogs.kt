package ru.matule.uikit.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** Тип уведомления [MatuleSnackbar]: ошибка или успех. */
enum class SnackbarType { Error, Success }

/**
 * Данные уведомления.
 *
 * @property title заголовок, например «Произошла ошибка».
 * @property message текст уведомления.
 * @property type тип: ошибка или успех.
 */
data class SnackbarData(val title: String, val message: String, val type: SnackbarType = SnackbarType.Error)

/**
 * «SnackBar»: всплывающее уведомление сверху экрана с кнопкой закрытия.
 * По нажатию на крестик уведомление принудительно закрывается.
 *
 * @param data что показать; `null` — уведомление скрыто.
 * @param onDismiss закрытие уведомления.
 * @param modifier модификатор компоновки.
 */
@Composable
fun MatuleSnackbar(data: SnackbarData?, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MatuleTheme.colors
    AnimatedVisibility(
        visible = data != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier,
    ) {
        val shown = data ?: return@AnimatedVisibility
        val shape = RoundedCornerShape(MatuleDimens.cardRadius)
        Row(
            Modifier
                .statusBarsPadding()
                .padding(MatuleDimens.screenPadding)
                .fillMaxWidth()
                .shadow(16.dp, shape)
                .background(colors.white, shape)
                .padding(MatuleDimens.l),
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    shown.title,
                    style = MatuleTheme.typography.headlineMedium,
                    color = if (shown.type == SnackbarType.Error) colors.error else colors.success,
                )
                Text(shown.message, style = MatuleTheme.typography.textRegular, color = colors.black)
            }
            MatuleIcon(
                MatuleIcons.Close,
                size = 18.dp,
                tint = colors.description,
                modifier = Modifier.clickable(onClick = onDismiss).padding(start = MatuleDimens.s),
            )
        }
    }
}

/**
 * «Modal»: модальное окно поверх затемнённого фона с заголовком и крестиком.
 *
 * @param title заголовок окна.
 * @param onDismiss закрытие окна.
 * @param content содержимое окна.
 */
@Composable
fun MatuleModal(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = MatuleTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.white, RoundedCornerShape(MatuleDimens.cardRadius))
                .padding(MatuleDimens.l),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(title, style = MatuleTheme.typography.headlineMedium, color = colors.black, modifier = Modifier.weight(1f))
                MatuleIcon(MatuleIcons.Close, size = 18.dp, tint = colors.description, modifier = Modifier.clickable(onClick = onDismiss))
            }
            Spacer(Modifier.height(MatuleDimens.m))
            content()
        }
    }
}
