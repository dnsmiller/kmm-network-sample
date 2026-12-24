package com.kmm.network_sample

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.pause
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.stop
import com.arkivanov.essenty.statekeeper.SerializableContainer
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import com.kmm.network_sample.core.network.NoInternetException
import com.kmm.network_sample.di.ComponentFactory
import com.kmm.network_sample.di.allModules
import com.kmm.network_sample.pokemons.data.LoadingType
import com.kmm.network_sample.pokemons.domain.DetailedPokemon
import com.kmm.network_sample.pokemons.domain.Pokemon
import com.kmm.network_sample.pokemons.ui.LoadState
import com.kmm.network_sample.pokemons.ui.PokemonsComponent
import com.kmm.network_sample.root.createRootComponent
import com.kmm.network_sample.root.ui.RootComponent
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import platform.Foundation.NSProcessInfo
import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class)
private val iosKoin by lazy {
    val koin = startKoin { modules(allModules()) }.koin
    // XCUITest can fail one request without changing connectivity for the host or other apps.
    if (Platform.isDebugBinary && NSProcessInfo.processInfo.environment["SIMULATOR_UDID"] != null &&
        "-OfflineOnce" in NSProcessInfo.processInfo.arguments
    ) {
        var offline = true
        koin.get<HttpClient>().plugin(HttpSend).intercept { request ->
            if (offline) {
                offline = false
                throw NoInternetException(null)
            }
            execute(request)
        }
    }
    koin
}

// One Koin application per process, one navigation tree per SwiftUI scene.
fun initIOSShared(savedState: String?): IosRoot = IosRoot(iosKoin.get(), savedState)

/** A typed projection of the active Decompose state for Swift (no erased generics). */
class IosScreen internal constructor(
    val client: LoadingType? = null,
    val items: List<Pokemon> = emptyList(),
    val showingDetails: Boolean = false,
    val pokemon: DetailedPokemon? = null,
    state: LoadState<*>? = null
) {
    val loading = state == LoadState.Loading
    val refreshing = (state as? LoadState.Data)?.refreshing == true
    val error = (state as? LoadState.Failed)?.message
    val refreshError = (state as? LoadState.Data)?.refreshError
}

class IosRoot internal constructor(factory: ComponentFactory, savedState: String?) {
    private val lifecycle = LifecycleRegistry()
    private val backDispatcher = BackDispatcher()
    private val keeper = savedState?.let {
        runCatching { StateKeeperDispatcher(Json.decodeFromString<SerializableContainer>(it)) }.getOrNull()
    } ?: StateKeeperDispatcher()
    private val root = factory.createRootComponent(
        DefaultComponentContext(lifecycle, keeper, backHandler = backDispatcher)
    )
    private val active get() = root.childStack.value.active.instance
    private val child get() = (active as? RootComponent.Child.Pokemons)?.component?.childStack?.value?.active?.instance
    private var cancelRoot: (() -> Unit)? = null

    init {
        lifecycle.create()
    }

    fun resume() = lifecycle.resume()
    fun pause() = lifecycle.pause()
    fun stop() = lifecycle.stop()
    fun saveState(): String = Json.encodeToString(keeper.save())

    fun close() {
        cancelRoot?.invoke()
        cancelRoot = null
        lifecycle.destroy()
    }

    fun open(client: LoadingType) {
        val menu = (active as? RootComponent.Child.Main)?.component ?: return
        when (client) {
            LoadingType.KTOR -> menu.onKtorClick()
            LoadingType.KTORFIT -> menu.onKtorfitClick()
        }
    }

    fun select(pokemon: Pokemon) {
        (child as? PokemonsComponent.Child.List)?.component?.onPokemonClick(pokemon)
    }

    fun back() {
        backDispatcher.back()
    }

    fun refresh() {
        when (val screen = child) {
            is PokemonsComponent.Child.List -> screen.component.onRefreshClick()
            is PokemonsComponent.Child.Details -> screen.component.onRefreshClick()
            null -> Unit
        }
    }

    fun observe(observer: (IosScreen) -> Unit) {
        cancelRoot?.invoke()
        var cancelSection: (() -> Unit)? = null
        val rootSubscription = root.childStack.subscribe { stack ->
            cancelSection?.invoke()
            val section = (stack.active.instance as? RootComponent.Child.Pokemons)?.component
            if (section == null) {
                cancelSection = null
                observer(IosScreen())
            } else {
                cancelSection = observeSection(section, observer)
            }
        }
        cancelRoot = {
            rootSubscription.cancel()
            cancelSection?.invoke()
        }
    }

    private fun observeSection(
        section: PokemonsComponent,
        observer: (IosScreen) -> Unit
    ): () -> Unit {
        var cancelScreen: (() -> Unit)? = null
        val subscription = section.childStack.subscribe { stack ->
            cancelScreen?.invoke()
            val client = section.loadingType
            when (val screen = stack.active.instance) {
                is PokemonsComponent.Child.List -> {
                    val list = screen.component.state.subscribe { state ->
                        observer(
                            IosScreen(
                                client,
                                (state as? LoadState.Data)?.value.orEmpty(),
                                state = state
                            )
                        )
                    }
                    cancelScreen = { list.cancel() }
                }

                is PokemonsComponent.Child.Details -> {
                    val list =
                        (stack.backStack.last().instance as PokemonsComponent.Child.List).component
                    val details = screen.component.state.subscribe { state ->
                        observer(
                            IosScreen(
                                client,
                                (list.state.value as? LoadState.Data)?.value.orEmpty(),
                                showingDetails = true,
                                pokemon = (state as? LoadState.Data)?.value,
                                state = state
                            )
                        )
                    }
                    cancelScreen = { details.cancel() }
                }
            }
        }
        return {
            subscription.cancel()
            cancelScreen?.invoke()
        }
    }
}
