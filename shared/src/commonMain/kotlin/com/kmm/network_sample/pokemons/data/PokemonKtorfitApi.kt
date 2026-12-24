package com.kmm.network_sample.pokemons.data

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface PokemonKtorfitApi {

    @GET("api/v2/pokemon")
    suspend fun getPokemonList(@Query("limit") limit: Int): PokemonListResponse

    @GET("api/v2/pokemon/{pokemonId}")
    suspend fun getPokemonById(@Path("pokemonId") id: String): DetailedPokemonResponse
}

// Ktorfit generates a delegate for every parent interface, even an unannotated one.
internal class KtorfitPokemonAdapter(private val service: PokemonKtorfitApi) : PokemonApi {
    override suspend fun getPokemonList(limit: Int) = service.getPokemonList(limit)

    override suspend fun getPokemonById(id: String) = service.getPokemonById(id)
}
