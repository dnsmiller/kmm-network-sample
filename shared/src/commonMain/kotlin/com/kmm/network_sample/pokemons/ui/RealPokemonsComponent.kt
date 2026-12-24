package com.kmm.network_sample.pokemons.ui

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.kmm.network_sample.di.ComponentFactory
import com.kmm.network_sample.pokemons.createPokemonDetailsComponent
import com.kmm.network_sample.pokemons.createPokemonListComponent
import com.kmm.network_sample.pokemons.data.LoadingType
import com.kmm.network_sample.pokemons.data.PokemonApi
import com.kmm.network_sample.pokemons.ui.list.PokemonListComponent
import kotlinx.serialization.Serializable

class RealPokemonsComponent(
    componentContext: ComponentContext,
    private val componentFactory: ComponentFactory,
    override val loadingType: LoadingType,
    private val api: PokemonApi,
) : ComponentContext by componentContext, PokemonsComponent {

    companion object {
        private const val CHILD_STACK_KEY = "pokemonsChildStack"
    }

    private val navigation = StackNavigation<ChildConfig>()

    override val childStack: Value<ChildStack<*, PokemonsComponent.Child>> = childStack(
        source = navigation,
        serializer = ChildConfig.serializer(),
        initialConfiguration = ChildConfig.List,
        handleBackButton = true,
        key = CHILD_STACK_KEY,
        childFactory = ::createChild
    )

    private fun createChild(
        config: ChildConfig,
        componentContext: ComponentContext
    ): PokemonsComponent.Child = when (config) {
        is ChildConfig.List -> PokemonsComponent.Child.List(
            componentFactory.createPokemonListComponent(
                componentContext,
                api,
                ::onPokemonListOutput
            )
        )

        is ChildConfig.Details -> PokemonsComponent.Child.Details(
            componentFactory.createPokemonDetailsComponent(
                componentContext,
                config.id,
                api
            )
        )
    }

    private fun onPokemonListOutput(output: PokemonListComponent.Output) {
        when (output) {
            is PokemonListComponent.Output.RequestPokemonDetails -> {
                navigation.pushNew(ChildConfig.Details(output.id))
            }
        }
    }

    @Serializable
    private sealed class ChildConfig {

        @Serializable
        data object List : ChildConfig()

        @Serializable
        data class Details(val id: String) : ChildConfig()
    }
}
