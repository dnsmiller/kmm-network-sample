package com.kmm.network_sample.pokemons.ui.list

import com.arkivanov.decompose.value.Value
import com.kmm.network_sample.pokemons.domain.Pokemon
import com.kmm.network_sample.pokemons.ui.LoadState

interface PokemonListComponent {

    val state: Value<LoadState<List<Pokemon>>>

    sealed interface Output {
        data class RequestPokemonDetails(val id: String) : Output
    }

    fun onRefreshClick()

    fun onPokemonClick(pokemon: Pokemon)
}
