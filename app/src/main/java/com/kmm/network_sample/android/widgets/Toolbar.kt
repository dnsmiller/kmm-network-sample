package com.kmm.network_sample.android.widgets

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kmm.network_sample.android.R
import com.kmm.network_sample.pokemons.data.LoadingType

@Composable
fun Toolbar(
    title: String,
    client: LoadingType,
    onRefresh: () -> Unit
) {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = { dispatcher?.onBackPressed() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back)
                )
            }
        },
        actions = {
            val ktor = client == LoadingType.KTOR
            val colors = MaterialTheme.colorScheme
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = if (ktor) colors.primaryContainer else colors.secondaryContainer,
                contentColor = if (ktor) colors.onPrimaryContainer else colors.onSecondaryContainer
            ) {
                Text(
                    text = stringResource(if (ktor) R.string.ktor else R.string.ktorfit),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = stringResource(R.string.refresh)
                )
            }
        }
    )
}
