package karika.distribucija.ba.ui.view.shop.profile.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import karika.distribucija.ba.domain.model.ProfileContact
import karika.distribucija.ba.domain.api.ContactState
import karika.distribucija.ba.ui.common.CommonComponent
import karika.distribucija.ba.ui.components.KDivider
import karika.distribucija.ba.ui.components.KFieldLabel
import karika.distribucija.ba.ui.components.KPrimaryButton
import karika.distribucija.ba.ui.components.KSecondaryButton
import karika.distribucija.ba.ui.components.KTextField
import karika.distribucija.ba.ui.components.KarikaColors
import karika.distribucija.ba.ui.components.KarikaPasswordTextField
import karika.distribucija.ba.ui.components.KarikaText
import karika.distribucija.ba.ui.components.KarikaUiColors
import karika.distribucija.ba.ui.components.YSpacer16
import karika.distribucija.ba.ui.components.asState
import karika.distribucija.ba.ui.components.hideKeyboard
import kotlinx.coroutines.launch

enum class ContactKind { Email, Phone }

/**
 * Change of the account e-mail / phone with the current password (the profile contact API), shared by the
 * customer and the vendor profile. Fields of the server errors are shown under the matching input.
 */
class ContactChangeController(
    private val component: CommonComponent,
    private val initialPhone: () -> String = { "" },
    private val onPhoneChanged: () -> Unit = {},
) {
    val sheet = mutableStateOf<ContactKind?>(null)
    val contact = mutableStateOf<ProfileContact?>(null)
    val error = mutableStateOf("")
    val errorField = mutableStateOf("")
    /** The app-wide loader sits behind the sheet window, so the sheet shows its own. */
    val loading = mutableStateOf(false)

    fun load() {
        component.scope.launch {
            component.userRepository.profileContact().collect {
                if (it is ContactState.Done) contact.value = it.outcome.contact
            }
        }
    }

    fun phoneToEdit() = contact.value?.phone?.takeIf { it.isNotBlank() } ?: initialPhone()

    fun open(kind: ContactKind) {
        error.value = ""
        errorField.value = ""
        sheet.value = kind
    }

    fun close() {
        sheet.value = null
    }

    fun submit(value: String, password: String) {
        val kind = sheet.value ?: return
        val flow = when (kind) {
            ContactKind.Email -> component.userRepository.changeEmail(value.trim(), password)
            ContactKind.Phone -> component.userRepository.changePhone(value.trim(), password)
        }
        run(flow, onError = { field, message ->
            error.value = message
            errorField.value = field ?: if (kind == ContactKind.Email) "newEmail" else "phone"
        }) {
            sheet.value = null
            if (kind == ContactKind.Phone) onPhoneChanged()
        }
    }

    fun resend() = run(component.userRepository.resendEmailChange())

    fun cancelPending() = run(component.userRepository.cancelEmailChange())

    private fun run(
        flow: kotlinx.coroutines.flow.Flow<ContactState>,
        onError: ((String?, String) -> Unit)? = null,
        onDone: () -> Unit = {},
    ) {
        component.scope.launch {
            flow.collect { state ->
                when (state) {
                    is ContactState.Loading -> {
                        loading.value = true
                        component.showLoader()
                    }

                    is ContactState.Done -> {
                        loading.value = false
                        component.hideLoader()
                        state.outcome.contact?.let { contact.value = it } ?: load()
                        if (state.outcome.message.isNotBlank()) component.showMessage(state.outcome.message)
                        onDone()
                    }

                    is ContactState.Failed -> {
                        loading.value = false
                        component.hideLoader()
                        // 401 is handled globally (logout); everything else is shown ready
                        if (state.error.unauthorized) return@collect
                        if (onError != null && state.error.code != "rate_limited") {
                            onError(state.error.field, state.error.message)
                        } else {
                            component.showMessage(state.error.message)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactChangeSheet(controller: ContactChangeController) {
    val kind = controller.sheet.value ?: return
    val isEmail = kind == ContactKind.Email
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var value by remember(kind) {
        mutableStateOf(if (isEmail) "" else controller.phoneToEdit())
    }
    val password = remember(kind) { mutableStateOf("") }
    val passwordError = remember(kind) { mutableStateOf("") }
    val valueError = controller.error.value.takeIf { controller.errorField.value != "currentPassword" }.orEmpty()
    passwordError.value = controller.error.value.takeIf { controller.errorField.value == "currentPassword" }.orEmpty()
    val valid = password.value.isNotEmpty() &&
            if (isEmail) value.contains("@") && value.contains(".") else value.filter { it.isDigit() }.length >= 8

    ModalBottomSheet(
        modifier = Modifier.padding(top = 100.dp),
        onDismissRequest = { controller.close() },
        sheetState = sheetState,
        containerColor = KarikaColors.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = KarikaUiColors.Border, width = 40.dp, height = 4.dp)
        }
    ) {
        Box {
        Column(modifier = Modifier.hideKeyboard()) {
            KarikaText(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                text = if (isEmail) "Promijeni email adresu" else "Promijeni broj telefona",
                color = KarikaUiColors.Ink,
                textSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.W700
            )
            YSpacer16()
            KDivider()
            YSpacer16()
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                if (isEmail) {
                    KarikaText(
                        text = "Na novu adresu šaljemo vezu za potvrdu (važi 60 minuta). Prijava ostaje na trenutnoj adresi dok je ne potvrdite.",
                        color = KarikaUiColors.Muted,
                        textSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    YSpacer16()
                }
                KFieldLabel(text = if (isEmail) "Nova email adresa" else "Novi broj telefona")
                KTextField(
                    value = value,
                    onValueChange = { value = it.trim(); controller.error.value = "" },
                    placeholder = if (isEmail) "ime@firma.ba" else "061 234 567",
                    keyboardType = if (isEmail) KeyboardType.Email else KeyboardType.Phone,
                    isError = valueError.isNotEmpty()
                )
                if (valueError.isNotEmpty()) {
                    KarikaText(
                        modifier = Modifier.padding(top = 6.dp),
                        text = valueError,
                        color = KarikaUiColors.Red,
                        textSize = 12.sp
                    )
                }
                YSpacer16()
                KFieldLabel(text = "Trenutna lozinka")
                KarikaPasswordTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = password,
                    placeholder = "Trenutna lozinka",
                    imeAction = ImeAction.Done,
                    error = passwordError,
                    onValueChange = { controller.error.value = "" }
                )
            }
            YSpacer16()
            KDivider()
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KSecondaryButton(modifier = Modifier.weight(1f), text = "Zatvori") {
                    keyboard?.hide()
                    controller.close()
                }
                KPrimaryButton(modifier = Modifier.weight(1f), text = "Potvrdi", enabled = valid && !controller.loading.value) {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    controller.submit(value, password.value)
                }
            }
        }
        if (controller.loading.value) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(KarikaColors.White.copy(alpha = 0.7f))
                    .pointerInput(Unit) {},
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = KarikaUiColors.Pink)
            }
        }
        }
    }
}

/** Notice for a change that waits for the e-mail link, with resend and cancel. */
@Composable
fun PendingEmailNotice(controller: ContactChangeController, modifier: Modifier = Modifier) {
    val pending = controller.contact.value?.pendingEmail ?: return
    Column(
        modifier = modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        KarikaText(
            text = "Čeka potvrdu: $pending",
            color = KarikaUiColors.Ink,
            textSize = 14.sp,
            fontWeight = FontWeight.W600
        )
        KarikaText(
            text = "Otvorite vezu iz poruke poslane na novu adresu. Do tada se prijavljujete trenutnom adresom.",
            color = KarikaUiColors.Muted,
            textSize = 12.5.sp,
            lineHeight = 17.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KSecondaryButton(modifier = Modifier.weight(1f), text = "Otkaži", height = 44.dp) { controller.cancelPending() }
            KPrimaryButton(modifier = Modifier.weight(1f), text = "Pošalji ponovo", height = 44.dp) { controller.resend() }
        }
    }
}
