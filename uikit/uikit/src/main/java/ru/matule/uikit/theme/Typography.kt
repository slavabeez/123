package ru.matule.uikit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private fun style(size: TextUnit, line: TextUnit, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.Default,
    fontSize = size,
    lineHeight = line,
    fontWeight = weight,
)

/**
 * Типографика Matule из макета (раздел «Типографика» UI Kit).
 *
 * Размеры заданы в sp, поэтому текст масштабируется вместе с системной
 * настройкой размера шрифта.
 */
@Immutable
data class MatuleTypography(
    val title1Semibold: TextStyle = style(24.sp, 28.sp, FontWeight.SemiBold),
    val title1ExtraBold: TextStyle = style(24.sp, 28.sp, FontWeight.ExtraBold),
    val title2Regular: TextStyle = style(20.sp, 28.sp, FontWeight.Normal),
    val title2Semibold: TextStyle = style(20.sp, 28.sp, FontWeight.SemiBold),
    val title2ExtraBold: TextStyle = style(20.sp, 28.sp, FontWeight.ExtraBold),
    val title3Regular: TextStyle = style(17.sp, 24.sp, FontWeight.Normal),
    val title3Medium: TextStyle = style(17.sp, 24.sp, FontWeight.Medium),
    val title3Semibold: TextStyle = style(17.sp, 24.sp, FontWeight.SemiBold),
    val headlineRegular: TextStyle = style(16.sp, 20.sp, FontWeight.Normal),
    val headlineMedium: TextStyle = style(16.sp, 20.sp, FontWeight.Medium),
    val textRegular: TextStyle = style(15.sp, 20.sp, FontWeight.Normal),
    val textMedium: TextStyle = style(15.sp, 20.sp, FontWeight.Medium),
    val captionRegular: TextStyle = style(14.sp, 20.sp, FontWeight.Normal),
    val captionSemibold: TextStyle = style(14.sp, 20.sp, FontWeight.SemiBold),
    val caption2Regular: TextStyle = style(12.sp, 16.sp, FontWeight.Normal),
    val caption2Bold: TextStyle = style(12.sp, 16.sp, FontWeight.Bold),
)

/** Текущая типографика; задаётся в [MatuleTheme]. */
val LocalMatuleTypography = staticCompositionLocalOf { MatuleTypography() }
