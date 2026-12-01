package ru.matule.uikit.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import ru.matule.uikit.components.ButtonSize
import ru.matule.uikit.components.ButtonStyle
import ru.matule.uikit.components.CartButton
import ru.matule.uikit.components.CartCard
import ru.matule.uikit.components.HeaderStyle
import ru.matule.uikit.components.IconBubble
import ru.matule.uikit.components.LoginButton
import ru.matule.uikit.components.MatuleBottomSheet
import ru.matule.uikit.components.MatuleButton
import ru.matule.uikit.components.MatuleCard
import ru.matule.uikit.components.MatuleChip
import ru.matule.uikit.components.MatuleCounter
import ru.matule.uikit.components.MatuleHeader
import ru.matule.uikit.components.MatuleInput
import ru.matule.uikit.components.MatuleModal
import ru.matule.uikit.components.MatuleSearch
import ru.matule.uikit.components.MatuleSelect
import ru.matule.uikit.components.MatuleSnackbar
import ru.matule.uikit.components.MatuleTabBar
import ru.matule.uikit.components.MatuleToggle
import ru.matule.uikit.components.PinIndicator
import ru.matule.uikit.components.PinPad
import ru.matule.uikit.components.ProductCard
import ru.matule.uikit.components.ProjectCard
import ru.matule.uikit.components.PromoBanner
import ru.matule.uikit.components.SelectOption
import ru.matule.uikit.components.SnackbarData
import ru.matule.uikit.components.TabItem
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleTheme

/** Демо-проект UIKit: визуально показывает все компоненты во всех состояниях. */
class SampleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MatuleTheme { Showcase() } }
    }
}

@Composable
private fun Showcase() {
    var snackbar by remember { mutableStateOf<SnackbarData?>(null) }
    Box(Modifier.fillMaxSize().background(MatuleTheme.colors.white)) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            ColorsSection()
            TypographySection()
            IconsSection()
            InputsSection()
            SelectsSection()
            SearchSection()
            ButtonsSection()
            CardsSection()
            HeaderSection()
            ControlsSection()
            ModalsSection(onShowSnackbar = { snackbar = it })
            TabBarSection()
            PinSection()
        }
        MatuleSnackbar(snackbar, onDismiss = { snackbar = null })
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MatuleTheme.typography.title1ExtraBold, color = MatuleTheme.colors.black)
        content()
    }
}

@Composable
private fun Caption(text: String) = Text(text, style = MatuleTheme.typography.caption2Regular, color = MatuleTheme.colors.description)

@Composable
private fun ColorsSection() = Section("Цвета") {
    val c = MatuleTheme.colors
    val colors = listOf(
        "Accent" to c.accent, "Accent inactive" to c.accentInactive, "Black" to c.black, "White" to c.white,
        "Error" to c.error, "Success" to c.success, "Инпут бг" to c.inputBackground, "Инпут строк" to c.inputStroke,
        "Инпут иконки" to c.inputIcon, "Плейсхолдер" to c.placeholder, "Дескрипшн" to c.description, "Кард строк" to c.cardStroke,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        colors.forEach { (name, color) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(40.dp).background(color, CircleShape).then(
                    if (color == c.white) Modifier.background(Color.Transparent) else Modifier,
                ))
                Caption(name)
            }
        }
    }
}

@Composable
private fun TypographySection() = Section("Типографика") {
    val t = MatuleTheme.typography
    listOf<Pair<String, TextStyle>>(
        "Title 1 - Semibold" to t.title1Semibold, "Title 1 - ExtraBold" to t.title1ExtraBold,
        "Title 2 - Regular" to t.title2Regular, "Title 2 - Semibold" to t.title2Semibold, "Title 2 - ExtraBold" to t.title2ExtraBold,
        "Title 3 - Regular" to t.title3Regular, "Title 3 - Medium" to t.title3Medium, "Title 3 - Semibold" to t.title3Semibold,
        "Headline - Regular" to t.headlineRegular, "Headline - Medium" to t.headlineMedium,
        "Text - Regular" to t.textRegular, "Text - Medium" to t.textMedium,
        "Caption - Regular" to t.captionRegular, "Caption - Semibold" to t.captionSemibold,
        "Caption 2 - Regular" to t.caption2Regular, "Caption 2 - Bold" to t.caption2Bold,
    ).forEach { (name, style) -> Text(name, style = style, color = MatuleTheme.colors.black) }
}

@Composable
private fun IconsSection() = Section("Иконки (шрифт)") {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        MatuleIcons.entries.forEach { icon ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MatuleIcon(icon, size = 24.dp)
                Caption(icon.name)
            }
        }
    }
}

@Composable
private fun InputsSection() = Section("Инпуты") {
    var empty by remember { mutableStateOf("") }
    var filled by remember { mutableStateOf("Иван") }
    var password by remember { mutableStateOf("1324534789") }
    Caption("Пустой"); MatuleInput(empty, { empty = it }, placeholder = "Введите имя")
    Caption("Заполненный"); MatuleInput(filled, { filled = it }, placeholder = "Введите имя")
    Caption("С подписью"); MatuleInput(empty, { empty = it }, label = "Имя", placeholder = "Введите имя")
    Caption("Ошибка"); MatuleInput("", {}, label = "Имя", placeholder = "Имя", error = "Введите ваше имя")
    Caption("Неактивный"); MatuleInput("", {}, label = "Имя", placeholder = "Введите имя", enabled = false)
    Caption("Пароль"); MatuleInput(password, { password = it }, label = "Пароль", isPassword = true)
}

private val genders = listOf(SelectOption("male", "Мужской"), SelectOption("female", "Женский"))
private val universities = listOf(
    SelectOption("harvard", "Гарвард Троцкий", "🎓"),
    SelectOption("mit", "Массачусетский", "🏛️"),
    SelectOption("mgu", "МГУ", "📚"),
)

@Composable
private fun SelectsSection() = Section("Селекты") {
    var gender by remember { mutableStateOf<SelectOption?>(null) }
    var gender2 by remember { mutableStateOf<SelectOption?>(genders[0]) }
    var uni by remember { mutableStateOf<SelectOption?>(universities[0]) }
    Caption("Пустой"); MatuleSelect(genders, gender, { gender = it }, placeholder = "Пол")
    Caption("Выбран"); MatuleSelect(genders, gender2, { gender2 = it }, placeholder = "Пол")
    Caption("Со смайликами"); MatuleSelect(universities, uni, { uni = it }, placeholder = "Университет")
    Caption("Ошибка"); MatuleSelect(genders, null, {}, placeholder = "Пол", error = "Выберите пол")
}

@Composable
private fun SearchSection() = Section("Поиск") {
    var q by remember { mutableStateOf("") }
    var q2 by remember { mutableStateOf("Рубашка") }
    MatuleSearch(q, { q = it })
    MatuleSearch(q2, { q2 = it })
}

@Composable
private fun ButtonsSection() = Section("Кнопки") {
    Caption("Big")
    ButtonStyle.entries.forEach { MatuleButton("Подтвердить", {}, Modifier.fillMaxWidth(), style = it) }
    MatuleButton("Подтвердить", {}, Modifier.fillMaxWidth(), enabled = false)
    Caption("Small")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MatuleButton("Добавить", {}, size = ButtonSize.Small)
        MatuleButton("Убрать", {}, size = ButtonSize.Small, style = ButtonStyle.Secondary)
        MatuleButton("Добавить", {}, size = ButtonSize.Small, enabled = false)
        MatuleButton("Подтвердить", {}, size = ButtonSize.Small, style = ButtonStyle.Tertiary)
    }
    Caption("Chips")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MatuleChip("Популярные", true, {})
        MatuleChip("Популярные", false, {})
    }
    Caption("Cart"); CartButton("500 ₽", {})
    Caption("Log in")
    LoginButton("Войти с VK", "VK", Color(0xFF0077FF), {})
    LoginButton("Войти с Yandex", "Я", Color(0xFFFFCC00), {})
    Caption("Bubble")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconBubble(MatuleIcons.Back, {})
        IconBubble(MatuleIcons.Filter, {})
    }
}

@Composable
private fun CardsSection() = Section("Карточки") {
    var inCart by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(1) }
    Caption("Card background"); MatuleCard { Box(Modifier.size(1.dp, 60.dp)) }
    Caption("Primary")
    ProductCard("Рубашка Воскресенье для машинного вязания", "Мужская одежда", "300 ₽", inCart, { inCart = !inCart })
    ProductCard("Рубашка Воскресенье для машинного вязания", "Мужская одежда", "300 ₽", true, {})
    Caption("Cart"); CartCard("Рубашка воскресенье для машинного вязания", "300 ₽", count, { count = it }, {})
    Caption("Project"); ProjectCard("Мой первый проект", "Прошло 2 дня", {})
    Caption("Акции"); PromoBanner("Шорты\nВторник", "4000 ₽", listOf(Color(0xFF97D9F0), Color(0xFF92E9D4)))
}

@Composable
private fun HeaderSection() = Section("Хэдер") {
    MatuleHeader("Корзина", onBack = {}, actionIcon = MatuleIcons.Trash)
    MatuleHeader("Корзина", style = HeaderStyle.Compact, onBack = {}, actionIcon = MatuleIcons.Trash)
}

@Composable
private fun ControlsSection() = Section("Контролы") {
    var on by remember { mutableStateOf(true) }
    var off by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(1) }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        MatuleToggle(off, { off = it })
        MatuleToggle(on, { on = it })
        MatuleCounter(count, { count = it })
    }
}

@Composable
private fun ModalsSection(onShowSnackbar: (SnackbarData) -> Unit) = Section("Модальные окна") {
    var sheet by remember { mutableStateOf(false) }
    var longSheet by remember { mutableStateOf(false) }
    var modal by remember { mutableStateOf(false) }
    MatuleButton("BottomSheet по контенту", { sheet = true }, Modifier.fillMaxWidth(), style = ButtonStyle.Secondary)
    MatuleButton("BottomSheet на весь экран", { longSheet = true }, Modifier.fillMaxWidth(), style = ButtonStyle.Secondary)
    MatuleButton("Modal", { modal = true }, Modifier.fillMaxWidth(), style = ButtonStyle.Secondary)
    MatuleButton(
        "SnackBar",
        { onShowSnackbar(SnackbarData("Произошла ошибка", "Ну вот опять")) },
        Modifier.fillMaxWidth(),
        style = ButtonStyle.Secondary,
    )
    if (sheet) MatuleBottomSheet({ sheet = false }, "Рубашка воскресенье для машинного вязания") {
        Text("Короткое описание: шторка по высоте контента.", style = MatuleTheme.typography.textRegular)
    }
    if (longSheet) MatuleBottomSheet({ longSheet = false }, "Длинный контент") {
        repeat(60) { Text("Строка описания №${it + 1}", style = MatuleTheme.typography.textRegular) }
    }
    if (modal) MatuleModal("Рубашка Воскресенье для машинного вязания", { modal = false }) {
        Text("Содержимое модального окна", style = MatuleTheme.typography.textRegular)
    }
}

@Composable
private fun TabBarSection() = Section("Tabbar") {
    val tabs = listOf(
        TabItem("home", "Главная", MatuleIcons.Home),
        TabItem("catalog", "Каталог", MatuleIcons.Catalog),
        TabItem("projects", "Проекты", MatuleIcons.Projects),
        TabItem("profile", "Профиль", MatuleIcons.Profile),
    )
    tabs.forEach { selected -> MatuleTabBar(tabs, selected.id, {}) }
}

@Composable
private fun PinSection() = Section("PIN-код") {
    var pin by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        PinIndicator(pin.length, 4)
        PinIndicator(4, 4, isError = true)
        PinPad(onDigit = { if (pin.length < 4) pin += it }, onBackspace = { pin = pin.dropLast(1) })
    }
}
