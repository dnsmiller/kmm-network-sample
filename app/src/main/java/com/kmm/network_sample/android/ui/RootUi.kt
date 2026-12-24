package com.kmm.network_sample.android.ui

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.kmm.network_sample.root.ui.RootComponent

@Composable
fun RootUi(component: RootComponent) {
    Children(stack = component.childStack) {
        when (val child = it.instance) {
            is RootComponent.Child.Main -> MainUi(child.component)
            is RootComponent.Child.Pokemons -> PokemonsUi(child.component)
        }
    }
}
