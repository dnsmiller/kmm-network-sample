package com.kmm.network_sample.core.network

import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorServerCertificateUntrusted
import kotlin.test.Test
import kotlin.test.assertIs

class DarwinTlsTest {
    @Test
    fun untrustedCertificateIsNotAnOfflineError() {
        val tls = NSError(NSURLErrorDomain, NSURLErrorServerCertificateUntrusted, null)
        val offline = NSError(NSURLErrorDomain, NSURLErrorNotConnectedToInternet, null)
        assertIs<SSLHandshakeException>(
            ErrorConverter.mapToFailureException(
                DarwinHttpRequestException(tls)
            )
        )
        assertIs<NoInternetException>(
            ErrorConverter.mapToFailureException(
                DarwinHttpRequestException(offline)
            )
        )
    }
}
