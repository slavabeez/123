package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * Поле ввода «Инпут» со всеми состояниями макета:
 * пустое, заполненное, в фокусе, с ошибкой, неактивное, пароль.
 *
 * @param value текущий текст.
 * @param onValueChange вызывается при изменении текста.
 * @param modifier модификатор компоновки.
 * @param label подпись над полем; `null` — без подписи.
 * @param placeholder текст-подсказка в пустом поле.
 * @param error текст ошибки под полем; не `null` — поле подсвечивается красным.
 * @param enabled можно ли редактировать поле.
 * @param isPassword скрывать ли ввод; добавляет кнопку-глаз для показа пароля.
 * @param keyboardType тип клавиатуры.
 * @param keyboardActions действия клавиатуры (например, «Далее»).
 * @param visualTransformation преобразование отображения (маски дат и т.п.);
 *   для пароля задаётся автоматически.
 */
@Composable
fun MatuleInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    error: String? = null,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val colors = MatuleTheme.colors
    val typography = MatuleTheme.typography

    val background = if (error != null) colors.error.copy(alpha = 0.1f) else colors.inputBackground
    val stroke = when {
        error != null -> colors.error
        focused -> colors.accent
        else -> colors.inputStroke
    }
    val transformation = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation('*')
        isPassword -> VisualTransformation.None
        else -> visualTransformation
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(MatuleDimens.s)) {
        if (label != null) {
            Text(label, style = typography.captionRegular, color = colors.description)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = typography.textRegular.copy(color = if (enabled) colors.black else colors.placeholder),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            ),
            keyboardActions = keyboardActions,
            visualTransformation = transformation,
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MatuleDimens.controlHeight)
                        .background(background, RoundedCornerShape(MatuleDimens.radius))
                        .border(1.dp, stroke, RoundedCornerShape(MatuleDimens.radius))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(placeholder, style = typography.textRegular, color = colors.placeholder)
                        }
                        inner()
                    }
                    if (isPassword) {
                        MatuleIcon(
                            icon = if (passwordVisible) MatuleIcons.Eye else MatuleIcons.EyeOff,
                            tint = colors.black,
                            modifier = Modifier
                                .padding(start = MatuleDimens.s)
                                .clickable { passwordVisible = !passwordVisible },
                        )
                    }
                }
            },
        )
        if (error != null) {
            Text(error, style = typography.caption2Regular, color = colors.error)
        }
    }
}
