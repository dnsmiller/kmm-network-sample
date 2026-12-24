package com.kmm.network_sample.core.error_handling

import com.kmm.network_sample.core.network.DeserializationException
import com.kmm.network_sample.core.network.ExternalAppNotFoundException
import com.kmm.network_sample.core.network.NoInternetException
import com.kmm.network_sample.core.network.NoServerResponseException
import com.kmm.network_sample.core.network.SSLHandshakeException
import com.kmm.network_sample.core.network.ServerException

class ErrorMessageFactory {
    fun getMessage(throwable: Throwable): String = when (throwable) {
        is ServerException -> "Request failed (HTTP ${throwable.statusCode}). Please try again later."
        is DeserializationException -> "Could not read the response from PokéAPI."
        is NoServerResponseException -> "The request timed out. Please try again."
        is NoInternetException -> "No internet connection."
        is SSLHandshakeException -> "Could not verify the secure connection. Check your date and time."
        is ExternalAppNotFoundException -> "No app is available to perform this action."
        else -> "Something went wrong. Please try again."
    }
}
