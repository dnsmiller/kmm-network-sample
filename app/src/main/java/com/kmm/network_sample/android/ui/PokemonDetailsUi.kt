package com.kmm.network_sample.android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.kmm.network_sample.android.R
import com.kmm.network_sample.android.widgets.IllustratedLayout
import com.kmm.network_sample.android.widgets.PokemonArtwork
import com.kmm.network_sample.android.widgets.RefreshBox
import com.kmm.network_sample.android.widgets.artworkColor
import com.kmm.network_sample.pokemons.ui.details.PokemonDetailsComponent

private const val ARTWORK_ASPECT_RATIO = 1.12f

@Composable
fun PokemonDetailsUi(
    component: PokemonDetailsComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.subscribeAsState()
    RefreshBox(state, component::onRefreshClick, modifier) { pokemon ->
        IllustratedLayout(
            illustration = {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = artworkColor(pokemon.id)
                ) {
                    PokemonArtwork(
                        pokemon.imageUrl,
                        Modifier.fillMaxWidth().aspectRatio(ARTWORK_ASPECT_RATIO).padding(24.dp),
                        detailed = true
                    )
                }
            }
        ) {
            Text(
                text = pokedexNumber(pokemon.id),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = pokemon.name.replaceFirstChar { it.titlecase() },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Metric(
                    icon = R.drawable.ic_height,
                    title = R.string.pokemon_height,
                    value = stringResource(R.string.height_value, pokemon.heightMeters),
                    modifier = Modifier.weight(1f)
                )
                Metric(
                    icon = R.drawable.ic_weight,
                    title = R.string.pokemon_weight,
                    value = stringResource(R.string.weight_value, pokemon.weightKilograms),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Metric(icon: Int, title: Int, value: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
