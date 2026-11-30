package ru.matule.uikit.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleTheme

/**
 * Переключатель «Toggle» из раздела «Контролы».
 *
 * @param checked включён ли переключатель.
 * @param onCheckedChange вызывается с новым значением при нажатии.
 * @param modifier модификатор компоновки.
 */
@Composable
fun MatuleToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = MatuleTheme.colors
    val track by animateColorAsState(if (checked) colors.accent else colors.inputStroke, label = "track")
    val thumbOffset by animateDpAsState(if (checked) 22.dp else 2.dp, label = "thumb")
    Box(
        modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(track)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(28.dp)
                .shadow(2.dp, CircleShape)
                .background(colors.white, CircleShape),
        )
    }
}

/**
 * Счётчик «Counter»: кнопки «−» и «+» в общей серой плашке.
 *
 * @param count текущее значение.
 * @param onCountChange новое значение.
 * @param modifier модификатор компоновки.
 * @param min минимальное значение; на нём «−» становится неактивной.
 */
@Composable
fun MatuleCounter(count: Int, onCountChange: (Int) -> Unit, modifier: Modifier = Modifier, min: Int = 1) {
    val colors = MatuleTheme.colors
    Row(
        modifier
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.inputBackground),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val canDecrease = count > min
        Box(
            Modifier.width(32.dp).clickable(enabled = canDecrease) { onCountChange(count - 1) },
            contentAlignment = Alignment.Center,
        ) { MatuleIcon(MatuleIcons.Minus, size = 18.dp, tint = if (canDecrease) colors.description else colors.inputIcon) }
        VerticalDivider(Modifier.padding(vertical = 8.dp), color = colors.inputStroke)
        Box(
            Modifier.width(32.dp).clickable { onCountChange(count + 1) },
            contentAlignment = Alignment.Center,
        ) { MatuleIcon(MatuleIcons.Plus, size = 18.dp, tint = colors.description) }
    }
}
