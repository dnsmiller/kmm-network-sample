package com.kmm.network_sample.pokemons.data

interface PokemonApi {
    suspend fun getPokemonList(limit: Int = 100): PokemonListResponse

    suspend fun getPokemonById(id: String): DetailedPokemonResponse
}
