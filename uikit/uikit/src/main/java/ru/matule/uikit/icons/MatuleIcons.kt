package ru.matule.uikit.icons

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import ru.matule.uikit.R
import ru.matule.uikit.theme.MatuleTheme

/** Шрифт, собранный из иконок макета (см. uikit/tools/build_icon_font.py). */
val MatuleIconFont = FontFamily(Font(R.font.matule_icons))

/**
 * Иконка из шрифта MatuleIcons.
 *
 * @property glyph символ шрифта (Private Use Area, начиная с U+E000).
 */
enum class MatuleIcons(val glyph: Char) {
    Back('\uE000'),
    Forward('\uE001'),
    ChevronDown('\uE002'),
    Close('\uE003'),
    Search('\uE004'),
    Plus('\uE005'),
    Minus('\uE006'),
    Trash('\uE007'),
    Eye('\uE008'),
    EyeOff('\uE009'),
    Cart('\uE00A'),
    Home('\uE00B'),
    Catalog('\uE00C'),
    Projects('\uE00D'),
    Profile('\uE00E'),
    Filter('\uE00F'),
    Backspace('\uE010'),
    Check('\uE011'),
    Camera('\uE012'),
    Fingerprint('\uE013'),
    Gallery('\uE014'),
}

/**
 * Отрисовка иконки из иконочного шрифта.
 *
 * Размер задаётся в dp (а не sp), чтобы иконки не увеличивались
 * при масштабировании системного шрифта.
 *
 * @param icon какую иконку показать.
 * @param modifier модификатор компоновки.
 * @param size размер иконки.
 * @param tint цвет иконки; по умолчанию основной цвет текста.
 */
@Composable
fun MatuleIcon(
    icon: MatuleIcons,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = MatuleTheme.colors.black,
) {
    val fontSize = with(LocalDensity.current) { size.toSp() }
    BasicText(
        text = icon.glyph.toString(),
        modifier = modifier,
        style = TextStyle(fontFamily = MatuleIconFont, fontSize = fontSize, lineHeight = fontSize, color = tint),
    )
}
