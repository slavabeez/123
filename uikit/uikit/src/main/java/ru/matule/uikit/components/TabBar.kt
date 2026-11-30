package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleTheme

/**
 * Вкладка нижней панели.
 *
 * @property id идентификатор вкладки (обычно маршрут навигации).
 * @property title подпись.
 * @property icon иконка.
 */
data class TabItem(val id: String, val title: String, val icon: MatuleIcons)

/**
 * Компонент «TabBar»: нижняя панель навигации с иконками и подписями.
 *
 * @param items вкладки.
 * @param selectedId идентификатор активной вкладки.
 * @param onSelect вызывается при нажатии на вкладку.
 * @param modifier модификатор компоновки.
 */
@Composable
fun MatuleTabBar(
    items: List<TabItem>,
    selectedId: String,
    onSelect: (TabItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MatuleTheme.colors
    Column(modifier.fillMaxWidth().background(colors.white).navigationBarsPadding()) {
        HorizontalDivider(color = colors.cardStroke)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            items.forEach { item ->
                val active = item.id == selectedId
                val tint = if (active) colors.accent else colors.inputIcon
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(item) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MatuleIcon(item.icon, size = 28.dp, tint = tint)
                    Text(item.title, style = MatuleTheme.typography.caption2Regular, color = tint)
                }
            }
        }
    }
}
