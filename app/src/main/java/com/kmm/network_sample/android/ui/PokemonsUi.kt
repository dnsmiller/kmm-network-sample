package com.kmm.network_sample.android.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.kmm.network_sample.android.R
import com.kmm.network_sample.android.widgets.Toolbar
import com.kmm.network_sample.pokemons.ui.PokemonsComponent

private const val POKEDEX_NUMBER_WIDTH = 3

internal fun pokedexNumber(id: String): String = "#" + id.padStart(POKEDEX_NUMBER_WIDTH, '0')

@Composable
fun PokemonsUi(component: PokemonsComponent) {
    Children(stack = component.childStack) {
        val child = it.instance
        Scaffold(
            topBar = {
                when (child) {
                    is PokemonsComponent.Child.List -> Toolbar(
                        title = stringResource(R.string.app_name),
                        client = component.loadingType,
                        onRefresh = child.component::onRefreshClick
                    )

                    is PokemonsComponent.Child.Details -> Toolbar(
                        title = stringResource(R.string.details),
                        client = component.loadingType,
                        onRefresh = child.component::onRefreshClick
                    )
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { padding ->
            val modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
            when (child) {
                is PokemonsComponent.Child.List -> PokemonListUi(child.component, modifier)
                is PokemonsComponent.Child.Details -> PokemonDetailsUi(child.component, modifier)
            }
        }
    }
}
