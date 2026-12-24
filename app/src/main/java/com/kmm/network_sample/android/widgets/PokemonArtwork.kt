package com.kmm.network_sample.android.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.kmm.network_sample.android.R

private const val ARTWORK_COLOR_COUNT = 3
private const val PLACEHOLDER_ALPHA = 0.24f

@Composable
fun artworkColor(id: String): Color {
    val colors = MaterialTheme.colorScheme
    return when (id.toIntOrNull()?.rem(ARTWORK_COLOR_COUNT)) {
        1 -> colors.secondaryContainer
        2 -> colors.tertiaryContainer
        else -> colors.primaryContainer
    }
}

@Composable
fun PokemonArtwork(url: String?, modifier: Modifier, detailed: Boolean = false) {
    var attempt by remember(url) { mutableIntStateOf(0) }
    key(attempt) {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = null,
            modifier = modifier,
            loading = {
                Image(
                    painter = painterResource(R.drawable.pokeball),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .alpha(PLACEHOLDER_ALPHA)
                )
            },
            error = {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_missing),
                        contentDescription = stringResource(R.string.image_error)
                    )
                    if (detailed && !url.isNullOrBlank()) {
                        TextButton(onClick = { attempt++ }) {
                            Text(stringResource(R.string.retry_image))
                        }
                    }
                }
            }
        )
    }
}
