package ru.matule.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * Вариант выбора для [MatuleSelect].
 *
 * @property id стабильный идентификатор варианта (хранится и отправляется на сервер).
 * @property title отображаемый текст.
 * @property emoji смайлик перед текстом; `null` — без смайлика.
 */
data class SelectOption(val id: String, val title: String, val emoji: String? = null)

/**
 * Компонент «Селект»: поле со стрелкой, по нажатию открывает [MatuleBottomSheet]
 * со списком вариантов.
 *
 * @param options доступные варианты.
 * @param selected выбранный вариант; `null` — показывается [placeholder].
 * @param onSelect вызывается при выборе варианта.
 * @param modifier модификатор компоновки.
 * @param label подпись над полем.
 * @param placeholder текст, когда ничего не выбрано.
 * @param sheetTitle заголовок шторки со списком; по умолчанию [label] или [placeholder].
 * @param error текст ошибки под полем.
 */
@Composable
fun MatuleSelect(
    options: List<SelectOption>,
    selected: SelectOption?,
    onSelect: (SelectOption) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    sheetTitle: String? = null,
    error: String? = null,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val colors = MatuleTheme.colors
    val typography = MatuleTheme.typography

    Column(modifier, verticalArrangement = Arrangement.spacedBy(MatuleDimens.s)) {
        if (label != null) Text(label, style = typography.captionRegular, color = colors.description)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(MatuleDimens.controlHeight)
                .background(colors.inputBackground, RoundedCornerShape(MatuleDimens.radius))
                .border(1.dp, if (error != null) colors.error else colors.inputStroke, RoundedCornerShape(MatuleDimens.radius))
                .clickable { open = true }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selected?.let { listOfNotNull(it.emoji, it.title).joinToString(" ") } ?: placeholder,
                style = typography.textRegular,
                color = if (selected == null) colors.placeholder else colors.black,
                modifier = Modifier.weight(1f),
            )
            MatuleIcon(MatuleIcons.ChevronDown, tint = colors.description)
        }
        if (error != null) Text(error, style = typography.caption2Regular, color = colors.error)
    }

    if (open) {
        MatuleBottomSheet(onDismiss = { open = false }, title = sheetTitle ?: label ?: placeholder) {
            options.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelect(option)
                            open = false
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MatuleDimens.m),
                ) {
                    if (option.emoji != null) Text(option.emoji, style = typography.title3Regular)
                    Text(option.title, style = typography.headlineRegular, color = colors.black, modifier = Modifier.weight(1f))
                    if (option.id == selected?.id) MatuleIcon(MatuleIcons.Check, tint = colors.accent)
                }
            }
        }
    }
}
