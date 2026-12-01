package ru.matule.app.presentation.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.matule.app.domain.model.CartItem
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.repository.CartRepository
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.MessageBus
import ru.matule.uikit.components.MatuleBottomSheet
import ru.matule.uikit.components.MatuleButton
import ru.matule.uikit.components.MatuleChip
import ru.matule.uikit.components.ProductCard
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** Категории каталога; «Все» — без фильтра. */
const val ALL_CATEGORIES = "Все"
val categories = listOf(ALL_CATEGORIES, "Женщинам", "Мужчинам", "Детям", "Аксессуары")

/**
 * Общая логика экранов со списком товаров (главная, каталог):
 * состояние корзины, добавление/удаление и шторка описания товара.
 */
abstract class ProductsViewModel(
    protected val cart: CartRepository,
    messages: MessageBus,
) : BaseViewModel(messages) {

    /** Идентификаторы товаров в корзине. */
    val cartIds: StateFlow<Set<String>> = cart.cart.map { items -> items.map { it.product.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    /** Сумма корзины. */
    val cartTotal: StateFlow<Double> = cart.cart.map { items -> items.sumOf(CartItem::total) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    private val _opened = MutableStateFlow<Product?>(null)
    /** Товар, открытый в шторке описания. */
    val opened: StateFlow<Product?> = _opened.asStateFlow()

    fun open(product: Product?) {
        _opened.value = product
    }

    fun refreshCart() = launch { cart.refresh().dataOrReport() }

    /** «Добавить» / «Убрать». */
    fun toggleCart(product: Product) = launch {
        val item = cart.cart.value.firstOrNull { it.product.id == product.id }
        (if (item != null) cart.remove(item) else cart.add(product)).dataOrReport()
    }

    /** Кнопка «Добавить за …» в шторке описания. */
    fun addFromSheet(product: Product) = launch {
        if (cart.add(product).dataOrReport() != null) _opened.value = null
    }
}

/** Ряд чипсов категорий. */
@Composable
fun CategoryChips(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(MatuleDimens.s), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = MatuleDimens.screenPadding)) {
        items(categories) { MatuleChip(it, it == selected, { onSelect(it) }) }
    }
}

/** Карточка товара из UIKit с подставленными данными. */
@Composable
fun ProductItem(product: Product, inCart: Boolean, vm: ProductsViewModel, modifier: Modifier = Modifier) {
    ProductCard(
        title = product.title,
        type = product.type,
        price = Formatters.price(product.price),
        inCart = inCart,
        onToggleCart = { vm.toggleCart(product) },
        onClick = { vm.open(product) },
        modifier = modifier,
    )
}

/** «BottomSheet» карточки описания. */
@Composable
fun ProductSheet(product: Product, vm: ProductsViewModel) {
    val t = MatuleTheme.typography
    val c = MatuleTheme.colors
    MatuleBottomSheet(onDismiss = { vm.open(null) }, title = product.title) {
        Text("Описание", style = t.textRegular, color = c.description)
        Spacer(Modifier.height(MatuleDimens.s))
        Text(product.description, style = t.textRegular, color = c.black)
        Spacer(Modifier.height(MatuleDimens.xxl))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("Примерный расход:", style = t.caption2Regular, color = c.description)
                Text(product.approximateCost, style = t.headlineMedium, color = c.black)
            }
        }
        Spacer(Modifier.height(MatuleDimens.l))
        MatuleButton("Добавить за ${Formatters.price(product.price)}", { vm.addFromSheet(product) }, Modifier.fillMaxWidth())
    }
}
