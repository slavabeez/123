package ru.matule.app.presentation.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.matule.app.domain.model.Product
import ru.matule.app.domain.repository.CartRepository
import ru.matule.app.domain.repository.CatalogRepository
import ru.matule.app.presentation.common.EmptyText
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.Loading
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.CartButton
import ru.matule.uikit.components.MatuleSearch
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens

data class CatalogState(
    val query: String = "",
    val category: String = ALL_CATEGORIES,
    val products: List<Product> = emptyList(),
    val loading: Boolean = true,
)

/** «Каталог»: поиск, фильтр по категориям, добавление и удаление из корзины. */
@OptIn(FlowPreview::class)
class CatalogViewModel(private val catalog: CatalogRepository, cart: CartRepository, messages: MessageBus) :
    ProductsViewModel(cart, messages) {
    private val _state = MutableStateFlow(CatalogState())
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Запрос к серверу — после паузы во вводе 400 мс; смена категории — сразу.
            _state.map { it.query.trim() to it.category }
                .distinctUntilChanged()
                .debounce(400)
                .collectLatest { (query, category) -> load(query, category) }
        }
    }

    private suspend fun load(query: String, category: String) {
        _state.update { it.copy(loading = true) }
        val result = if (query.isNotEmpty()) catalog.search(query) else catalog.getCatalog(category.takeIf { it != ALL_CATEGORIES })
        val products = result.dataOrReport().orEmpty()
            .filter { category == ALL_CATEGORIES || it.category == category }
        _state.update { it.copy(products = products, loading = false) }
    }

    fun onQuery(query: String) = _state.update { it.copy(query = query) }
    fun onCategory(category: String) = _state.update { it.copy(category = category) }
}

@Composable
fun CatalogScreen(onCart: () -> Unit, onProfile: () -> Unit) {
    val vm = matuleViewModel { CatalogViewModel(it.catalogRepository, it.cartRepository, it.messages) }
    val state by vm.state.collectAsStateWithLifecycle()
    val cartIds by vm.cartIds.collectAsStateWithLifecycle()
    val total by vm.cartTotal.collectAsStateWithLifecycle()
    val opened by vm.opened.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(MatuleDimens.l)) {
            item {
                Row(
                    Modifier.padding(start = MatuleDimens.screenPadding, end = MatuleDimens.screenPadding, top = MatuleDimens.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MatuleSearch(state.query, vm::onQuery, Modifier.weight(1f))
                    Spacer(Modifier.width(MatuleDimens.l))
                    MatuleIcon(MatuleIcons.Profile, size = 28.dp, modifier = Modifier.clickable(onClick = onProfile))
                }
            }
            item { CategoryChips(state.category, vm::onCategory) }
            if (state.loading && state.products.isEmpty()) item { Loading() }
            if (!state.loading && state.products.isEmpty()) {
                item { EmptyText("Ничего не найдено", Modifier.padding(horizontal = MatuleDimens.screenPadding)) }
            }
            items(state.products, key = { it.id }) { product ->
                ProductItem(product, product.id in cartIds, vm, Modifier.padding(horizontal = MatuleDimens.screenPadding))
            }
        }
        if (total > 0) {
            CartButton(Formatters.price(total), onCart, Modifier.align(Alignment.BottomCenter).padding(MatuleDimens.screenPadding))
        }
    }
    opened?.let { ProductSheet(it, vm) }
    LaunchedEffect(Unit) { vm.refreshCart() }
}
