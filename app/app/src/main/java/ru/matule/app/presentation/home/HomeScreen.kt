package ru.matule.app.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.matule.app.domain.model.ErrorKind
import ru.matule.app.domain.model.HomeData
import ru.matule.app.domain.model.Outcome
import ru.matule.app.domain.repository.CartRepository
import ru.matule.app.domain.repository.CatalogRepository
import ru.matule.app.presentation.catalog.ALL_CATEGORIES
import ru.matule.app.presentation.catalog.CategoryChips
import ru.matule.app.presentation.catalog.ProductItem
import ru.matule.app.presentation.catalog.ProductSheet
import ru.matule.app.presentation.catalog.ProductsViewModel
import ru.matule.app.presentation.common.EmptyText
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.Loading
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.CartButton
import ru.matule.uikit.components.MatuleSearch
import ru.matule.uikit.components.PromoBanner
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

data class HomeState(
    val data: HomeData? = null,
    val category: String = ALL_CATEGORIES,
    val loading: Boolean = true,
    val fromCache: Boolean = false,
) {
    val products get() = data?.products.orEmpty().filter { category == ALL_CATEGORIES || it.category == category }
}

/** «Главная»: акции, каталог описаний с фильтром по категориям. Данные кэшируются. */
class HomeViewModel(private val catalog: CatalogRepository, cart: CartRepository, messages: MessageBus) :
    ProductsViewModel(cart, messages) {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        launch {
            // Сначала показываем кэш, затем обновляем с сервера.
            catalog.cachedHome()?.let { cached -> _state.update { it.copy(data = cached, fromCache = true) } }
            load()
        }
    }

    fun load() = launch {
        val result = catalog.loadHome()
        _state.update { it.copy(loading = false) }
        when {
            result is Outcome.Success -> _state.update { it.copy(data = result.data, fromCache = false) }
            result is Outcome.Error && result.kind == ErrorKind.NoConnection && _state.value.data != null ->
                messages.error("Нет соединения с интернетом. Показаны сохранённые данные")
            else -> result.dataOrReport()
        }
    }

    fun selectCategory(category: String) = _state.update { it.copy(category = category) }
}

private val bannerGradients = listOf(
    listOf(Color(0xFF97D9F0), Color(0xFF92E9D4)),
    listOf(Color(0xFF76B3FF), Color(0xFFCDE3FF)),
    listOf(Color(0xFFFFB27A), Color(0xFFFFD9A8)),
)

@Composable
fun HomeScreen(onSearch: () -> Unit, onCart: () -> Unit) {
    val vm = matuleViewModel { HomeViewModel(it.catalogRepository, it.cartRepository, it.messages) }
    val state by vm.state.collectAsStateWithLifecycle()
    val cartIds by vm.cartIds.collectAsStateWithLifecycle()
    val total by vm.cartTotal.collectAsStateWithLifecycle()
    val opened by vm.opened.collectAsStateWithLifecycle()
    val t = MatuleTheme.typography
    val c = MatuleTheme.colors

    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(MatuleDimens.l),
        ) {
            item {
                Box(Modifier.padding(horizontal = MatuleDimens.screenPadding, vertical = MatuleDimens.s)) {
                    MatuleSearch("", {})
                    // Поле на главной — вход в поиск каталога.
                    Box(Modifier.matchParentSize().clickable(onClick = onSearch))
                }
            }
            item { Text("Акции и новости", style = t.headlineMedium, color = c.description, modifier = Modifier.padding(horizontal = MatuleDimens.screenPadding)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = MatuleDimens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(MatuleDimens.l),
                ) {
                    items(state.data?.news.orEmpty().size) { index ->
                        val news = state.data!!.news[index]
                        PromoBanner(news.title, Formatters.price(news.price), bannerGradients[index % bannerGradients.size]) {
                            if (news.imageUrl != null) {
                                AsyncImage(news.imageUrl, null, Modifier.size(100.dp), contentScale = ContentScale.Fit)
                            }
                        }
                    }
                }
            }
            item { Text("Каталог описаний", style = t.headlineMedium, color = c.description, modifier = Modifier.padding(horizontal = MatuleDimens.screenPadding)) }
            item { CategoryChips(state.category, vm::selectCategory) }
            if (state.data == null && state.loading) item { Loading() }
            if (state.data != null && state.products.isEmpty()) {
                item { EmptyText("В этой категории пока нет описаний", Modifier.padding(horizontal = MatuleDimens.screenPadding)) }
            }
            items(state.products, key = { it.id }) { product ->
                ProductItem(product, product.id in cartIds, vm, Modifier.padding(horizontal = MatuleDimens.screenPadding))
            }
        }
        if (total > 0) {
            CartButton(
                Formatters.price(total),
                onCart,
                Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(MatuleDimens.screenPadding),
            )
        }
    }
    opened?.let { ProductSheet(it, vm) }
    LaunchedEffect(Unit) { vm.refreshCart() }
}
