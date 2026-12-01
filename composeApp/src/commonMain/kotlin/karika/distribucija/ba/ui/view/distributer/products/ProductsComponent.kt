package karika.distribucija.ba.ui.view.distributer.products

import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import karika.distribucija.ba.domain.api.DashRepository
import karika.distribucija.ba.domain.model.ResultState
import karika.distribucija.ba.domain.model.VendorProduct
import karika.distribucija.ba.ui.common.CommonComponent
import karika.distribucija.ba.ui.common.state.KarikaStateHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductsComponent(componentContext: ComponentContext, stateHolder: KarikaStateHolder) :
    CommonComponent(componentContext, stateHolder) {

    private val _products = MutableStateFlow<List<VendorProduct>>(emptyList())
    val products = _products.asStateFlow()
    val searchText = mutableStateOf("")

    // Set synchronously: `loader` only flips once the request starts, so two triggers in the same
    // frame (first load and "reached the end of the empty list") would both load page 1.
    private var loadJob: Job? = null

    override fun loadNextPage(reset: Boolean) {
        if (reset) {
            // A new search or refresh replaces whatever is still loading
            loadJob?.cancel()
            loadJob = null
            hasNextPage = true
            currentPage = 1
        }

        if (!hasNextPage || loadJob?.isActive == true) {
            return
        }

        loadJob = scope.launch {
            DashRepository().getProducts(
                pageSize = pageSize,
                currentPage = currentPage,
                queryParams = listOf(
                    "&searchCriteria[sortOrders][0][field]=product_id&searchCriteria[sortOrders][0][direction]=DESC",
                    "&searchCriteria[filterGroups][0][filters][0][field]=name" +
                            "&searchCriteria[filterGroups][0][filters][0][value]=${searchText.value}" +
                            "&searchCriteria[filterGroups][0][filters][0][conditionType]=like"
                )
            ).collect { result ->
                when (result) {
                    is ResultState.Loading -> showLoader()
                    is ResultState.Success -> {
                        hideLoader()
                        _products.update {
                            if (reset) {
                                result.data
                            } else {
                                val known = it.mapTo(HashSet()) { p -> p.productId }
                                it + result.data.filter { p -> p.productId == null || p.productId !in known }
                            }
                        }
                        currentPage++
                        hasNextPage = result.data.size == pageSize
                    }

                    is ResultState.Error -> {
                        hideLoader()
                        showMessage(result.message ?: "")
                    }
                }

            }
        }.also { job ->
            // A cancelled request never reports back, so it must not leave the loader spinning
            job.invokeOnCompletion { cause -> if (cause != null) hideLoader() }
        }
    }
}