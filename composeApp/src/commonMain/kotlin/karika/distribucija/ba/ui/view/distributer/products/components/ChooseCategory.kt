package karika.distribucija.ba.ui.view.distributer.products.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import karika.distribucija.ba.domain.model.Category
import karika.distribucija.ba.ui.components.KDivider
import karika.distribucija.ba.ui.components.KIcon
import karika.distribucija.ba.ui.components.KPrimaryButton
import karika.distribucija.ba.ui.components.KSecondaryButton
import karika.distribucija.ba.ui.components.KarikaColors
import karika.distribucija.ba.ui.components.KarikaText
import karika.distribucija.ba.ui.components.KarikaUiColors
import karika.distribucija.ba.ui.view.distributer.VendorAccent
import karikav2.composeapp.generated.resources.Res
import karikav2.composeapp.generated.resources.ic_k_check
import karikav2.composeapp.generated.resources.ic_k_chevron_down
import karikav2.composeapp.generated.resources.ic_k_close
import org.jetbrains.compose.resources.vectorResource

/** Category tree with checkboxes; a category and its subcategories are picked independently. */
@Composable
fun ChooseCategoryModal(
    categories: List<Category>,
    selectedCategories: List<Category>,
    onSubmit: (List<Category>) -> Unit,
    onCancel: () -> Unit
) {
    var selected by remember { mutableStateOf(selectedCategories) }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(KarikaColors.White)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    KarikaText(
                        text = "Kategorije",
                        color = KarikaUiColors.Ink,
                        textSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.W700
                    )
                    KarikaText(
                        text = if (selected.isEmpty()) "Nijedna nije odabrana" else "Odabrano: ${selected.size}",
                        color = KarikaUiColors.Muted,
                        textSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(KarikaUiColors.Field)
                        .clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center
                ) {
                    KIcon(icon = vectorResource(Res.drawable.ic_k_close), tint = KarikaUiColors.Ink, size = 16.dp)
                }
            }
            KDivider()
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 6.dp)
            ) {
                categories.forEach { category ->
                    CategoryNode(
                        category = category,
                        level = 0,
                        selected = selected,
                        onToggle = { toggled ->
                            selected = if (selected.any { it.id == toggled.id }) {
                                selected.filter { it.id != toggled.id }
                            } else {
                                selected + toggled
                            }
                        }
                    )
                }
            }
            KDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KSecondaryButton(
                    modifier = Modifier.weight(1f),
                    text = "Odustani",
                    height = 48.dp,
                    onClick = onCancel
                )
                KPrimaryButton(
                    modifier = Modifier.weight(1f),
                    text = "Spremi",
                    background = VendorAccent,
                    height = 48.dp,
                    onClick = { onSubmit(selected) }
                )
            }
        }
    }
}

/** One category row and, when expanded, its subcategories indented below it. */
@Composable
private fun CategoryNode(
    category: Category,
    level: Int,
    selected: List<Category>,
    onToggle: (Category) -> Unit,
) {
    var expanded by remember(category.id) { mutableStateOf(false) }
    val checked = selected.any { it.id == category.id }
    val hasChildren = category.childrenData.isNotEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(category) }
            .padding(start = (16 + level * 22).dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryCheckbox(checked)
        KarikaText(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp),
            text = category.name,
            color = KarikaUiColors.Ink,
            textSize = if (level == 0) 15.sp else 14.sp,
            lineHeight = 19.sp,
            fontWeight = if (checked || level == 0) FontWeight.W600 else FontWeight.W400
        )
        if (hasChildren) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { expanded = !expanded },
                contentAlignment = Alignment.Center
            ) {
                KIcon(
                    modifier = Modifier.rotate(if (expanded) 180f else 0f),
                    icon = vectorResource(Res.drawable.ic_k_chevron_down),
                    tint = KarikaUiColors.Muted,
                    size = 18.dp
                )
            }
        } else {
            Spacer(Modifier.height(1.dp))
        }
    }
    if (expanded) {
        category.childrenData.forEach { child ->
            CategoryNode(category = child, level = level + 1, selected = selected, onToggle = onToggle)
        }
    }
}

@Composable
private fun CategoryCheckbox(checked: Boolean) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(shape)
            .background(if (checked) VendorAccent else KarikaColors.White)
            .border(2.dp, if (checked) VendorAccent else KarikaUiColors.Subtle, shape),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            KIcon(icon = vectorResource(Res.drawable.ic_k_check), tint = KarikaColors.White, size = 14.dp)
        }
    }
}
