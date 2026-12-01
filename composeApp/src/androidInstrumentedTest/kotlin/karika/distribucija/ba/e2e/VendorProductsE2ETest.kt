package karika.distribucija.ba.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import karika.distribucija.ba.domain.api.DashRepository
import karika.distribucija.ba.domain.model.ResultState
import karika.distribucija.ba.domain.model.VendorProduct
import karika.distribucija.ba.ui.view.distributer.products.PRODUCTS_ADD_TAG
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * End-to-end test of the supplier's "Artikli" on stage.karika.ba, see [VendorE2ETest]: the list
 * against stage, the search, an article's editor and the new article form. Nothing is saved;
 * every editor is left with its back button.
 */
@OptIn(ExperimentalTestApi::class)
class VendorProductsE2ETest : VendorE2ETest() {

    @Test
    fun artikliListsStagesProducts() {
        val products = products()
        goTo("Artikli")

        if (products.isEmpty()) {
            compose.waitUntilAtLeastOneExists(hasText("Nema artikala."), SERVER_TIMEOUT_MS)
            return
        }
        products.take(3).forEach { scrollListTo(hasText(it.name.orEmpty())) }
    }

    @Test
    fun searchFindsAnArticleByName() {
        val product = products().firstOrNull { !it.name.isNullOrBlank() }
        assumeTrue("stage has no articles", product != null)
        goTo("Artikli")

        field(0).performTextInput(product!!.name!!)

        scrollListTo(hasText(product.name!!))
    }

    @Test
    fun searchWithoutMatchShowsEmptyState() {
        goTo("Artikli")

        field(0).performTextInput("zzzz-nema-artikla-e2e")

        compose.waitUntilAtLeastOneExists(hasText("Nema artikala."), SERVER_TIMEOUT_MS)
    }

    @Test
    fun articleCardShowsStockAndStatus() {
        val product = products().firstOrNull { !it.name.isNullOrBlank() }
        assumeTrue("stage has no articles", product != null)
        goTo("Artikli")

        scrollListTo(hasText(product!!.name!!))
        val stock = if (product.inStock()) "Na zalihama" else "Nije na zalihama"
        assertTrue("\"$stock\" is not shown", exists(hasText(stock), unmerged = true))
    }

    @Test
    fun tappingAnArticleOpensItsEditor() {
        val product = products().firstOrNull { !it.name.isNullOrBlank() }
        assumeTrue("stage has no articles", product != null)
        goTo("Artikli")
        scrollListTo(hasText(product!!.name!!))

        compose.onNode(hasText(product.name!!)).performClick()

        compose.waitUntilAtLeastOneExists(hasText("Naziv proizvoda"), SERVER_TIMEOUT_MS)
        listOf("Spasi artikal", "Nazad").forEach {
            assertTrue("\"$it\" is not shown", exists(hasText(it), unmerged = true))
        }
        waitUntilLoaded()
        compose.onNode(hasText("Nazad") and hasClickAction()).performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag(PRODUCTS_ADD_TAG), SERVER_TIMEOUT_MS)
    }

    @Test
    fun newArticleFormShowsItsSectionsAndLeavesWithoutSaving() {
        goTo("Artikli")

        compose.onNodeWithTag(PRODUCTS_ADD_TAG).performClick()

        compose.waitUntilAtLeastOneExists(hasText("Novi artikal"), SERVER_TIMEOUT_MS)
        listOf("Naziv proizvoda", "Barcode", "AI", "Spasi artikal").forEach {
            assertTrue("\"$it\" is not shown", exists(hasText(it), unmerged = true))
        }
        compose.onNode(hasText("Nazad") and hasClickAction()).performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag(PRODUCTS_ADD_TAG), SERVER_TIMEOUT_MS)
    }

    /** First page of stage's articles, as the app reads them. */
    private fun products(): List<VendorProduct> {
        val result = runBlocking { DashRepository().getProducts(pageSize = 10, currentPage = 1).last() }
        assertTrue("vendor products: $result", result is ResultState.Success)
        return (result as ResultState.Success<List<VendorProduct>>).data
    }
}
