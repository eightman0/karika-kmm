package karika.distribucija.ba.ui.view.distributer.profile

import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import karika.distribucija.ba.domain.HttpClientProvider.profileImage
import karika.distribucija.ba.domain.api.DashRepository
import karika.distribucija.ba.domain.model.EventType
import karika.distribucija.ba.domain.model.KarikaUnit
import karika.distribucija.ba.domain.model.NotificationPreferences
import karika.distribucija.ba.domain.model.RefType
import karika.distribucija.ba.domain.model.ResultState
import karika.distribucija.ba.ui.common.CommonComponent
import karika.distribucija.ba.ui.common.state.KarikaStateHolder
import karika.distribucija.ba.ui.view.shop.profile.account.ContactChangeController
import karika.distribucija.ba.util.KarikaConstants
import kotlinx.coroutines.launch

class ProfileComponent(componentContext: ComponentContext, stateHolder: KarikaStateHolder) :
    CommonComponent(componentContext, stateHolder) {

    val deleteAccount = mutableStateOf(false)
    val customerRegions = mutableStateOf(
        stateHolder.vendorSpecificHandler.vendorDetails.value.targetCustomerRegion
            ?.replace("|", "")
            ?.trim()
            ?.split(",")
            ?.map { KarikaUnit(label = it, it) }
            ?: emptyList()
    )
    val customerGroups = mutableStateOf(
        stateHolder.vendorSpecificHandler.vendorDetails.value.b2bTargetCustomerGroup
            ?.replace("|", "")
            ?.trim()
            ?.split(",")
            ?.map { KarikaUnit(label = it, unit = it) }
            ?: emptyList()
    )

    val companyName =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.publicName ?: "")
    val aboutUs =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.about ?: "")
    val companyId =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorId ?: "")
    val companyPdv =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorPdvBroj ?: "")
    val companyEntity = mutableStateOf(
        KarikaConstants.entries.find { it.id.toString() == stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorEntitet }?.name
            ?: ""
    )
    val companyCanton =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorKanton ?: "")
    val companyCity =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorGrad ?: "")
    val companyMunicipality =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorOpicina ?: "")
    val companyPhone =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorPhone ?: "")

    val companyViberPhone =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.viberNumber?.trim() ?: "")
    val email =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.email ?: "")

    val minOrderAmount =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.minOrderAmount ?: "")
    val bankAccountNumber =
        mutableStateOf(
            stateHolder.vendorSpecificHandler.vendorDetails.value.bankAccountNumber ?: ""
        )
    val contactName =
        mutableStateOf(stateHolder.vendorSpecificHandler.vendorDetails.value.name ?: "")

    val companyLogo =
        mutableStateOf(
            Triple<String, String, Any?>(
                "",
                "",
                profileImage(stateHolder.vendorSpecificHandler.vendorDetails.value.companyLogo)
            )
        )
    val companyBanner =
        mutableStateOf(
            Triple<String, String, Any?>(
                "",
                "",
                profileImage(stateHolder.vendorSpecificHandler.vendorDetails.value.companyBanner)
            )
        )

    val changePassSheet = mutableStateOf(false)
    val contactChange = ContactChangeController(
        this,
        initialPhone = { companyPhone.value },
        onPhoneChanged = {
            stateHolder.vendorSpecificHandler.getVendorDetails()
            companyPhone.value = stateHolder.vendorSpecificHandler.vendorDetails.value.b2bVendorPhone ?: companyPhone.value
        }
    )

    val emailNotifications = mutableStateOf(true)
    val viberNotifications = mutableStateOf(true)
    val pushNotifications = mutableStateOf(true)

    init {
        contactChange.load()
        loadNotificationPreferences()
    }

    private fun loadNotificationPreferences() {
        scope.launch {
            userRepository.getNotificationPreferences().collect { result ->
                if (result is ResultState.Success) {
                    emailNotifications.value = result.data.email
                    viberNotifications.value = result.data.viber
                    pushNotifications.value = result.data.push
                }
            }
        }
    }

    private fun saveNotificationPreferences() {
        scope.launch {
            userRepository.updateNotificationPreferences(
                NotificationPreferences(
                    email = emailNotifications.value,
                    viber = viberNotifications.value,
                    push = pushNotifications.value
                )
            ).collect { result ->
                if (result is ResultState.Error) {
                    showMessage(result.message)
                }
            }
        }
    }

    fun changePass(oldPass: String, newPass: String) {
        scope.launch {
            userRepository.changePass(oldPass, newPass)
                .collect { result ->
                    when (result) {
                        is ResultState.Loading -> showLoader()
                        is ResultState.Success -> {
                            hideLoader()
                            showMessage(result.data)

                            logEvent(
                                eventType = EventType.CUSTOMER_PASSWORD_CHANGE,
                                refType = RefType.USER_LOGIN
                            )
                        }

                        is ResultState.Error -> {
                            hideLoader()
                            showMessage(result.message)
                        }
                    }
                }
        }
    }

    fun updateProfile() {
        if (bankAccountNumber.value.isNotEmpty() && bankAccountNumber.value.length != 16) {
            showMessage("Broj računa mora imati 16 cifara.")
            return
        }

        saveNotificationPreferences()

        scope.launch {
            DashRepository()
                .updateProfile(
                    phone = companyPhone.value,
                    groupCustomers = customerGroups.value.joinToString(separator = ",") { "|${it.unit()}|" }
                        .trimIndent(),
                    groupRegions = customerRegions.value.joinToString(separator = ",") { "|${it.unit()}|" }
                        .trimIndent(),
                    name = contactName.value,
                    minOrderAmount = minOrderAmount.value,
                    bankAccountNumber = bankAccountNumber.value,
                    logo = if (companyLogo.value.first == "NEW") Pair(
                        companyLogo.value.second,
                        companyLogo.value.third as? ByteArray ?: return@launch
                    ) else null,
                    banner = if (companyBanner.value.first == "NEW") Pair(
                        companyBanner.value.second,
                        companyBanner.value.third as? ByteArray ?: return@launch
                    ) else null,
                    viberNumber = companyViberPhone.value.ifBlank { " " },
                    about = aboutUs.value
                )
                .collect { result ->
                    when (result) {
                        is ResultState.Loading -> showLoader()
                        is ResultState.Success -> {
                            hideLoader()
                            showMessage("Informacije profila su sačuvane.")
                            stateHolder.vendorSpecificHandler.getVendorDetails()
                        }

                        is ResultState.Error -> {
                            hideLoader()
                            showMessage(result.message)
                        }
                    }
                }
        }
    }

    fun pickImage(value: Int) {
        stateHolder.handler.pickPhoto { name, data ->
            if (value == 1) {
                companyLogo.value = Triple("NEW", name, data)
                return@pickPhoto
            }

            companyBanner.value = Triple("NEW", name, data)
        }
    }

    fun deleteAccount() {
        scope.launch {
            userRepository.deleteAccount()
                .collect { result ->
                    when (result) {
                        is ResultState.Loading -> showLoader()
                        is ResultState.Success -> {
                            hideLoader()
                            scope.launch {
                                deleteUser()
                            }
                        }

                        is ResultState.Error -> {
                            hideLoader()
                            showMessage(result.message)
                        }
                    }
                }
        }
    }
}