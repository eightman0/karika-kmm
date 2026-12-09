package karika.distribucija.ba.ui.view.distributer.products.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import karika.distribucija.ba.ui.components.KPrimaryButton
import karika.distribucija.ba.ui.components.KSecondaryButton
import karika.distribucija.ba.ui.components.KTextField
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import karika.distribucija.ba.ui.components.KIcon
import karikav2.composeapp.generated.resources.Res
import karikav2.composeapp.generated.resources.ic_k_chevron_down
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import karika.distribucija.ba.ui.components.KFieldLabel
import karika.distribucija.ba.ui.components.KarikaColors
import karika.distribucija.ba.ui.components.KarikaText
import karika.distribucija.ba.ui.components.KarikaUiColors
import karika.distribucija.ba.ui.components.karikaFonts
import karika.distribucija.ba.ui.view.distributer.VendorAccent
import karika.distribucija.ba.ui.view.distributer.VendorAccentSoft

/**
 * Description field with a formatting toolbar fixed above it: normal/H1–H3, bold, italic, underline and lists. [value] holds HTML, as the shop expects it. [maxLength] counts the visible text.
 */
@OptIn(ExperimentalRichTextApi::class)
@Composable
fun RichTextField(
    label: String,
    value: MutableState<String>,
    maxLength: Int,
    modifier: Modifier = Modifier,
    minHeight: Dp = 120.dp,
) {
    val state = rememberRichTextState()
    val bringIntoView = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    // The HTML this field last wrote or loaded, so its own edits are not loaded back
    var lastHtml by remember { mutableStateOf<String?>(null) }
    var length by remember { mutableStateOf(0) }
    var showLink by remember { mutableStateOf(false) }

    // Loads text that arrives from outside (the product loading, AI fill)
    LaunchedEffect(value.value) {
        if (value.value != lastHtml) {
            state.setHtml(value.value)
            lastHtml = value.value
            length = state.annotatedString.text.length
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.annotatedString }.collect { text ->
            if (lastHtml == null) return@collect
            if (text.text.length > maxLength) {
                // Over the limit: put back the last accepted text
                state.setHtml(lastHtml ?: "")
                return@collect
            }
            val html = if (text.text.isBlank()) "" else state.toHtml()
            length = text.text.length
            lastHtml = html
            value.value = html
        }
    }

    val shape = RoundedCornerShape(12.dp)
    Column(modifier = modifier.fillMaxWidth()) {
        KFieldLabel(text = label)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(KarikaColors.White)
                .border(BorderStroke(1.dp, KarikaUiColors.Border), shape)
        ) {
            Toolbar(state, onLink = { showLink = true })
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                BasicRichTextEditor(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bringIntoView)
                        .onFocusChanged {
                            if (it.isFocused) {
                                scope.launch {
                                    // Wait for the keyboard to resize the screen, then scroll the field into view
                                    delay(300)
                                    bringIntoView.bringIntoView()
                                }
                            }
                        },
                    state = state,
                    textStyle = TextStyle(
                        color = KarikaUiColors.Ink,
                        fontSize = 15.sp,
                        fontFamily = karikaFonts()
                    ),
                    cursorBrush = SolidColor(VendorAccent)
                )
            }
        }
        if (showLink) {
            LinkDialog(state = state, onDismiss = { showLink = false })
        }
        KarikaText(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 4.dp),
            text = "$length/$maxLength",
            color = if (length >= maxLength) KarikaUiColors.Red else KarikaUiColors.Subtle,
            textSize = 12.sp,
            textAlign = TextAlign.End
        )
    }
}

@OptIn(ExperimentalRichTextApi::class)
@Composable
private fun Toolbar(state: RichTextState, onLink: () -> Unit) {
    val style = state.currentSpanStyle
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KarikaUiColors.Field)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeadingDropdown(state)
            ToolButton(
                label = "B",
                active = style.fontWeight == FontWeight.Bold,
                textStyle = TextStyle(fontWeight = FontWeight.W800)
            ) { state.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold)) }
            ToolButton(
                label = "I",
                active = style.fontStyle == FontStyle.Italic,
                textStyle = TextStyle(fontStyle = FontStyle.Italic)
            ) { state.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic)) }
            ToolButton(
                label = "U",
                active = style.textDecoration?.contains(TextDecoration.Underline) == true,
                textStyle = TextStyle(textDecoration = TextDecoration.Underline)
            ) { state.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline)) }
            ToolButton(label = "•", active = state.isUnorderedList) { state.toggleUnorderedList() }
            ToolButton(label = "1.", active = state.isOrderedList) { state.toggleOrderedList() }
            ToolButton(label = "Link", active = state.isLink, wide = true, onClick = onLink)
        }
        Box(Modifier.fillMaxWidth().size(1.dp).background(KarikaUiColors.Line))
    }
}

@Composable
private fun ToolButton(
    label: String,
    active: Boolean,
    textStyle: TextStyle = TextStyle.Default,
    wide: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .width(if (wide) 52.dp else 36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) VendorAccentSoft else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        KarikaText(
            text = label,
            color = if (active) VendorAccent else KarikaUiColors.Ink,
            textSize = 15.sp,
            fontWeight = textStyle.fontWeight ?: FontWeight.W600,
            fontStyle = textStyle.fontStyle ?: FontStyle.Normal,
            decoration = textStyle.textDecoration ?: TextDecoration.None
        )
    }
}

/** Adds, changes or removes a link on the selected text (or inserts a new one at the cursor). */
@OptIn(ExperimentalRichTextApi::class)
@Composable
private fun LinkDialog(state: RichTextState, onDismiss: () -> Unit) {
    val editing = remember { state.isLink }
    val needsText = remember { !editing && state.selection.collapsed }
    var url by remember { mutableStateOf(if (editing) state.selectedLinkUrl.orEmpty() else "") }
    var text by remember { mutableStateOf("") }
    val valid = url.isNotBlank() && (!needsText || text.isNotBlank())

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(KarikaColors.White)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            KarikaText(
                text = if (editing) "Izmijeni link" else "Dodaj link",
                color = KarikaUiColors.Ink,
                textSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.W700
            )
            if (needsText) {
                Column {
                    KFieldLabel(text = "Tekst linka")
                    KTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "Tekst koji se prikazuje",
                        cursorColor = VendorAccent
                    )
                }
            }
            Column {
                KFieldLabel(text = "Adresa (URL)")
                KTextField(
                    value = url,
                    onValueChange = { url = it.trim() },
                    placeholder = "https://",
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                    cursorColor = VendorAccent
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (editing) {
                    KSecondaryButton(
                        modifier = Modifier.weight(1f),
                        text = "Ukloni",
                        textColor = KarikaUiColors.Red,
                        height = 48.dp
                    ) {
                        state.removeLink()
                        onDismiss()
                    }
                } else {
                    KSecondaryButton(
                        modifier = Modifier.weight(1f),
                        text = "Odustani",
                        height = 48.dp,
                        onClick = onDismiss
                    )
                }
                KPrimaryButton(
                    modifier = Modifier.weight(1f),
                    text = if (editing) "Spasi" else "Dodaj",
                    background = VendorAccent,
                    enabled = valid,
                    height = 48.dp
                ) {
                    val link = normalizeUrl(url)
                    when {
                        editing -> state.updateLink(link)
                        needsText -> state.addLink(text = text, url = link)
                        else -> state.addLinkToSelection(link)
                    }
                    onDismiss()
                }
            }
        }
    }
}

private fun normalizeUrl(url: String): String {
    val known = listOf("http://", "https://", "mailto:", "tel:")
    return if (known.any { url.startsWith(it, ignoreCase = true) }) url else "https://$url"
}

private val headingOptions = listOf(
    HeadingStyle.Normal to "Normal",
    HeadingStyle.H1 to "Naslov 1",
    HeadingStyle.H2 to "Naslov 2",
    HeadingStyle.H3 to "Naslov 3",
)

/** Paragraph style picker: normal text or a heading, shown as the current style with a chevron. */
@OptIn(ExperimentalRichTextApi::class)
@Composable
private fun HeadingDropdown(state: RichTextState) {
    var open by remember { mutableStateOf(false) }
    val current = state.currentHeadingStyle
    val label = headingOptions.firstOrNull { it.first == current }?.second ?: "Normal"

    Box {
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (current != HeadingStyle.Normal) VendorAccentSoft else Color.Transparent)
                .clickable { open = true }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KarikaText(
                text = label,
                color = if (current != HeadingStyle.Normal) VendorAccent else KarikaUiColors.Ink,
                textSize = 14.sp,
                fontWeight = FontWeight.W600,
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            KIcon(
                icon = vectorResource(Res.drawable.ic_k_chevron_down),
                tint = KarikaUiColors.Muted,
                size = 16.dp
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(12.dp),
            containerColor = KarikaColors.White
        ) {
            headingOptions.forEach { (style, name) ->
                DropdownMenuItem(
                    onClick = {
                        state.setHeadingStyle(style)
                        open = false
                    },
                    text = {
                        KarikaText(
                            text = name,
                            color = if (style == current) VendorAccent else KarikaUiColors.Ink,
                            textSize = when (style) {
                                HeadingStyle.H1 -> 20.sp
                                HeadingStyle.H2 -> 18.sp
                                HeadingStyle.H3 -> 16.sp
                                else -> 15.sp
                            },
                            fontWeight = if (style == HeadingStyle.Normal) FontWeight.W400 else FontWeight.W700
                        )
                    }
                )
            }
        }
    }
}
