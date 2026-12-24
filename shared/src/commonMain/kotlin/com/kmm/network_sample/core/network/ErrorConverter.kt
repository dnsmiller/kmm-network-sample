package com.kmm.network_sample.core.network

import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Converts platform exceptions to [ApplicationException]s.
 */
object ErrorConverter {

    fun mapToFailureException(
        throwable: Throwable
    ): ApplicationException = when (throwable) {
        is CancellationException, is Error -> throw throwable
        is ApplicationException -> throwable
        is ResponseException -> ServerException(throwable.response.status.value, throwable)
        is SerializationException, is ContentConvertException, is NoTransformationFoundException ->
            DeserializationException(throwable)

        is SocketTimeoutException, is ConnectTimeoutException, is HttpRequestTimeoutException ->
            NoServerResponseException(throwable)

        is IOException -> when (val cause = throwable.cause) {
            is CancellationException -> throw cause
            is ApplicationException -> cause
            else -> if (throwable.isTlsFailure() || cause?.isTlsFailure() == true) {
                SSLHandshakeException(throwable)
            } else {
                NoInternetException(throwable)
            }
        }

        else -> UnknownException(throwable, throwable.message ?: "Unknown")
    }
}

internal expect fun Throwable.isTlsFailure(): Boolean
