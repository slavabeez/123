package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** Стиль кнопки из макета (раздел «Кнопки»). */
enum class ButtonStyle {
    /** Залитая акцентным цветом. */
    Primary,
    /** Белая с акцентной обводкой. */
    Secondary,
    /** Серая, для второстепенных действий. */
    Tertiary,
}

/** Размер кнопки: Big — во всю ширину (48 dp), Small — компактная (32 dp). */
enum class ButtonSize(internal val height: Dp, internal val horizontalPadding: Dp) {
    Big(MatuleDimens.controlHeight, 16.dp),
    Small(32.dp, 12.dp),
}

/**
 * Кнопка Matule во всех состояниях макета.
 *
 * Если [enabled] = false, кнопка рисуется цветом «Accent inactive» и не реагирует на нажатия.
 *
 * @param text надпись.
 * @param onClick действие по нажатию.
 * @param modifier модификатор компоновки (для Big обычно `fillMaxWidth()`).
 * @param style стиль: залитая, с обводкой или серая.
 * @param size размер: большая или маленькая.
 * @param enabled активна ли кнопка.
 */
@Composable
fun MatuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    size: ButtonSize = ButtonSize.Big,
    enabled: Boolean = true,
) {
    val colors = MatuleTheme.colors
    val (background, content, stroke) = when {
        !enabled -> Triple(colors.accentInactive, colors.white, Color.Transparent)
        style == ButtonStyle.Primary -> Triple(colors.accent, colors.white, Color.Transparent)
        style == ButtonStyle.Secondary -> Triple(colors.white, colors.accent, colors.accent)
        else -> Triple(colors.inputBackground, colors.black, Color.Transparent)
    }
    val textStyle = if (size == ButtonSize.Big) MatuleTheme.typography.title3Semibold else MatuleTheme.typography.captionSemibold
    ButtonFrame(modifier, size.height, background, stroke, enabled, onClick) {
        Text(
            text,
            style = textStyle,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = size.horizontalPadding),
        )
    }
}

/**
 * Кнопка «В корзину» с иконкой корзины и суммой справа.
 *
 * @param total сумма корзины в виде готовой строки, например «500 ₽».
 * @param onClick переход в корзину.
 * @param modifier модификатор компоновки.
 * @param text надпись слева.
 */
@Composable
fun CartButton(total: String, onClick: () -> Unit, modifier: Modifier = Modifier, text: String = "В корзину") {
    val colors = MatuleTheme.colors
    ButtonFrame(modifier.fillMaxWidth(), 56.dp, colors.accent, Color.Transparent, true, onClick) {
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            MatuleIcon(MatuleIcons.Cart, tint = colors.white)
            Spacer(Modifier.width(MatuleDimens.l))
            Text(text, style = MatuleTheme.typography.title3Semibold, color = colors.white, modifier = Modifier.weight(1f))
            Text(total, style = MatuleTheme.typography.title3Semibold, color = colors.white)
        }
    }
}

/**
 * Кнопка входа через внешний сервис («Войти с VK», «Войти с Yandex»).
 *
 * @param text надпись.
 * @param badge буква-логотип сервиса.
 * @param badgeColor цвет плашки логотипа.
 * @param onClick действие по нажатию.
 * @param modifier модификатор компоновки.
 */
@Composable
fun LoginButton(
    text: String,
    badge: String,
    badgeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MatuleTheme.colors
    ButtonFrame(modifier.fillMaxWidth(), 60.dp, colors.white, colors.inputStroke, true, onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MatuleDimens.l)) {
            Box(
                Modifier.size(24.dp).background(badgeColor, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) { Text(badge, style = MatuleTheme.typography.caption2Bold, color = colors.white) }
            Text(text, style = MatuleTheme.typography.headlineMedium, color = colors.black)
        }
    }
}

/**
 * Чипс категории («Популярные», «Женщинам»…).
 *
 * @param text название категории.
 * @param selected выбран ли чипс.
 * @param onClick действие по нажатию.
 * @param modifier модификатор компоновки.
 */
@Composable
fun MatuleChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MatuleTheme.colors
    ButtonFrame(
        modifier,
        height = 48.dp,
        background = if (selected) colors.accent else colors.inputBackground,
        stroke = Color.Transparent,
        enabled = true,
        onClick = onClick,
    ) {
        Text(
            text,
            style = MatuleTheme.typography.textMedium,
            color = if (selected) colors.white else colors.description,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}

/**
 * Круглая кнопка-иконка («Bubble» из макета): «назад», «фильтр» и т.п.
 *
 * @param icon иконка.
 * @param onClick действие по нажатию.
 * @param modifier модификатор компоновки.
 * @param tint цвет иконки.
 */
@Composable
fun IconBubble(
    icon: MatuleIcons,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MatuleTheme.colors.description,
) {
    Box(
        modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MatuleTheme.colors.inputBackground)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { MatuleIcon(icon, size = 18.dp, tint = tint) }
}

/**
 * Текстовая кнопка-ссылка («Зарегистрироваться», «Выход»).
 *
 * @param text надпись.
 * @param onClick действие по нажатию.
 * @param modifier модификатор компоновки.
 * @param color цвет текста; по умолчанию акцентный.
 * @param style стиль текста.
 */
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MatuleTheme.colors.accent,
    style: TextStyle = MatuleTheme.typography.textRegular,
) {
    Text(text, style = style, color = color, modifier = modifier.clip(RoundedCornerShape(4.dp)).clickable(onClick = onClick).padding(4.dp))
}

/** Общая «рамка» всех кнопок: форма, фон, обводка, обработка нажатия (DRY). */
@Composable
private fun ButtonFrame(
    modifier: Modifier,
    height: Dp,
    background: Color,
    stroke: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(MatuleDimens.radius)
    Box(
        modifier
            .height(height)
            .clip(shape)
            .background(background)
            .border(1.dp, stroke, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
