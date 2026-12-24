package com.kmm.network_sample.pokemons.ui.list

import com.arkivanov.decompose.ComponentContext
import com.kmm.network_sample.core.error_handling.ErrorMessageFactory
import com.kmm.network_sample.core.utils.componentCoroutineScope
import com.kmm.network_sample.pokemons.data.PokemonApi
import com.kmm.network_sample.pokemons.data.toDomain
import com.kmm.network_sample.pokemons.domain.Pokemon
import com.kmm.network_sample.pokemons.ui.ScreenLoader

class RealPokemonListComponent(
    componentContext: ComponentContext,
    api: PokemonApi,
    private val onOutput: (PokemonListComponent.Output) -> Unit,
    messages: ErrorMessageFactory
) : ComponentContext by componentContext, PokemonListComponent {
    private val loader = ScreenLoader(
        scope = componentCoroutineScope(),
        errorMessage = messages::getMessage
    ) {
        api.getPokemonList()
            .results.map { it.toDomain() }.takeIf { it.isNotEmpty() }
    }

    override val state = loader.state

    override fun onRefreshClick() = loader.refresh()

    override fun onPokemonClick(pokemon: Pokemon) {
        onOutput(PokemonListComponent.Output.RequestPokemonDetails(pokemon.id))
    }
}
