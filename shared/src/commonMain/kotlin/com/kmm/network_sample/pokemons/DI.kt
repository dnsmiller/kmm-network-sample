package com.kmm.network_sample.pokemons

import com.arkivanov.decompose.ComponentContext
import com.kmm.network_sample.di.ComponentFactory
import com.kmm.network_sample.pokemons.data.KtorfitPokemonAdapter
import com.kmm.network_sample.pokemons.data.LoadingType
import com.kmm.network_sample.pokemons.data.PokemonApi
import com.kmm.network_sample.pokemons.data.PokemonKtorApi
import com.kmm.network_sample.pokemons.ui.PokemonsComponent
import com.kmm.network_sample.pokemons.ui.RealPokemonsComponent
import com.kmm.network_sample.pokemons.ui.details.PokemonDetailsComponent
import com.kmm.network_sample.pokemons.ui.details.RealPokemonDetailsComponent
import com.kmm.network_sample.pokemons.ui.list.PokemonListComponent
import com.kmm.network_sample.pokemons.ui.list.RealPokemonListComponent
import org.koin.core.Koin
import org.koin.core.component.get

internal fun Koin.pokemonApi(type: LoadingType): PokemonApi = when (type) {
    LoadingType.KTOR -> get<PokemonKtorApi>()
    LoadingType.KTORFIT -> get<KtorfitPokemonAdapter>()
}

fun ComponentFactory.createPokemonsComponent(
    componentContext: ComponentContext,
    loadingType: LoadingType
): PokemonsComponent {
    return RealPokemonsComponent(
        componentContext,
        this,
        loadingType,
        getKoin().pokemonApi(loadingType)
    )
}

fun ComponentFactory.createPokemonListComponent(
    componentContext: ComponentContext,
    api: PokemonApi,
    onOutput: (PokemonListComponent.Output) -> Unit
): PokemonListComponent {
    return RealPokemonListComponent(componentContext, api, onOutput, get())
}

fun ComponentFactory.createPokemonDetailsComponent(
    componentContext: ComponentContext,
    id: String,
    api: PokemonApi
): PokemonDetailsComponent {
    return RealPokemonDetailsComponent(componentContext, id, api, get())
}
