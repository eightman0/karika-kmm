package karika.distribucija.ba.ui.view.distributer.products.details

import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import karika.distribucija.ba.domain.api.DashRepository
import karika.distribucija.ba.domain.model.Category
import karika.distribucija.ba.domain.model.MediaGallery
import karika.distribucija.ba.domain.model.ResultState
import karika.distribucija.ba.domain.model.VendorProduct
import karika.distribucija.ba.ui.common.CommonComponent
import karika.distribucija.ba.ui.common.state.KarikaStateHolder
import karika.distribucija.ba.ui.components.negate
import karika.distribucija.ba.ui.view.distributer.orders.toDate1
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi

class ProductDetailsComponent(
    componentContext: ComponentContext,
    stateHolder: KarikaStateHolder,
    product: VendorProduct
) :
    CommonComponent(componentContext, stateHolder) {

    private val repository = DashRepository()
    private val _product = MutableStateFlow(product)
    val product = _product.asStateFlow()

    // "Aktiviraj artikal": the product's Magento visibility, as on the web
    val approveProduct = mutableStateOf(product.visibleInShop())
    val name = mutableStateOf(product.name ?: "")
    val barcode = mutableStateOf("")
    val sku = mutableStateOf(product.sku ?: "")
    val price = mutableStateOf(product.price ?: "")
    val suggestedRetailPrice = mutableStateOf(product.suggestedRetailPrice?.takeIf { it.toDoubleOrNull() != 0.0 } ?: "")
    val specialPrice = mutableStateOf(product.specialPrice ?: "")
    val specialPriceFrom = mutableStateOf(product.specialPriceFrom?.toDate1() ?: "")
    val specialPriceTo = mutableStateOf(product.specialPriceTo?.toDate1() ?: "")
    val minQty = mutableStateOf(product.minQty ?: "")
    val minQtyUnit = mutableStateOf(minQtyUnit(product))
    val availableQty = mutableStateOf(product.salableQty ?: "")
    // Off means the stock is unlimited and no quantity is sent
    val trackStock = mutableStateOf(!product.stockNotTracked())
    /** Key ([imageKey]) of the image picked as the main one; null keeps the first image as main. */
    val primaryImageKey = mutableStateOf<String?>(product.image?.trim('/'))
    val categories = mutableStateOf(categories(product))
    val onlyKarika = mutableStateOf(product.isExclusive == "1")
    val availableMessages = mutableStateOf(product.enabledMessages == "1")
    val shortDesc = mutableStateOf(product.shortDescription ?: "")
    val longDesc = mutableStateOf(product.description ?: "")
    val aiImages = mutableStateOf<List<String>>(emptyList())
    val aiImagesSelected = mutableStateOf<List<String>>(emptyList())
    val showAISheet = mutableStateOf(false)

    init {
        getProduct()
    }

    private fun getProduct() {
        scope.launch {
            repository.getProduct(product.value.productId ?: return@launch)
                .collect { result ->
                    when (result) {
                        is ResultState.Loading -> showLoader()
                        is ResultState.Success -> {
                            hideLoader()
                            _product.update { result.data }

                            minQty.value = result.data.minQty ?: ""
                            minQtyUnit.value = minQtyUnit(result.data)

                            suggestedRetailPrice.value =
                                result.data.suggestedRetailPrice?.takeIf { it.toDoubleOrNull() != 0.0 } ?: ""
                            approveProduct.value = result.data.visibleInShop()
                            availableQty.value = result.data.qty ?: ""
                            primaryImageKey.value = result.data.image?.trim('/')
                            trackStock.value = !result.data.stockNotTracked()
                            onlyKarika.value = result.data.isExclusive == "1"
                            availableMessages.value = result.data.enabledMessages == "1"
                            shortDesc.value = result.data.shortDescription ?: ""
                            longDesc.value = result.data.description ?: ""
                            categories.value = categories(result.data)
                        }

                        is ResultState.Error -> {
                            hideLoader()
                            showMessage(result.message)
                        }
                    }
                }
        }
    }

    private fun MediaGallery.imageKey(): String? = (url ?: filename)?.trim('/')

    /** Images that are shown: not removed, in gallery order. */
    fun visibleImages(p: VendorProduct = product.value) = p.mediaGallery.filter { !it.markAsDeleted }

    fun isPrimaryImage(media: MediaGallery, p: VendorProduct = product.value): Boolean {
        val visible = visibleImages(p)
        val chosen = visible.find { it.imageKey() == primaryImageKey.value } ?: visible.firstOrNull()
        return chosen === media
    }

    fun setPrimaryImage(media: MediaGallery) {
        primaryImageKey.value = media.imageKey()
    }

    fun removeImage(media: MediaGallery) {
        _product.update { p ->
            p.copy(
                media = if (media.url == null) {
                    // Not uploaded yet, so it is only dropped from the list
                    p.mediaGallery.filter { it !== media }
                } else {
                    // Uploaded earlier: removed on the server when the product is saved
                    p.mediaGallery.map { if (it === media) it.copy(markAsDeleted = true) else it }
                }
            )
        }
    }

    fun pickImage() {
        stateHolder.handler.pickFile(arrayOf("image/jpeg", "image/jpg", "image/png", "image/heic", "image/heif")) { name, data ->
            if (product.value.mediaGallery.any { it.filename == name }) {
                showMessage("Slika već dodana!")
                return@pickFile
            }

            _product.update {
                it.copy(
                    media = it.mediaGallery.plus(
                        MediaGallery(
                            filename = name,
                            data = data
                        )
                    )
                )
            }
        }
    }

    fun save() {
        if (name.value.isBlank()) {
            showMessage("Naziv proizvoda je obavezno polje")
            return
        }
        if (price.value.isBlank()) {
            showMessage("Cijana ne može biti manja ili jednaka nuli.")
            return
        }

        if (minQty.value.isBlank()) {
            showMessage("Minimalna količina je obavezno polje")
            return
        }

        scope.launch {
            val newImages = mutableListOf<String>()
            async {
                product.value.media?.filter { it.data != null }?.forEach {
                    repository.saveProductImage(
                        attachment = it.data,
                        filename = it.filename ?: ""
                    ).collect { result ->
                        when (result) {
                            is ResultState.Loading -> showLoader()
                            is ResultState.Success -> {
                                newImages.add(result.data.replace("\"", ""))
                            }

                            is ResultState.Error -> {
                                hideLoader()
                            }
                        }
                    }
                }

            }.await()

            // Main image: sent when it differs from what the product has, or when it is a new upload
            val visible = visibleImages()
            val chosen = visible.find { it.imageKey() == primaryImageKey.value } ?: visible.firstOrNull()
            val newMedia = product.value.media?.filter { it.data != null } ?: emptyList()
            val primaryImage = when {
                chosen == null -> null
                chosen.url != null ->
                    chosen.url.takeIf { it?.trim('/') != product.value.image?.trim('/') }
                else -> newImages.getOrNull(newMedia.indexOfFirst { it === chosen })
            }

            repository.saveProduct(
                product = VendorProduct(
                    productId = product.value.productId,
                    // Approval status is not changed from here; only the visibility is
                    status = product.value.status ?: "1",
                    visibility = if (approveProduct.value) "4" else "1",
                    name = name.value,
                    minQty = minQty.value,
                    minQtyUnit = stateHolder.commonHandler.config.value.unitOptions.find { it.label == minQtyUnit.value }
                        ?.unit(),
                    qty = availableQty.value,
                    manageStock = if (trackStock.value) "1" else "0",
                    // Tracking on: null (not sent). Tracking off keeps the earlier value "1".
                    useConfigManageStock = if (trackStock.value) null else "1",
                    price = price.value.toServerDecimal(),
                    suggestedRetailPrice = suggestedRetailPrice.value.toServerDecimal(),
                    sku = sku.value,
                    specialPrice = specialPrice.value.toServerDecimal(),
                    specialPriceFrom = specialPriceFrom.value,
                    specialPriceTo = specialPriceTo.value,
                    newsFrom = null,
                    newsTo = null,
                    shortDescription = shortDesc.value,
                    description = longDesc.value,
                    //isInStock = qtyStatus.value.toInStock(),
                    categories = categories.value.map { it.id.toString() },
                    enabledMessages = availableMessages.value.toInt(),
                    isExclusive = onlyKarika.value.toInt(),
                    media = product.value.media,
                    thumbnail = product.value.thumbnail,
                    smallImage = product.value.smallImage,
                    swatchImage = product.value.swatchImage
                ),
                removeImages = product.value.media?.filter { it.markAsDeleted } ?: emptyList(),
                newImages = newImages,
                primaryImage = primaryImage
            ).collect { result ->
                when (result) {
                    is ResultState.Loading -> showLoader()
                    is ResultState.Success -> {
                        _product.update { it.copy(productId = result.data) }
                        getProduct()
                        showMessage("Artikal je uspješno sačuvan.")
                    }

                    is ResultState.Error -> {
                        hideLoader()
                        showMessage(result.message)
                    }
                }
            }
        }
    }

    fun fillWithAi() {
        scope.launch {
            repository.productData(name = name.value)
                .collect { result ->
                    when (result) {
                        is ResultState.Loading -> showLoader()
                        is ResultState.Success -> {
                            hideLoader()
                            shortDesc.value = result.data.shortDescription
                            longDesc.value = result.data.description
                            aiImages.value = result.data.images
                            showAISheet.negate()
                        }

                        is ResultState.Error -> {
                            hideLoader()
                            showMessage(result.message)
                        }
                    }
                }
        }
    }

    private fun minQtyUnit(product: VendorProduct): String {
        return stateHolder.commonHandler.config.value.unitOptions.find {
            it.unit() == product.minQtyUnit
        }?.label() ?: "kom"
    }

    @OptIn(ExperimentalUuidApi::class)
    fun acceptAIInput() {
        showAISheet.negate()
        aiImagesSelected.value
            .forEach {
                scope.launch {
                    repository.getBytesFromImage(it)
                        .collect { result ->
                            if (result is ResultState.Success) {
                                _product.update {
                                    it.copy(
                                        media = it.mediaGallery.plus(
                                            MediaGallery(
                                                filename = "image.png",
                                                data = result.data
                                            )
                                        )
                                    )
                                }
                            }
                        }
                }
            }
    }

    fun categories(product: VendorProduct): List<Category> {
        val categories = ArrayDeque<Category>()
        val tmp = stateHolder.commonHandler.categories.value
        tmp.forEach { d1 ->
            categories.add(d1)
            d1.childrenData.forEach { d2 ->
                categories.add(d2)
                d2.childrenData.forEach { d3 ->
                    categories.add(d3)
                    d3.childrenData.forEach { d4 ->
                        categories.add(d4)
                    }
                }
            }

        }
        return categories.filter {
            product.categories.contains(it.id.toString())
        }
    }
}

fun Boolean.toInt(): String {
    return when (this) {
        true -> "1"
        false -> "0"
    }
}
/** The server reads decimals with a dot, while users may type a comma. */
private fun String.toServerDecimal(): String = replace(',', '.').trimEnd('.')
