package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * Баннер блока «Акции и новости».
 *
 * @param title заголовок акции (может быть в несколько строк).
 * @param price цена в виде строки, например «4000 ₽».
 * @param colors градиент фона.
 * @param modifier модификатор компоновки.
 * @param image необязательная картинка справа (например, AsyncImage из приложения).
 */
@Composable
fun PromoBanner(
    title: String,
    price: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    image: (@Composable () -> Unit)? = null,
) {
    val white = MatuleTheme.colors.white
    Box(
        modifier
            .size(width = 270.dp, height = 152.dp)
            .clip(RoundedCornerShape(MatuleDimens.cardRadius))
            .background(Brush.linearGradient(colors)),
    ) {
        Column(Modifier.padding(MatuleDimens.l).fillMaxHeight()) {
            Text(title, style = MatuleTheme.typography.title2ExtraBold, color = white, modifier = Modifier.weight(1f))
            Text(price, style = MatuleTheme.typography.title2ExtraBold, color = white)
        }
        if (image != null) Box(Modifier.align(Alignment.CenterEnd).padding(end = MatuleDimens.l)) { image() }
    }
}
