package ru.matule.uikit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Палитра Matule из макета (раздел «Цвета» UI Kit).
 *
 * @property accent основной акцентный цвет: кнопки, активные вкладки, ссылки.
 * @property accentInactive акцент в неактивном состоянии (заблокированная кнопка).
 * @property black основной цвет текста.
 * @property white фон экранов и карточек.
 * @property error цвет ошибок и деструктивных действий.
 * @property success цвет успешных уведомлений.
 * @property inputBackground фон полей ввода.
 * @property inputStroke обводка полей ввода и карточек.
 * @property inputIcon цвет иконок внутри полей ввода и неактивных вкладок.
 * @property placeholder цвет плейсхолдеров.
 * @property description вторичный текст: подписи, описания.
 * @property cardStroke обводка карточек.
 * @property overlay затемнение фона под модальными окнами.
 */
@Immutable
data class MatuleColors(
    val accent: Color = Color(0xFF2074F2),
    val accentInactive: Color = Color(0xFFC5D2FF),
    val black: Color = Color(0xFF2D2C2C),
    val white: Color = Color(0xFFFFFFFF),
    val error: Color = Color(0xFFFF4646),
    val success: Color = Color(0xFF00B412),
    val inputBackground: Color = Color(0xFFF7F7FA),
    val inputStroke: Color = Color(0xFFE6E6E6),
    val inputIcon: Color = Color(0xFFBFC7D1),
    val placeholder: Color = Color(0xFF98989A),
    val description: Color = Color(0xFF8787A1),
    val cardStroke: Color = Color(0xFFF2F2F2),
    val overlay: Color = Color(0x99000000),
)

/** Текущая палитра; задаётся в [MatuleTheme]. */
val LocalMatuleColors = staticCompositionLocalOf { MatuleColors() }
