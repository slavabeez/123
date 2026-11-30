package ru.matule.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.matule.uikit.components.MatuleInput
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Прокручиваемый экран с отступами и подъёмом над клавиатурой.
 * Минимальная высота содержимого равна высоте экрана, поэтому `Modifier.weight`
 * прижимает нижние элементы к низу, а при нехватке места включается прокрутка.
 */
@Composable
fun ScrollScreen(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(MatuleTheme.colors.white)
            .statusBarsPadding()
            .imePadding(),
    ) {
        val minHeight = maxHeight
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minHeight)
                .padding(horizontal = MatuleDimens.screenPadding),
            content = content,
        )
    }
}

/** Индикатор загрузки по центру. */
@Composable
fun Loading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(MatuleDimens.xl), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MatuleTheme.colors.accent)
    }
}

/** Пустое состояние списка. */
@Composable
fun EmptyText(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MatuleTheme.typography.textRegular,
        color = MatuleTheme.colors.description,
        modifier = modifier.fillMaxWidth().padding(vertical = MatuleDimens.xl),
    )
}

/**
 * Поле выбора даты: выглядит как инпут, по нажатию открывает календарь.
 *
 * @param date выбранная дата.
 * @param onDate вызывается с выбранной датой.
 * @param placeholder подсказка в пустом поле.
 * @param format формат отображения даты.
 * @param label подпись над полем.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    date: LocalDate?,
    onDate: (LocalDate) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    format: (LocalDate) -> String = Formatters::shortDate,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        MatuleInput(
            value = date?.let(format).orEmpty(),
            onValueChange = {},
            label = label,
            placeholder = placeholder,
            modifier = Modifier.fillMaxWidth(),
        )
        // Прозрачный слой поверх поля перехватывает нажатие и открывает календарь.
        Box(Modifier.matchParentSize().clickable { open = true })
    }
    if (open) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                    open = false
                }) { Text("Готово") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Отмена") } },
        ) { DatePicker(state) }
    }
}
