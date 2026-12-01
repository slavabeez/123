package ru.matule.app.presentation.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.matule.app.domain.model.CartItem
import ru.matule.app.domain.repository.CartRepository
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.EmptyText
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.CartCard
import ru.matule.uikit.components.MatuleButton
import ru.matule.uikit.components.MatuleHeader
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/** «Корзина»: изменение количества, удаление, оформление заказа. */
class CartViewModel(private val cart: CartRepository, messages: MessageBus) : BaseViewModel(messages) {
    val items: StateFlow<List<CartItem>> = cart.cart
    private val _ordering = MutableStateFlow(false)
    val ordering: StateFlow<Boolean> = _ordering.asStateFlow()

    init {
        launch { cart.refresh().dataOrReport() }
    }

    fun changeCount(item: CartItem, count: Int) = launch { cart.changeCount(item, count).dataOrReport() }
    fun remove(item: CartItem) = launch { cart.remove(item).dataOrReport() }
    fun clear() = launch { cart.clear().dataOrReport() }

    /** Оформление: уведомление об успехе 5 секунд, затем возврат на «Главную». */
    fun checkout(onDone: () -> Unit) = launch {
        _ordering.value = true
        val ok = cart.checkout().dataOrReport() != null
        if (ok) {
            messages.success("Заказ оформлен", "Спасибо! Мы уже собираем ваш заказ")
            delay(5_000)
            messages.dismiss()
            onDone()
        }
        _ordering.value = false
    }
}

@Composable
fun CartScreen(onBack: () -> Unit, onOrdered: () -> Unit) {
    val vm = matuleViewModel { CartViewModel(it.cartRepository, it.messages) }
    val items by vm.items.collectAsStateWithLifecycle()
    val ordering by vm.ordering.collectAsStateWithLifecycle()
    val t = MatuleTheme.typography

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        MatuleHeader("Корзина", onBack = onBack, actionIcon = MatuleIcons.Trash, onAction = vm::clear)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(MatuleDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(MatuleDimens.l),
        ) {
            if (items.isEmpty()) item { EmptyText("Корзина пуста") }
            items(items, key = { it.id }) { item ->
                CartCard(
                    title = item.product.title,
                    price = Formatters.price(item.product.price),
                    count = item.count,
                    onCountChange = { vm.changeCount(item, it) },
                    onRemove = { vm.remove(item) },
                )
            }
            if (items.isNotEmpty()) item {
                Row(Modifier.fillMaxWidth().padding(top = MatuleDimens.l)) {
                    Text("Сумма", style = t.title2Semibold, color = MatuleTheme.colors.black, modifier = Modifier.weight(1f))
                    Text(Formatters.price(items.sumOf(CartItem::total)), style = t.title2Semibold, color = MatuleTheme.colors.black)
                }
            }
        }
        MatuleButton(
            "Перейти к оформлению заказа",
            { vm.checkout(onOrdered) },
            Modifier.fillMaxWidth().padding(MatuleDimens.screenPadding),
            enabled = items.isNotEmpty() && !ordering,
        )
    }
}
