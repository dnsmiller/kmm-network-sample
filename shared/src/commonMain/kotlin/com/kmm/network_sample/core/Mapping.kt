package com.kmm.network_sample.core

import com.kmm.network_sample.core.network.DeserializationException

fun parseId(url: String): String {
    val path = url
        .substringBefore('#')
        .substringBefore('?')
        .removeSuffix("/")

    val id = path.substringAfterLast('/')
    if (path.substringBeforeLast('/').substringAfterLast('/') != "pokemon" ||
        id.any { it !in '0'..'9' } || (id.toIntOrNull() ?: 0) <= 0
    ) {
        throw DeserializationException(IllegalArgumentException("Invalid PokéAPI Pokémon ID"))
    }
    return id
}

fun getImageUrl(id: String): String {
    return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}
