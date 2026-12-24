package com.kmm.network_sample.core

import com.kmm.network_sample.core.error_handling.ErrorMessageFactory
import com.kmm.network_sample.core.network.createKtorfit
import com.kmm.network_sample.core.network.createPokemonClient
import com.kmm.network_sample.di.ComponentFactory
import com.kmm.network_sample.pokemons.data.KtorfitPokemonAdapter
import com.kmm.network_sample.pokemons.data.PokemonKtorApi
import com.kmm.network_sample.pokemons.data.createPokemonKtorfitApi
import org.koin.dsl.module

// Koin modules own their singleton instances. Each application needs a fresh module.
internal fun coreModule() = module {
    single { ComponentFactory(getKoin()) }
    single { ErrorMessageFactory() }
    single { createPokemonClient(engine = getOrNull()) }
    single { PokemonKtorApi(get()) }
    single { KtorfitPokemonAdapter(createKtorfit(get()).createPokemonKtorfitApi()) }
}
