package ru.matule.uikit.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** Вариант хэдера: крупный заголовок под кнопками или компактный по центру. */
enum class HeaderStyle { Large, Compact }

/**
 * Компонент «Хэдер»: кнопка «назад», заголовок и необязательное действие справа.
 *
 * @param title заголовок экрана.
 * @param modifier модификатор компоновки.
 * @param style крупный (заголовок под кнопками) или компактный (в одну строку).
 * @param onBack действие «назад»; `null` — кнопка скрыта.
 * @param actionIcon иконка действия справа; `null` — без действия.
 * @param onAction действие справа.
 */
@Composable
fun MatuleHeader(
    title: String,
    modifier: Modifier = Modifier,
    style: HeaderStyle = HeaderStyle.Large,
    onBack: (() -> Unit)? = null,
    actionIcon: MatuleIcons? = null,
    onAction: () -> Unit = {},
) {
    val colors = MatuleTheme.colors
    val typography = MatuleTheme.typography
    val topRow: @Composable (center: @Composable () -> Unit) -> Unit = { center ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp)) { if (onBack != null) IconBubble(MatuleIcons.Back, onBack) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { center() }
            Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                if (actionIcon != null) {
                    MatuleIcon(
                        actionIcon,
                        tint = colors.inputIcon,
                        modifier = Modifier.clickable(onClick = onAction).padding(4.dp),
                    )
                }
            }
        }
    }
    Column(modifier.fillMaxWidth().padding(horizontal = MatuleDimens.screenPadding, vertical = MatuleDimens.l)) {
        when (style) {
            HeaderStyle.Compact -> topRow { Text(title, style = typography.title2Semibold, color = colors.black) }
            HeaderStyle.Large -> {
                topRow {}
                Spacer(Modifier.height(MatuleDimens.xl))
                Text(title, style = typography.title1ExtraBold, color = colors.black)
            }
        }
    }
}
