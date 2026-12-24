package com.kmm.network_sample.pokemons.ui

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import com.kmm.network_sample.core.error_handling.ErrorMessageFactory
import com.kmm.network_sample.pokemons.data.DetailedPokemonResponse
import com.kmm.network_sample.pokemons.data.PokemonApi
import com.kmm.network_sample.pokemons.data.PokemonListResponse
import com.kmm.network_sample.pokemons.ui.details.RealPokemonDetailsComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ScreenLoaderTest {
    @Test
    fun failureEmptyRetryAndRefreshPreserveData() = runTest {
        var calls = 0
        val loader = ScreenLoader(this, { "Offline" }) {
            when (++calls) {
                1, 4 -> error("network")
                2 -> null
                else -> calls
            }
        }
        assertEquals(LoadState.Loading, loader.state.value)
        loader.refresh()
        runCurrent()
        assertEquals(1, calls)
        assertEquals(LoadState.Failed("Offline"), loader.state.value)
        loader.refresh()
        runCurrent()
        assertEquals(LoadState.Empty, loader.state.value)
        loader.refresh()
        runCurrent()
        assertEquals(LoadState.Data(3), loader.state.value)
        repeat(3) { loader.refresh() }
        assertEquals(LoadState.Data(3, refreshing = true), loader.state.value)
        runCurrent()
        assertEquals(4, calls)
        assertEquals(LoadState.Data(3, refreshError = "Offline"), loader.state.value)
        loader.refresh()
        runCurrent()
        assertEquals(LoadState.Data(5), loader.state.value)
    }

    @Test
    fun closingDetailsCancelsTheOnlyRequest() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val lifecycle = LifecycleRegistry()
        var cancelled = false
        var requests = 0
        val api = object : PokemonApi {
            override suspend fun getPokemonList(limit: Int): PokemonListResponse =
                error("Unexpected list")

            override suspend fun getPokemonById(id: String): DetailedPokemonResponse {
                requests++
                try {
                    awaitCancellation()
                } finally {
                    cancelled = true
                }
            }
        }
        try {
            lifecycle.resume()
            val component = RealPokemonDetailsComponent(
                DefaultComponentContext(lifecycle), "25", api, ErrorMessageFactory()
            )
            component.onRefreshClick()
            runCurrent()
            assertEquals(1, requests)
            lifecycle.destroy()
            runCurrent()
            assertTrue(cancelled)
        } finally {
            lifecycle.destroy()
            Dispatchers.resetMain()
        }
    }
}
