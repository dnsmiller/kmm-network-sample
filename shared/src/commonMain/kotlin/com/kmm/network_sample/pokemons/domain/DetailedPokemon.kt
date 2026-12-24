package com.kmm.network_sample.pokemons.domain

data class DetailedPokemon(
    val id: String,
    val name: String,
    val heightMeters: Double,
    val weightKilograms: Double,
    val imageUrl: String
)
