package com.kmm.network_sample.core.error_handling

import com.kmm.network_sample.core.network.DeserializationException
import com.kmm.network_sample.core.network.ExternalAppNotFoundException
import com.kmm.network_sample.core.network.NoInternetException
import com.kmm.network_sample.core.network.NoServerResponseException
import com.kmm.network_sample.core.network.SSLHandshakeException
import com.kmm.network_sample.core.network.ServerException
import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorMessageFactoryTest {
    private val messages = ErrorMessageFactory()

    @Test
    fun failuresHaveEnglishMessagesOnBothPlatforms() {
        val cases = listOf(
            NoInternetException(null) to "No internet connection.",
            NoServerResponseException(null) to "The request timed out. Please try again.",
            DeserializationException(null) to "Could not read the response from PokéAPI.",
            SSLHandshakeException(null) to "Could not verify the secure connection. Check your date and time.",
            ServerException(
                503,
                Exception()
            ) to "Request failed (HTTP 503). Please try again later.",
            ExternalAppNotFoundException(null) to "No app is available to perform this action.",
            Exception("Internal details") to "Something went wrong. Please try again."
        )
        for ((failure, expected) in cases) {
            assertEquals(expected, messages.getMessage(failure))
        }
    }
}
