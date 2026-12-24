package com.kmm.network_sample.android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.kmm.network_sample.android.widgets.PokemonArtwork
import com.kmm.network_sample.android.widgets.RefreshBox
import com.kmm.network_sample.android.widgets.artworkColor
import com.kmm.network_sample.core.getImageUrl
import com.kmm.network_sample.pokemons.ui.list.PokemonListComponent

@Composable
fun PokemonListUi(component: PokemonListComponent, modifier: Modifier = Modifier) {
    val state by component.state.subscribeAsState()
    RefreshBox(state, component::onRefreshClick, modifier) { pokemon ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(144.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(pokemon, key = { it.id }) { item ->
                Card(
                    onClick = { component.onPokemonClick(item) },
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = artworkColor(item.id))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = pokedexNumber(item.id),
                            modifier = Modifier.align(Alignment.Start),
                            style = MaterialTheme.typography.labelMedium
                        )
                        PokemonArtwork(
                            url = getImageUrl(item.id),
                            modifier = Modifier.fillMaxWidth().height(108.dp)
                        )
                        Text(
                            text = item.name.replaceFirstChar { it.titlecase() },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
