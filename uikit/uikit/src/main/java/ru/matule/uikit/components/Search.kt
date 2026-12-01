package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * Компонент «Поиск»: поле с лупой и кнопкой очистки.
 *
 * @param query текущий запрос.
 * @param onQueryChange вызывается при вводе.
 * @param modifier модификатор компоновки.
 * @param placeholder подсказка в пустом поле.
 * @param onSearch вызывается по кнопке «Найти» на клавиатуре.
 */
@Composable
fun MatuleSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Искать описания",
    onSearch: (String) -> Unit = {},
) {
    val colors = MatuleTheme.colors
    val typography = MatuleTheme.typography
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = typography.textRegular.copy(color = colors.black),
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(MatuleDimens.controlHeight)
                    .background(colors.inputBackground, RoundedCornerShape(MatuleDimens.radius))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MatuleIcon(MatuleIcons.Search, tint = colors.description)
                Spacer(Modifier.width(MatuleDimens.s))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(placeholder, style = typography.textRegular, color = colors.placeholder)
                    inner()
                }
                if (query.isNotEmpty() || focused) {
                    MatuleIcon(
                        MatuleIcons.Close,
                        tint = colors.description,
                        modifier = Modifier
                            .padding(start = MatuleDimens.s)
                            .clickable { onQueryChange("") },
                    )
                }
            }
        },
    )
}
