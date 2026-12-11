package karika.distribucija.ba.domain.api

import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import karika.distribucija.ba.domain.HttpClientProvider
import karika.distribucija.ba.domain.HttpClientProvider.url
import karika.distribucija.ba.domain.HttpClientProvider.urlV1
import karika.distribucija.ba.domain.model.Blog
import karika.distribucija.ba.domain.model.ChangePasswordRequest
import karika.distribucija.ba.domain.model.ChangePasswordResponse
import karika.distribucija.ba.domain.model.Config
import karika.distribucija.ba.domain.model.ContactChangeEmailRequest
import karika.distribucija.ba.domain.model.ContactChangeException
import karika.distribucija.ba.domain.model.ContactChangeOutcome
import karika.distribucija.ba.domain.model.ContactChangePhoneRequest
import karika.distribucija.ba.domain.model.ProfileContactResponse
import karika.distribucija.ba.domain.model.ForgotPasswordRequest
import karika.distribucija.ba.domain.model.NotificationPreferences
import karika.distribucija.ba.domain.model.NotificationPreferencesResponse
import karika.distribucija.ba.domain.model.ResultState
import karika.distribucija.ba.domain.model.UpdateCustomerRequest
import karika.distribucija.ba.domain.model.UpdateNotificationPreferencesRequest
import karika.distribucija.ba.domain.model.UserDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

internal class UserApi {
    suspend fun get(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(
            url("customers/me")
        )
    }

    suspend fun put(userDetails: UpdateCustomerRequest): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.put(
            url("customers/me")
        ) {
            setBody(userDetails)
        }
    }

    suspend fun blogs(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(
            url("blogs/list")
        )
    }

    suspend fun blog(id: String): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(
            url("blogs/one/$id")
        )
    }

    suspend fun config(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(
            url("mobile/config")
        )
    }

    suspend fun forgotPass(email: String): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.post(
            urlV1("auth/reset-password")
        ) {
            setBody(
                ForgotPasswordRequest(
                    email = email,
                    template = "email_reset"
                )
            )
        }
    }

    suspend fun change(old: String, new: String): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.post(
            urlV1("auth/change-password")
        ) {
            header(HttpHeaders.Accept, "application/json")
            setBody(ChangePasswordRequest(old, new, new))
        }
    }

    suspend fun profileContact(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(urlV1("profile/contact")) {
            header(HttpHeaders.Accept, "application/json")
        }
    }

    suspend fun changeEmail(newEmail: String, password: String): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.post(urlV1("profile/email-change")) {
            header(HttpHeaders.Accept, "application/json")
            setBody(ContactChangeEmailRequest(newEmail, password))
        }
    }

    suspend fun resendEmailChange(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.post(urlV1("profile/email-change/resend")) {
            header(HttpHeaders.Accept, "application/json")
        }
    }

    suspend fun cancelEmailChange(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.delete(urlV1("profile/email-change")) {
            header(HttpHeaders.Accept, "application/json")
        }
    }

    suspend fun changePhone(phone: String, password: String): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.post(urlV1("profile/phone")) {
            header(HttpHeaders.Accept, "application/json")
            setBody(ContactChangePhoneRequest(phone, password))
        }
    }

    suspend fun deleteAccount(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(
            url("mobile/customer/me/delete")
        )
    }

    suspend fun notificationPreferences(): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.get(
            url("mobile/customer/notification-preferences")
        )
    }

    suspend fun updateNotificationPreferences(
        request: UpdateNotificationPreferencesRequest
    ): Result<HttpResponse> = runCatching {
        return@runCatching HttpClientProvider.client.put(
            url("mobile/customer/notification-preferences")
        ) {
            setBody(request)
        }
    }
}

class UserRepository internal constructor() {
    fun get(): Flow<ResultState<UserDetails>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .get()
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<UserDetails>()))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun put(userDetails: UpdateCustomerRequest): Flow<ResultState<String>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .put(userDetails)
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(""))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun blogs(): Flow<ResultState<List<Blog>>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .blogs()
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<List<Blog>>() ))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun blog(id: String): Flow<ResultState<Blog>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .blog(id)
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<Blog>() ))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun config(): Flow<ResultState<Config>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .config()
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<Config>() ))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun forgotPass(email: String): Flow<ResultState<String>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .forgotPass(email)
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(
                    ResultState.Success(
                        "Ako postoji nalog povezan sa '$email', dobićete e-poruku sa vezom za resetovanje Vaše lozinke."
                    )
                )
            } else {
                emit(
                    ResultState.Error("Ako postoji nalog povezan sa '$email', dobićete e-poruku sa vezom za resetovanje Vaše lozinke.")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun changePass(old: String, new: String): Flow<ResultState<String>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .change(old, new)
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                val body = response.body<ChangePasswordResponse>()
                if (body.message == "The old password is incorrect.") {
                    emit(ResultState.Success("Stara lozinka je pogrešna!"))
                    return@flow
                }

                if (body.status == "true") {
                    emit(ResultState.Success("Lozinka uspješno promijenjena!"))
                    return@flow
                }
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )

            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun deleteAccount(): Flow<ResultState<String>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .deleteAccount()
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<String>() ))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun getNotificationPreferences(): Flow<ResultState<NotificationPreferences>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .notificationPreferences()
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<NotificationPreferencesResponse>().notificationPreferences))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun updateNotificationPreferences(
        preferences: NotificationPreferences
    ): Flow<ResultState<NotificationPreferences>> = flow {
        emit(ResultState.Loading)
        try {
            val response = UserApi()
                .updateNotificationPreferences(UpdateNotificationPreferencesRequest(preferences))
                .getOrNoInternet()
            if (response.status == HttpStatusCode.OK) {
                emit(ResultState.Success(response.body<NotificationPreferencesResponse>().notificationPreferences))
            } else {
                emit(
                    ResultState.Error("Došlo je do greške. Pokušajte ponovo!")
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultState.Error(e.message))
        }
    }.flowOn(Dispatchers.Default)

    fun profileContact() = contactCall { UserApi().profileContact() }

    fun changeEmail(newEmail: String, password: String) =
        contactCall { UserApi().changeEmail(newEmail, password) }

    fun resendEmailChange() = contactCall { UserApi().resendEmailChange() }

    fun cancelEmailChange() = contactCall { UserApi().cancelEmailChange() }

    fun changePhone(phone: String, password: String) =
        contactCall { UserApi().changePhone(phone, password) }

    /** Reads the body on every status: the server sends a ready Bosnian message and the field for errors. */
    private fun contactCall(call: suspend () -> Result<HttpResponse>): Flow<ContactState> = flow {
        emit(ContactState.Loading)
        try {
            val response = call().getOrNoInternet()
            val body = runCatching { response.body<ProfileContactResponse>() }.getOrNull()
            if (response.status == HttpStatusCode.OK && body?.status != false) {
                emit(ContactState.Done(ContactChangeOutcome(body?.message.orEmpty(), body?.data)))
            } else {
                val field = body?.errors?.keys?.firstOrNull()
                emit(
                    ContactState.Failed(
                        ContactChangeException(
                            message = body?.errors?.values?.firstOrNull()?.firstOrNull()
                                ?: if (response.status.value >= 500 && body?.code == null) {
                                    // Unhandled server exception ("Server Error"): not a text for the user
                                    "Usluga je privremeno nedostupna. Pokušajte ponovo kasnije."
                                } else {
                                    body?.message?.takeIf { it.isNotBlank() }
                                }
                                ?: "Došlo je do greške. Pokušajte ponovo!",
                            code = body?.code,
                            field = field,
                            unauthorized = response.status == HttpStatusCode.Unauthorized
                        )
                    )
                )
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ContactState.Failed(ContactChangeException(e.message ?: "Došlo je do greške. Pokušajte ponovo!")))
        }
    }.flowOn(Dispatchers.Default)
}

sealed interface ContactState {
    data object Loading : ContactState
    data class Done(val outcome: ContactChangeOutcome) : ContactState
    data class Failed(val error: ContactChangeException) : ContactState
}
