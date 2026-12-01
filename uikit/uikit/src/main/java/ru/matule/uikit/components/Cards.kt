package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * «Card background»: белая подложка с тенью, общая для всех карточек.
 *
 * @param modifier модификатор компоновки.
 * @param onClick действие по нажатию; `null` — карточка не кликабельна.
 * @param content содержимое карточки.
 */
@Composable
fun MatuleCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(MatuleDimens.cardRadius)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, ambientColor = Color(0x14E4E8F5), spotColor = Color(0x29E4E8F5))
            .clip(shape)
            .background(MatuleTheme.colors.white)
            .border(1.dp, MatuleTheme.colors.cardStroke, shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(MatuleDimens.l),
        content = content,
    )
}

/**
 * Карточка товара «Primary»: название, тип, цена и кнопка «Добавить» / «Убрать».
 *
 * @param title название товара.
 * @param type тип товара (например, «Мужская одежда»).
 * @param price цена в виде строки, например «300 ₽».
 * @param inCart лежит ли товар в корзине: меняет кнопку на «Убрать».
 * @param onToggleCart добавление или удаление из корзины.
 * @param modifier модификатор компоновки.
 * @param onClick открытие описания товара.
 */
@Composable
fun ProductCard(
    title: String,
    type: String,
    price: String,
    inCart: Boolean,
    onToggleCart: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val typography = MatuleTheme.typography
    MatuleCard(modifier, onClick) {
        Text(title, style = typography.headlineMedium, color = MatuleTheme.colors.black)
        Spacer(Modifier.height(MatuleDimens.l))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MatuleDimens.xs)) {
                Text(type, style = typography.captionRegular, color = MatuleTheme.colors.description)
                Text(price, style = typography.title3Semibold, color = MatuleTheme.colors.black)
            }
            MatuleButton(
                text = if (inCart) "Убрать" else "Добавить",
                onClick = onToggleCart,
                style = if (inCart) ButtonStyle.Secondary else ButtonStyle.Primary,
                size = ButtonSize.Small,
            )
        }
    }
}

/**
 * Карточка корзины «Cart»: название, цена, количество со счётчиком и крестик удаления.
 *
 * @param title название товара.
 * @param price цена в виде строки.
 * @param count количество.
 * @param onCountChange новое количество (не меньше 1).
 * @param onRemove удаление позиции.
 * @param modifier модификатор компоновки.
 */
@Composable
fun CartCard(
    title: String,
    price: String,
    count: Int,
    onCountChange: (Int) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = MatuleTheme.typography
    MatuleCard(modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Text(title, style = typography.headlineMedium, color = MatuleTheme.colors.black, modifier = Modifier.weight(1f))
            MatuleIcon(
                MatuleIcons.Close,
                tint = MatuleTheme.colors.description,
                modifier = Modifier.padding(start = MatuleDimens.s).clickable(onClick = onRemove),
            )
        }
        Spacer(Modifier.height(MatuleDimens.xxl))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(price, style = typography.title3Medium, color = MatuleTheme.colors.black, modifier = Modifier.weight(1f))
            Text("$count штук", style = typography.textRegular, color = MatuleTheme.colors.black)
            Spacer(Modifier.padding(horizontal = MatuleDimens.m))
            MatuleCounter(count = count, onCountChange = onCountChange)
        }
    }
}

/**
 * Карточка проекта «Project»: название, сколько прошло времени и кнопка «Открыть».
 *
 * @param title название проекта.
 * @param subtitle подпись, например «Прошло 2 дня».
 * @param onOpen открытие проекта.
 * @param modifier модификатор компоновки.
 */
@Composable
fun ProjectCard(title: String, subtitle: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val typography = MatuleTheme.typography
    MatuleCard(modifier) {
        Text(title, style = typography.headlineMedium, color = MatuleTheme.colors.black)
        Spacer(Modifier.height(MatuleDimens.xl))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(subtitle, style = typography.captionSemibold, color = MatuleTheme.colors.placeholder, modifier = Modifier.weight(1f))
            MatuleButton("Открыть", onOpen, size = ButtonSize.Small)
        }
    }
}
