package com.kmm.network_sample.pokemons.data

import com.kmm.network_sample.core.coreModule
import com.kmm.network_sample.core.network.DeserializationException
import com.kmm.network_sample.core.network.NoInternetException
import com.kmm.network_sample.core.network.NoServerResponseException
import com.kmm.network_sample.core.network.ServerException
import com.kmm.network_sample.core.parseId
import com.kmm.network_sample.pokemons.domain.DetailedPokemon
import com.kmm.network_sample.pokemons.domain.Pokemon
import com.kmm.network_sample.pokemons.pokemonApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val BASE = "https://pokeapi.co/api/v2/pokemon"
internal const val LIST = """{"count":1,"results":[{"name":"pikachu","url":"$BASE/25/"}]}"""
internal const val DETAILS = """{"id":25,"name":"pikachu","height":4,"weight":60,"abilities":[]}"""

class PokemonApiTest {
    @Test
    fun ktor() = verifyResponses(LoadingType.KTOR)

    @Test
    fun ktorfit() = verifyResponses(LoadingType.KTORFIT)

    private fun verifyResponses(type: LoadingType) = runTest {
        val responses = listOf(
            LIST to HttpStatusCode.OK,
            DETAILS to HttpStatusCode.OK,
            """{"results":[]}""" to HttpStatusCode.OK,
            """{"results":[""" to HttpStatusCode.OK,
            "{}" to HttpStatusCode.NotFound,
            "{}" to HttpStatusCode.InternalServerError
        ).iterator()
        val engine = MockEngine {
            val (body, status) = responses.next()
            respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        withApi(type, engine) { api ->
            val pokemon = api.getPokemonList().results.single().toDomain()
            assertEquals(Pokemon("25", "pikachu"), pokemon)
            assertEquals(
                DetailedPokemon(
                    "25", "pikachu", 0.4, 6.0,
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/" +
                            "sprites/pokemon/other/official-artwork/25.png"
                ),
                api.getPokemonById(pokemon.id).toDomain()
            )
            assertEquals(emptyList(), api.getPokemonList(limit = 3).results)
            assertFailsWith<DeserializationException> { api.getPokemonList() }
            assertEquals(
                404,
                assertFailsWith<ServerException> { api.getPokemonById("9999") }.statusCode
            )
            assertEquals(500, assertFailsWith<ServerException> { api.getPokemonList() }.statusCode)

            val list = "$BASE?limit=100"
            assertEquals(
                listOf(list, "$BASE/25", "$BASE?limit=3", list, "$BASE/9999", list),
                engine.requestHistory.map { it.url.toString() }
            )
            engine.requestHistory.forEach { assertEquals(HttpMethod.Get, it.method) }
        }
    }

    @Test
    fun transportFailures() = runTest {
        for (type in LoadingType.entries) {
            val engine = MockEngine { request ->
                when (request.url.parameters["limit"]) {
                    "1" -> throw HttpRequestTimeoutException(request)
                    "2" -> throw ConnectTimeoutException("connection timed out")
                    "3" -> throw SocketTimeoutException("socket timed out")
                    "4" -> throw IOException("offline")
                    else -> throw CancellationException("cancelled")
                }
            }
            withApi(type, engine) { api ->
                for (limit in 1..3) {
                    assertFailsWith<NoServerResponseException> { api.getPokemonList(limit) }
                }
                assertFailsWith<NoInternetException> { api.getPokemonList(4) }
                assertFailsWith<CancellationException> { api.getPokemonList() }
            }
        }
    }

    @Test
    fun cancellingInFlightRequestStopsTransport() = runTest {
        for (type in LoadingType.entries) {
            val started = CompletableDeferred<Unit>()
            val stopped = CompletableDeferred<Unit>()
            val engine = MockEngine {
                started.complete(Unit)
                try {
                    awaitCancellation()
                } finally {
                    stopped.complete(Unit)
                }
            }
            withApi(type, engine) { api ->
                val job = async { api.getPokemonById("25") }
                started.await()
                job.cancelAndJoin()
                assertTrue(job.isCancelled)
                stopped.await()
            }
        }
    }

    @Test
    fun idComesFromThePokemonPath() {
        for (suffix in listOf("", "/", "?lang=en", "/?next=/42/#foo", "#section/1")) {
            assertEquals("25", parseId("$BASE/25$suffix"))
        }
        for (url in listOf(
            "",
            BASE,
            "$BASE/",
            "$BASE/0",
            "$BASE/-3",
            "$BASE/one",
            "$BASE/2147483648",
            "item/25/"
        )) {
            assertFailsWith<DeserializationException>(url) { parseId(url) }
        }
    }

    private suspend fun withApi(
        type: LoadingType,
        engine: MockEngine,
        block: suspend (PokemonApi) -> Unit
    ) {
        val app = koinApplication {
            modules(coreModule(), module { single<HttpClientEngine> { engine } })
        }
        try {
            val api = app.koin.pokemonApi(type)
            when (type) {
                LoadingType.KTOR -> assertIs<PokemonKtorApi>(api)
                LoadingType.KTORFIT -> assertIs<KtorfitPokemonAdapter>(api)
            }
            block(api)
        } finally {
            app.koin.get<HttpClient>().close()
            app.close()
            engine.close()
        }
    }
}
