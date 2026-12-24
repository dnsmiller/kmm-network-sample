package com.kmm.network_sample.pokemons.ui.details

import com.arkivanov.decompose.ComponentContext
import com.kmm.network_sample.core.error_handling.ErrorMessageFactory
import com.kmm.network_sample.core.utils.componentCoroutineScope
import com.kmm.network_sample.pokemons.data.PokemonApi
import com.kmm.network_sample.pokemons.data.toDomain
import com.kmm.network_sample.pokemons.ui.ScreenLoader

class RealPokemonDetailsComponent(
    componentContext: ComponentContext,
    id: String,
    api: PokemonApi,
    messages: ErrorMessageFactory
) : ComponentContext by componentContext, PokemonDetailsComponent {
    private val loader = ScreenLoader(
        scope = componentCoroutineScope(),
        errorMessage = messages::getMessage
    ) {
        api.getPokemonById(id).toDomain()
    }

    override val state = loader.state

    override fun onRefreshClick() = loader.refresh()
}
