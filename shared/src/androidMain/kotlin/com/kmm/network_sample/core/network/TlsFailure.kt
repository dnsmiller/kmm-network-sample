package com.kmm.network_sample.core.network

import javax.net.ssl.SSLPeerUnverifiedException
import javax.net.ssl.SSLHandshakeException as PlatformHandshakeException

internal actual fun Throwable.isTlsFailure(): Boolean =
    this is PlatformHandshakeException || this is SSLPeerUnverifiedException
