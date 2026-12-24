package com.kmm.network_sample.pokemons.data

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import com.kmm.network_sample.core.coreModule
import com.kmm.network_sample.core.network.createPokemonClient
import com.kmm.network_sample.di.ComponentFactory
import com.kmm.network_sample.pokemons.ui.LoadState
import com.kmm.network_sample.pokemons.ui.PokemonsComponent
import com.kmm.network_sample.root.createRootComponent
import com.kmm.network_sample.root.ui.RootComponent
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonNavigationTest {
    @Test
    fun ktorNavigation() = verifyNavigation(LoadingType.KTOR)

    @Test
    fun ktorfitNavigation() = verifyNavigation(LoadingType.KTORFIT)

    private fun verifyNavigation(type: LoadingType) = runTest {
        val engine = navigationEngine()
        val client = createPokemonClient(engine)
        val app = koinApplication {
            modules(coreModule(), module {
                single { client }
                // Fail if opening or restoring a screen resolves the other client.
                when (type) {
                    LoadingType.KTOR -> single<KtorfitPokemonAdapter> { error("Unexpected Ktorfit client") }
                    LoadingType.KTORFIT -> single<PokemonKtorApi> { error("Unexpected Ktor client") }
                }
            })
        }
        val factory = app.koin.get<ComponentFactory>()
        val lifecycle = LifecycleRegistry()
        val restoredLifecycle = LifecycleRegistry()
        val state = StateKeeperDispatcher()
        val back = BackDispatcher()
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val root = factory.createRootComponent(DefaultComponentContext(lifecycle, state))
            lifecycle.resume()
            val menu =
                assertIs<RootComponent.Child.Main>(root.childStack.value.active.instance).component
            when (type) {
                LoadingType.KTOR -> menu.onKtorClick()
                LoadingType.KTORFIT -> menu.onKtorfitClick()
            }
            val list = assertIs<PokemonsComponent.Child.List>(root.activePokemonScreen()).component
            list.onPokemonClick(list.state.awaitData().single())
            root.checkDetails()
            val saved = state.save()
            lifecycle.destroy()

            val restored = factory.createRootComponent(
                DefaultComponentContext(
                    restoredLifecycle,
                    StateKeeperDispatcher(saved),
                    backHandler = back
                )
            )
            restoredLifecycle.resume()
            restored.checkDetails()
            assertTrue(back.back())
            assertIs<PokemonsComponent.Child.List>(restored.activePokemonScreen())
            assertTrue(back.back())
            assertIs<RootComponent.Child.Main>(restored.childStack.value.active.instance)
        } finally {
            lifecycle.destroy()
            restoredLifecycle.destroy()
            Dispatchers.resetMain()
            app.close()
            client.close()
            engine.close()
        }
    }

    private fun navigationEngine() = MockEngine { request ->
        val body = when (request.url.encodedPath) {
            "/api/v2/pokemon" -> LIST
            "/api/v2/pokemon/25" -> DETAILS
            else -> error("Unexpected request ${request.url}")
        }
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }

    private fun RootComponent.activePokemonScreen(): PokemonsComponent.Child {
        val section = assertIs<RootComponent.Child.Pokemons>(childStack.value.active.instance)
        return section.component.childStack.value.active.instance
    }

    private suspend fun RootComponent.checkDetails() {
        val details = assertIs<PokemonsComponent.Child.Details>(activePokemonScreen()).component
        assertEquals("25", details.state.awaitData().id)
    }

    private suspend fun <T> Value<LoadState<T>>.awaitData(): T {
        val finished = CompletableDeferred<Unit>()
        val subscription = subscribe { if (it != LoadState.Loading) finished.complete(Unit) }
        try {
            finished.await()
            return assertIs<LoadState.Data<T>>(value).value
        } finally {
            subscription.cancel()
        }
    }
}
