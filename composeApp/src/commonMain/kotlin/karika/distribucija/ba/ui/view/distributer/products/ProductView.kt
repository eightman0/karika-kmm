package karika.distribucija.ba.ui.view.distributer.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import karika.distribucija.ba.domain.model.VendorProduct
import karika.distribucija.ba.ui.components.KCard
import karika.distribucija.ba.ui.components.KDivider
import karika.distribucija.ba.ui.components.KEmptyState
import karika.distribucija.ba.ui.components.KPill
import karika.distribucija.ba.ui.components.KSearchField
import karika.distribucija.ba.ui.components.KSquareIconButton
import karika.distribucija.ba.ui.components.KarikaColors
import karika.distribucija.ba.ui.components.KarikaHeaderShape
import karika.distribucija.ba.ui.components.KarikaText
import karika.distribucija.ba.ui.components.KarikaUiColors
import karika.distribucija.ba.ui.view.distributer.VendorAccent
import karika.distribucija.ba.ui.view.distributer.dashboard.DashConfig
import karikav2.composeapp.generated.resources.Res
import karikav2.composeapp.generated.resources.ic_k_plus
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.vectorResource

/** Test tag of the "+" button that opens the new article form. */
const val PRODUCTS_ADD_TAG = "products_add"

@OptIn(FlowPreview::class)
@Composable
fun ProductsView(component: ProductsComponent) {
    val state = rememberLazyListState()
    val items by component.products.collectAsState()
    val searchText = component.searchText

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KarikaUiColors.Page)
    ) {
        // Continues the shell's header: search and add
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(KarikaHeaderShape)
                .background(KarikaColors.White)
                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KSearchField(
                cursorColor = VendorAccent,
                modifier = Modifier.weight(1f),
                value = searchText.value,
                onValueChange = { searchText.value = it },
                placeholder = "Pretraži artikle…",
                onSearch = { component.loadNextPage(true) }
            )
            KSquareIconButton(
                modifier = Modifier.testTag(PRODUCTS_ADD_TAG),
                icon = vectorResource(Res.drawable.ic_k_plus),
                background = VendorAccent,
                onClick = { component.dashNavigate(DashConfig.ProductDetails(VendorProduct())) }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = state,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = items) {
                ProductItem(component, it)
            }
            if (items.isEmpty()) {
                item {
                    KEmptyState(text = "Nema artikala.", modifier = Modifier.padding(top = 24.dp))
                }
            }
        }
    }

    LaunchedEffect(state.canScrollForward) {
        if (!state.canScrollForward) {
            component.loadNextPage()
        }
    }

    LaunchedEffect(Unit) {
        component.loadNextPage(true)
    }

    // Searches as the supplier types
    LaunchedEffect(Unit) {
        snapshotFlow { searchText.value }
            .drop(1)
            .debounce(500)
            .distinctUntilChanged()
            .collectLatest { component.loadNextPage(true) }
    }
}

private fun VendorProduct.quantityLabel(): String =
    if (stockNotTracked()) "Količina: neograničeno"
    else "Količina: ${(salableQty ?: qty)?.toDoubleOrNull()?.toInt() ?: 0}"

@Composable
private fun ProductItem(component: ProductsComponent, product: VendorProduct) {
    val inStock = product.inStock()
    // Active means approved and visible in the shop; the list may not send visibility yet
    val hidden = product.status == "1" && !product.visibleInShop()
    val statusApproved = product.status == "1" && !hidden
    val statusPending = product.status == "2" || product.status == "0"

    KCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        onClick = { component.dashNavigate(DashConfig.ProductDetails(product)) }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KarikaText(
                    modifier = Modifier.weight(1f),
                    text = product.name ?: "-",
                    color = KarikaUiColors.Ink,
                    textSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.W700,
                    maxLines = 2
                )
                KarikaText(
                    text = product.price(),
                    color = KarikaUiColors.Ink,
                    textSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.W700,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(12.dp))
            KDivider()
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (inStock) {
                    KPill(text = "Na zalihama", dot = KarikaUiColors.GreenDot, textSize = 11.sp)
                } else {
                    KPill(
                        text = "Nije na zalihama",
                        background = KarikaUiColors.RedSoft,
                        color = KarikaUiColors.Red,
                        textSize = 11.sp
                    )
                }
                KarikaText(
                    modifier = Modifier.weight(1f),
                    text = product.quantityLabel(),
                    color = KarikaUiColors.Muted,
                    textSize = 13.sp,
                    fontWeight = FontWeight.W500,
                    maxLines = 1
                )
                KPill(
                    text = if (hidden) "Neaktivan" else product.status().ifBlank { "-" },
                    background = when {
                        hidden -> KarikaUiColors.RedSoft
                        statusApproved -> KarikaUiColors.GreenSoft
                        statusPending -> KarikaUiColors.AmberSoft
                        else -> KarikaUiColors.RedSoft
                    },
                    color = when {
                        hidden -> KarikaUiColors.Red
                        statusApproved -> KarikaUiColors.Green
                        statusPending -> KarikaUiColors.Amber
                        else -> KarikaUiColors.Red
                    },
                    textSize = 11.sp
                )
            }
        }
    }
}
