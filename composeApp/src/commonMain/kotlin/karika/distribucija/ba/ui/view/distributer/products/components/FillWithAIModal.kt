package karika.distribucija.ba.ui.view.distributer.products.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import karika.distribucija.ba.ui.components.KFieldLabel
import karika.distribucija.ba.ui.components.KIcon
import karika.distribucija.ba.ui.components.KPrimaryButton
import karika.distribucija.ba.ui.components.KSecondaryButton
import karika.distribucija.ba.ui.components.KTextField
import karika.distribucija.ba.ui.components.KarikaColors
import karika.distribucija.ba.ui.components.KarikaText
import karika.distribucija.ba.ui.components.KarikaUiColors
import karika.distribucija.ba.ui.view.distributer.VendorAccent
import karika.distribucija.ba.ui.view.distributer.VendorAccentSoft
import karikav2.composeapp.generated.resources.Res
import karikav2.composeapp.generated.resources.ic_ai
import karikav2.composeapp.generated.resources.ic_k_close
import org.jetbrains.compose.resources.vectorResource

/** Asks for the product name and lets the AI fill in the rest of the product. */
@Composable
fun FillWithAIModal(
    value: String = "",
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf(value) }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .imePadding()
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(KarikaColors.White)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(VendorAccentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    KIcon(icon = vectorResource(Res.drawable.ic_ai), tint = VendorAccent, size = 24.dp)
                }
                Spacer(Modifier.weight(1f))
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
            Spacer(Modifier.height(14.dp))
            KarikaText(
                text = "Popuni sa KARIKA AI",
                color = KarikaUiColors.Ink,
                textSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.W700
            )
            Spacer(Modifier.height(6.dp))
            KarikaText(
                text = "Upiši naziv proizvoda, a opis i ostale podatke predlaže KARIKA AI.",
                color = KarikaUiColors.Muted,
                textSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(18.dp))
            KFieldLabel(text = "Naziv proizvoda", required = true, requiredColor = VendorAccent)
            KTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Naziv proizvoda",
                imeAction = ImeAction.Done,
                cursorColor = VendorAccent
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KSecondaryButton(
                    modifier = Modifier.weight(1f),
                    text = "Odustani",
                    height = 48.dp,
                    onClick = onCancel
                )
                KPrimaryButton(
                    modifier = Modifier.weight(1.4f),
                    text = "Popuni sa AI",
                    background = VendorAccent,
                    enabled = name.isNotBlank(),
                    height = 48.dp,
                    onClick = { onSubmit(name) }
                )
            }
        }
    }
}
