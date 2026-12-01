package karika.distribucija.ba.ui.view.distributer.products.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import karika.distribucija.ba.domain.model.MediaGallery
import karika.distribucija.ba.ui.components.KBackHeader
import karika.distribucija.ba.ui.components.KBottomPanel
import karika.distribucija.ba.ui.components.KCard
import karika.distribucija.ba.ui.components.KDivider
import karika.distribucija.ba.ui.components.KFieldLabel
import karika.distribucija.ba.ui.components.KIcon
import karika.distribucija.ba.ui.components.KPrimaryButton
import karika.distribucija.ba.ui.components.KSecondaryButton
import karika.distribucija.ba.ui.components.KTextField
import karika.distribucija.ba.ui.components.KTonalButton
import karika.distribucija.ba.ui.components.KToggle
import karika.distribucija.ba.ui.components.KarikaColors
import karika.distribucija.ba.ui.components.KarikaDatePicker
import karika.distribucija.ba.ui.components.KarikaImage
import karika.distribucija.ba.ui.components.KarikaText
import karika.distribucija.ba.ui.components.KarikaUiColors
import karika.distribucija.ba.ui.components.asState
import karika.distribucija.ba.ui.components.hideKeyboard
import karika.distribucija.ba.ui.components.negate
import karika.distribucija.ba.ui.view.distributer.VendorAccent
import karika.distribucija.ba.ui.view.distributer.VendorAccentSoft
import karika.distribucija.ba.ui.view.distributer.orders.toDate1
import karika.distribucija.ba.ui.view.distributer.products.components.ChooseCategoryModal
import karika.distribucija.ba.ui.view.distributer.products.components.FillWithAIModal
import karika.distribucija.ba.ui.view.distributer.products.components.RichTextField
import karika.distribucija.ba.ui.view.distributer.products.components.TakeDataFromAISheet
import karika.distribucija.ba.util.KarikaConstants
import karikav2.composeapp.generated.resources.Res
import karikav2.composeapp.generated.resources.ic_k_calendar
import karikav2.composeapp.generated.resources.ic_k_chevron_down
import karikav2.composeapp.generated.resources.ic_k_close
import karikav2.composeapp.generated.resources.ic_k_image
import karikav2.composeapp.generated.resources.ic_k_plus
import karikav2.composeapp.generated.resources.ic_k_star
import karikav2.composeapp.generated.resources.ic_k_trash
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ProductDetailsView(component: ProductDetailsComponent) {
    val focusManager = LocalFocusManager.current
    val product by component.product.collectAsState()
    val name = component.name.asState()
    val showAIModal = remember { mutableStateOf(false) }
    val isNew = product.productId == null
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                focusManager.clearFocus()
                return Offset.Zero
            }
        }
    }

    Column(
        modifier = Modifier
            .background(color = KarikaUiColors.Page)
            .fillMaxSize()
    ) {
        KBackHeader(
            title = if (isNew) "Novi artikal" else product.name.orEmpty().ifBlank { "Artikal" },
            overline = "Artikli",
            onBack = { component.dashBack() },
            actions = {
                if (isNew) {
                    KTonalButton(
                        text = "AI",
                        icon = vectorResource(Res.drawable.ic_k_star),
                        background = VendorAccentSoft,
                        color = VendorAccent,
                        height = 38.dp,
                        onClick = { showAIModal.negate() }
                    )
                }
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .nestedScroll(nestedScrollConnection)
                .hideKeyboard()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BasicSection(component)
            PriceSection(component)
            StockSection(component)
            CategoriesSection(component)
            DescriptionSection(component)
            ImagesSection(component)
            SettingsSection(component)
        }
        KBottomPanel {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KSecondaryButton(
                    modifier = Modifier.weight(1f),
                    text = "Nazad",
                    onClick = { component.dashBack() }
                )
                KPrimaryButton(
                    modifier = Modifier.weight(1.6f),
                    text = "Spasi artikal",
                    background = VendorAccent,
                    onClick = { component.save() }
                )
            }
        }
    }

    if (showAIModal.value) {
        FillWithAIModal(
            value = name.value,
            onSubmit = {
                showAIModal.negate()
                name.value = it
                component.fillWithAi()
            },
            onCancel = { showAIModal.negate() }
        )
    }
    TakeDataFromAISheet(component)
}

/** White card with a title, holding the fields of one part of the product. */
@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KarikaText(
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            text = title,
            color = KarikaUiColors.Ink,
            textSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.W700
        )
        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: androidx.compose.runtime.MutableState<String>,
    modifier: Modifier = Modifier,
    placeholder: String = label,
    required: Boolean = false,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    allowedChars: List<String>? = null,
    suffix: String? = null,
    singleLine: Boolean = true,
    minHeight: Dp = 50.dp,
    maxLength: Int? = null,
    decimal: Boolean = false,
) {
    Column(modifier = modifier) {
        KFieldLabel(text = label, required = required, requiredColor = VendorAccent)
        KTextField(
            value = value.value,
            onValueChange = { new ->
                val allowed = when {
                    decimal -> sanitizeDecimal(new)
                    allowedChars == null -> new
                    else -> new.filter { ch -> ch.toString() in allowedChars }
                }
                value.value = if (maxLength == null) allowed else allowed.take(maxLength)
            },
            placeholder = placeholder,
            enabled = enabled,
            keyboardType = if (decimal) KeyboardType.Decimal else keyboardType,
            singleLine = singleLine,
            minHeight = minHeight,
            cursorColor = VendorAccent,
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
            trailing = suffix?.let {
                {
                    KarikaText(text = it, color = KarikaUiColors.Muted, textSize = 14.sp, fontWeight = FontWeight.W600)
                }
            }
        )
        if (maxLength != null) {
            KarikaText(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 4.dp),
                text = "${value.value.length}/$maxLength",
                color = if (value.value.length >= maxLength) KarikaUiColors.Red else KarikaUiColors.Subtle,
                textSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
    }
}

/** Read-only looking field that opens a picker (date, unit) when tapped. */
@Composable
private fun PickerField(
    label: String,
    value: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(modifier = modifier) {
        KFieldLabel(text = label, required = required, requiredColor = VendorAccent)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(shape)
                .background(KarikaColors.White)
                .border(BorderStroke(1.dp, KarikaUiColors.Border), shape)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KarikaText(
                modifier = Modifier.weight(1f),
                text = value.ifBlank { placeholder },
                color = if (value.isBlank()) KarikaUiColors.Subtle else KarikaUiColors.Ink,
                textSize = 15.sp,
                maxLines = 1
            )
            KIcon(icon = icon, tint = KarikaUiColors.Muted, size = 18.dp)
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String? = null, checked: androidx.compose.runtime.MutableState<Boolean>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            KarikaText(
                text = title,
                color = KarikaUiColors.Ink,
                textSize = 15.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.W600
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                KarikaText(text = subtitle, color = KarikaUiColors.Muted, textSize = 12.sp, lineHeight = 16.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        KToggle(checked = checked.value, color = VendorAccent) { checked.value = it }
    }
}

@Composable
private fun BasicSection(component: ProductDetailsComponent) {
    Section("Osnovno") {
        Field(label = "Naziv proizvoda", value = component.name.asState(), required = true)
        Field(label = "Barcode", value = component.barcode.asState())
        Field(label = "SKU", value = component.sku.asState(), enabled = false)
    }
}

@Composable
private fun PriceSection(component: ProductDetailsComponent) {
    val specialPriceFrom = component.specialPriceFrom.asState()
    val specialPriceTo = component.specialPriceTo.asState()
    val showDateDialogFrom = remember { mutableStateOf(false) }
    val showDateDialogTo = remember { mutableStateOf(false) }
    val numbers = KarikaConstants.numbers.plus(",")

    Section("Cijena") {
        Field(
            label = "Redovna cijena (VPC)",
            value = component.price.asState(),
            required = true,
            decimal = true,
            suffix = "KM"
        )
        Field(
            label = "Preporučena maloprodajna cijena",
            value = component.suggestedRetailPrice.asState(),
            decimal = true,
            suffix = "KM"
        )
        Field(
            label = "Akcijska cijena (VPC)",
            value = component.specialPrice.asState(),
            decimal = true,
            suffix = "KM"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PickerField(
                modifier = Modifier.weight(1f),
                label = "Akcija od",
                value = specialPriceFrom.value,
                placeholder = "Od",
                icon = vectorResource(Res.drawable.ic_k_calendar),
                onClick = { showDateDialogFrom.negate() }
            )
            PickerField(
                modifier = Modifier.weight(1f),
                label = "Akcija do",
                value = specialPriceTo.value,
                placeholder = "Do",
                icon = vectorResource(Res.drawable.ic_k_calendar),
                onClick = { showDateDialogTo.negate() }
            )
        }
    }

    KarikaDatePicker(showPicker = showDateDialogFrom, selectableDatesInPast = true) {
        specialPriceFrom.value = it.toDate1()
    }
    KarikaDatePicker(showPicker = showDateDialogTo, selectableDatesInPast = true) {
        specialPriceTo.value = it.toDate1()
    }
}

@Composable
private fun StockSection(component: ProductDetailsComponent) {
    val minQtyUnit = component.minQtyUnit.asState()
    val dropdownState = remember { mutableStateOf(false) }
    val trackStock = component.trackStock.asState()

    Section("Količina i zalihe") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Field(
                modifier = Modifier.weight(1f),
                label = "Min. količina",
                value = component.minQty.asState(),
                required = true,
                keyboardType = KeyboardType.Number
            )
            Box(modifier = Modifier.weight(1f)) {
                PickerField(
                    label = "Jedinica mjere",
                    value = minQtyUnit.value,
                    placeholder = "Odaberi",
                    required = true,
                    icon = vectorResource(Res.drawable.ic_k_chevron_down),
                    onClick = { dropdownState.negate() }
                )
                if (dropdownState.value) {
                    DropdownMenu(
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(12.dp),
                        containerColor = KarikaColors.White,
                        expanded = true,
                        onDismissRequest = { dropdownState.negate() }
                    ) {
                        component.stateHolder.commonHandler.config.value.unitOptions.forEach {
                            DropdownMenuItem(
                                onClick = {
                                    dropdownState.negate()
                                    component.minQtyUnit.value = it.label()
                                },
                                text = {
                                    KarikaText(
                                        text = it.label(),
                                        color = KarikaUiColors.Ink,
                                        textSize = 15.sp
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
        KDivider()
        SwitchRow(
            title = "Praćenje dostupnosti artikala",
            checked = trackStock
        )
        if (trackStock.value) {
            Field(
                label = "Dostupna količina artikala",
                value = component.availableQty.asState(),
                keyboardType = KeyboardType.Number,
                allowedChars = KarikaConstants.numbers.plus(",")
            )
        } else {
            // Stock is not tracked, so the quantity is unlimited and cannot be edited
            KTextField(
                value = "Neograničeno",
                onValueChange = {},
                enabled = false,
                cursorColor = VendorAccent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoriesSection(component: ProductDetailsComponent) {
    val categories = component.categories.asState()
    val showCategoryModal = remember { mutableStateOf(false) }

    Section("Kategorije") {
        if (categories.value.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.value.forEach {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(VendorAccentSoft)
                            .clickable { categories.value -= it }
                            .padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KarikaText(
                            text = it.name,
                            color = VendorAccent,
                            textSize = 13.sp,
                            fontWeight = FontWeight.W600,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(6.dp))
                        KIcon(icon = vectorResource(Res.drawable.ic_k_close), tint = VendorAccent, size = 13.dp)
                    }
                }
            }
        }
        KTonalButton(
            modifier = Modifier.fillMaxWidth(),
            text = if (categories.value.isEmpty()) "Dodaj kategoriju" else "Izmijeni kategorije",
            icon = vectorResource(Res.drawable.ic_k_plus),
            background = VendorAccentSoft,
            color = VendorAccent,
            onClick = { showCategoryModal.negate() }
        )
    }

    if (showCategoryModal.value) {
        ChooseCategoryModal(
            categories = component.stateHolder.commonHandler.categories.value,
            selectedCategories = categories.value,
            onSubmit = {
                categories.value = it
                showCategoryModal.negate()
            },
            onCancel = { showCategoryModal.negate() }
        )
    }
}

@Composable
private fun SettingsSection(component: ProductDetailsComponent) {
    Section("Postavke prikaza") {
        SwitchRow(
            title = "Aktiviraj artikal",
            subtitle = "Aktivan artikal vide kupci u katalogu.",
            checked = component.approveProduct.asState()
        )
        KDivider()
        SwitchRow(
            title = "Poruke kupaca",
            subtitle = "Dozvoli kupcu da pošalje poruku za ovaj proizvod.",
            checked = component.availableMessages.asState()
        )
    }
}

@Composable
private fun DescriptionSection(component: ProductDetailsComponent) {
    Section("Opis") {
        RichTextField(
            label = "Kratki opis artikla (max 250 znakova)",
            value = component.shortDesc.asState(),
            maxLength = 250,
            minHeight = 100.dp
        )
        RichTextField(
            label = "Opis artikla (max 2000 znakova)",
            value = component.longDesc.asState(),
            maxLength = 2000,
            minHeight = 140.dp
        )
    }
}

@Composable
private fun ImagesSection(component: ProductDetailsComponent) {
    val product by component.product.collectAsState()
    // The main image always comes first; the rest keep their gallery order
    val images = product.mediaGallery
        .filter { !it.markAsDeleted }
        .sortedByDescending { component.isPrimaryImage(it, product) }

    Section("Slike proizvoda") {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = images) { media ->
                val primary = component.isPrimaryImage(media, product)
                ImageTile(
                    media = media,
                    primary = primary,
                    onOpen = { component.showImagePreview(media.image().toString()) },
                    onMakePrimary = { component.setPrimaryImage(media) },
                    onDelete = { component.removeImage(media) }
                )
            }
            item {
                Box(
                    modifier = Modifier
                        .width(ImageTileWidth)
                        .height(ImageTileWidth + 40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { component.pickImage() }
                        .dashedBorder(color = VendorAccent, cornerRadius = 14.dp, strokeWidth = 1.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KIcon(icon = vectorResource(Res.drawable.ic_k_image), tint = KarikaUiColors.Ink, size = 30.dp)
                        Spacer(Modifier.height(8.dp))
                        KarikaText(
                            text = "Dodaj sliku",
                            color = VendorAccent,
                            textSize = 13.sp,
                            fontWeight = FontWeight.W700
                        )
                    }
                }
            }
        }
    }
}

private val ImageTileWidth = 150.dp

/** One image with a delete button, a "GLAVNA" badge when it is the main one, and a main-image radio. */
@Composable
private fun ImageTile(
    media: MediaGallery,
    primary: Boolean,
    onOpen: () -> Unit,
    onMakePrimary: () -> Unit,
    onDelete: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .width(ImageTileWidth)
            .clip(shape)
            .background(KarikaColors.White)
            .border(1.dp, if (primary) VendorAccent else KarikaUiColors.Line, shape)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(ImageTileWidth)) {
            KarikaImage(
                modifier = Modifier.fillMaxSize().clickable(onClick = onOpen),
                model = media.image()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(KarikaColors.White.copy(alpha = 0.92f))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                KIcon(icon = vectorResource(Res.drawable.ic_k_trash), tint = KarikaUiColors.Ink, size = 16.dp)
            }
            if (primary) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(VendorAccent)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    KarikaText(
                        text = "GLAVNA",
                        color = KarikaColors.White,
                        textSize = 11.sp,
                        fontWeight = FontWeight.W700
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onMakePrimary)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (primary) VendorAccent else KarikaUiColors.Subtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (primary) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(VendorAccent))
                }
            }
            Spacer(Modifier.width(8.dp))
            KarikaText(
                text = "Glavna slika",
                color = KarikaUiColors.Ink,
                textSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Dp = 2.dp,
    cornerRadius: Dp = 12.dp,
    on: Dp = 8.dp,
    off: Dp = 4.dp
) = this.then(
    Modifier.drawWithCache {
        val strokePx = strokeWidth.toPx()
        val dash = floatArrayOf(on.toPx(), off.toPx())
        val effect = PathEffect.dashPathEffect(dash, 0f)
        val radiusPx = cornerRadius.toPx()

        onDrawBehind {
            drawRoundRect(
                color = color,
                style = Stroke(width = strokePx, pathEffect = effect),
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
        }
    }
)

/** Digits with one decimal separator (comma or dot) and at most two decimals. */
private fun sanitizeDecimal(input: String): String {
    val out = StringBuilder()
    var separatorAt = -1
    for (ch in input) {
        when {
            ch.isDigit() -> if (separatorAt < 0 || out.length - separatorAt <= 2) out.append(ch)
            (ch == ',' || ch == '.') && separatorAt < 0 && out.isNotEmpty() -> {
                separatorAt = out.length
                out.append(ch)
            }
        }
    }
    return out.toString()
}
