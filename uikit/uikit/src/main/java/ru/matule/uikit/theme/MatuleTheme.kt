package ru.matule.uikit.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Тема Matule: предоставляет палитру и типографику всем компонентам библиотеки.
 *
 * @param colors палитра; по умолчанию цвета из макета.
 * @param typography типографика; по умолчанию стили из макета.
 * @param content содержимое, к которому применяется тема.
 */
@Composable
fun MatuleTheme(
    colors: MatuleColors = MatuleColors(),
    typography: MatuleTypography = MatuleTypography(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMatuleColors provides colors,
        LocalMatuleTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = colors.accent,
                background = colors.white,
                surface = colors.white,
                error = colors.error,
                onBackground = colors.black,
                onSurface = colors.black,
            ),
            content = content,
        )
    }
}

/** Короткий доступ к значениям темы: `MatuleTheme.colors`, `MatuleTheme.typography`. */
object MatuleTheme {
    val colors: MatuleColors
        @Composable @ReadOnlyComposable get() = LocalMatuleColors.current
    val typography: MatuleTypography
        @Composable @ReadOnlyComposable get() = LocalMatuleTypography.current
}
