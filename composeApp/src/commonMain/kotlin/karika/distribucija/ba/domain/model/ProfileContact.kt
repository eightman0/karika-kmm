package karika.distribucija.ba.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ContactChangeEmailRequest(
    val newEmail: String,
    val currentPassword: String
)

@Serializable
data class ContactChangePhoneRequest(
    val phone: String,
    val currentPassword: String
)

/** State of the e-mail / phone of the account (`GET profile/contact`). */
@Serializable
data class ProfileContact(
    val email: String? = null,
    val pendingEmail: String? = null,
    val pendingExpiresAt: String? = null,
    val canChangeEmail: Boolean = true,
    val canChangePhone: Boolean = false,
    val phone: String? = null
)

@Serializable
data class ProfileContactResponse(
    val status: Boolean? = null,
    val message: String? = null,
    val code: String? = null,
    val errors: Map<String, List<String>>? = null,
    val data: ProfileContact? = null
)

/** Outcome of a change call: a success message, or an error with the field it belongs under. */
data class ContactChangeOutcome(
    val message: String,
    val contact: ProfileContact? = null
)

class ContactChangeException(
    override val message: String,
    val code: String? = null,
    val field: String? = null,
    val unauthorized: Boolean = false
) : Exception(message)
