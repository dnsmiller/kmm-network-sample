package com.kmm.network_sample.pokemons.ui.details

import com.arkivanov.decompose.value.Value
import com.kmm.network_sample.pokemons.domain.DetailedPokemon
import com.kmm.network_sample.pokemons.ui.LoadState

interface PokemonDetailsComponent {

    val state: Value<LoadState<DetailedPokemon>>

    fun onRefreshClick()
}
