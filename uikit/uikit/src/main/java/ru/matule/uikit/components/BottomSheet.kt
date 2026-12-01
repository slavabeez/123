package ru.matule.uikit.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * «BottomSheet» из макета.
 *
 * Высота подстраивается под содержимое. Если содержимое не помещается,
 * шторка раскрывается на весь экран, а содержимое прокручивается.
 *
 * @param onDismiss вызывается при закрытии (свайп, тап по фону, крестик).
 * @param title заголовок; `null` — без заголовка и крестика.
 * @param content содержимое шторки.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatuleBottomSheet(
    onDismiss: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MatuleTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = colors.white,
        scrimColor = colors.overlay,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MatuleDimens.screenPadding, vertical = MatuleDimens.xl)
                .navigationBarsPadding(),
        ) {
            if (title != null) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        title,
                        style = MatuleTheme.typography.title2Semibold,
                        color = colors.black,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .padding(start = MatuleDimens.s)
                            .clickable(onClick = onDismiss)
                            .padding(MatuleDimens.xs),
                    ) {
                        MatuleIcon(MatuleIcons.Close, tint = colors.inputIcon)
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.padding(top = MatuleDimens.l))
            }
            content()
        }
    }
}
