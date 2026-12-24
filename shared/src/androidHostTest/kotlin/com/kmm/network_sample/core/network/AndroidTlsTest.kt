package com.kmm.network_sample.core.network

import java.io.IOException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.test.Test
import kotlin.test.assertIs
import javax.net.ssl.SSLHandshakeException as PlatformHandshakeException

class AndroidTlsTest {
    @Test
    fun handshakeAndPeerVerificationAreNotOfflineErrors() {
        assertIs<SSLHandshakeException>(
            ErrorConverter.mapToFailureException(
                PlatformHandshakeException("TLS")
            )
        )
        val wrapped = IOException(SSLPeerUnverifiedException("certificate"))
        assertIs<SSLHandshakeException>(ErrorConverter.mapToFailureException(wrapped))
    }
}
