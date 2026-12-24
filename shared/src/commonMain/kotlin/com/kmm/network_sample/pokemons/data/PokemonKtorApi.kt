package com.kmm.network_sample.pokemons.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.appendPathSegments

class PokemonKtorApi(
    private val client: HttpClient
) : PokemonApi {

    override suspend fun getPokemonList(limit: Int): PokemonListResponse =
        client.get("api/v2/pokemon") {
            url {
                parameters.append("limit", limit.toString())
            }
        }.body()

    override suspend fun getPokemonById(id: String): DetailedPokemonResponse =
        client.get("api/v2/pokemon") {
            url {
                appendPathSegments(id)
            }
        }.body()
}
