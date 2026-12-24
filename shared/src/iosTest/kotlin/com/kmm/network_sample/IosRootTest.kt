package com.kmm.network_sample

import com.kmm.network_sample.di.allModules
import com.kmm.network_sample.pokemons.data.DETAILS
import com.kmm.network_sample.pokemons.data.LIST
import com.kmm.network_sample.pokemons.data.LoadingType
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.io.IOException
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class IosRootTest {
    @Test
    fun initializationIsIdempotent() {
        repeat(2) {
            val root = initIOSShared("invalid saved state")
            root.resume()
            var menu = false
            root.observe { menu = it.client == null }
            assertTrue(menu)
            root.close()
        }
    }

    @Test
    fun bothClientsRestoreRetryAndReleaseSubscriptions() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            for (type in LoadingType.entries) checkClient(type)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private suspend fun checkClient(type: LoadingType) {
        var offline = true
        val engine = MockEngine { request ->
            if (offline) throw IOException("offline")
            val json = when (request.url.encodedPath) {
                "/api/v2/pokemon" -> LIST
                "/api/v2/pokemon/25" -> DETAILS
                else -> error("Unexpected URL")
            }
            respond(json, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val app = koinApplication {
            modules(allModules() + module { single<HttpClientEngine> { engine } })
        }
        val screens = Channel<IosScreen>(Channel.UNLIMITED)
        val observe: (IosScreen) -> Unit = { screens.trySend(it) }
        var root = IosRoot(app.koin.get(), null)
        try {
            root.resume()
            var oldCalls = 0
            root.observe { oldCalls++ }
            root.observe(observe)
            assertNull(screens.receive().client)
            root.open(type)
            assertTrue(screens.receive().loading)
            assertEquals("No internet connection.", screens.receive().error)
            offline = false
            root.refresh()
            assertTrue(screens.receive().loading)
            val list = screens.receive()
            assertEquals(type, list.client)
            root.select(list.items.single())
            assertTrue(screens.receive().loading)
            val details = screens.receive()
            assertEquals("25", details.pokemon?.id)
            offline = true
            root.refresh()
            assertTrue(screens.receive().refreshing)
            val failed = screens.receive()
            assertEquals(details.pokemon, failed.pokemon)
            assertNotNull(failed.refreshError)
            offline = false
            root.refresh()
            assertTrue(screens.receive().refreshing)
            assertNull(screens.receive().refreshError)
            assertEquals(1, oldCalls)
            root.pause()
            val saved = root.saveState()
            root.stop()
            root.close()
            root = IosRoot(app.koin.get(), saved)
            root.observe(observe)
            root.resume()
            assertTrue(screens.receive().showingDetails)
            val restored = screens.receive()
            assertEquals(type, restored.client)
            assertEquals("25", restored.pokemon?.id)
            root.back()
            assertFalse(screens.receive().showingDetails)
            root.back()
            assertNull(screens.receive().client)
            root.close()
            assertTrue(screens.tryReceive().isFailure)
        } finally {
            root.close()
            app.koin.get<HttpClient>().close()
            app.close()
            engine.close()
        }
    }
}
