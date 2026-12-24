package com.kmm.network_sample.core.network

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val BASE_URL = "https://pokeapi.co/"
private const val CONNECT_TIMEOUT_MS = 10_000L
private const val SOCKET_TIMEOUT_MS = 15_000L
private const val REQUEST_TIMEOUT_MS = 30_000L

internal fun createPokemonClient(engine: HttpClientEngine? = null): HttpClient =
    if (engine == null) {
        HttpClient { configurePokemonApi() }
    } else {
        HttpClient(engine) { configurePokemonApi() }
    }

private fun HttpClientConfig<*>.configurePokemonApi() {
    expectSuccess = true
    defaultRequest { url(BASE_URL) }
    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
        socketTimeoutMillis = SOCKET_TIMEOUT_MS
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
    }
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    HttpResponseValidator {
        handleResponseExceptionWithRequest { exception, _ ->
            throw ErrorConverter.mapToFailureException(exception)
        }
    }
}

internal fun createKtorfit(client: HttpClient): Ktorfit =
    Ktorfit.Builder().baseUrl(BASE_URL).httpClient(client).build()
