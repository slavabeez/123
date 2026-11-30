package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * Индикатор введённых цифр PIN-кода: заполненные и пустые кружки.
 *
 * @param filled сколько цифр введено.
 * @param length длина кода.
 * @param isError подсветить ли индикатор цветом ошибки.
 * @param modifier модификатор компоновки.
 */
@Composable
fun PinIndicator(filled: Int, length: Int, modifier: Modifier = Modifier, isError: Boolean = false) {
    val colors = MatuleTheme.colors
    val color = if (isError) colors.error else colors.accent
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(MatuleDimens.m)) {
        repeat(length) { i ->
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (i < filled) color else colors.white)
                    .border(1.dp, color, CircleShape),
            )
        }
    }
}

/**
 * Цифровая клавиатура для ввода PIN-кода (экраны «Вход» и «Создайте пароль»).
 *
 * @param onDigit нажатие цифры.
 * @param onBackspace удаление последней цифры.
 * @param modifier модификатор компоновки.
 * @param bottomLeft необязательная кнопка слева от нуля (например, биометрия).
 */
@Composable
fun PinPad(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    bottomLeft: (@Composable () -> Unit)? = null,
) {
    val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MatuleDimens.l), horizontalAlignment = Alignment.CenterHorizontally) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(MatuleDimens.xl)) { row.forEach { PinKey(it, onDigit) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(MatuleDimens.xl), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) { bottomLeft?.invoke() }
            PinKey(0, onDigit)
            Box(
                Modifier.size(80.dp).clip(CircleShape).clickable(onClick = onBackspace),
                contentAlignment = Alignment.Center,
            ) { MatuleIcon(MatuleIcons.Backspace, size = 28.dp) }
        }
    }
}

@Composable
private fun PinKey(digit: Int, onDigit: (Int) -> Unit) {
    Box(
        Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(MatuleTheme.colors.inputBackground)
            .clickable { onDigit(digit) },
        contentAlignment = Alignment.Center,
    ) {
        Text(digit.toString(), style = MatuleTheme.typography.title1Semibold, color = MatuleTheme.colors.black)
    }
}
