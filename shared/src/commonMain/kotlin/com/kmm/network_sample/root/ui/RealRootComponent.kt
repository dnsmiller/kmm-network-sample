package com.kmm.network_sample.root.ui

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.kmm.network_sample.di.ComponentFactory
import com.kmm.network_sample.main.createMainComponent
import com.kmm.network_sample.main.ui.MainComponent
import com.kmm.network_sample.pokemons.createPokemonsComponent
import com.kmm.network_sample.pokemons.data.LoadingType
import kotlinx.serialization.Serializable

class RealRootComponent(
    componentContext: ComponentContext,
    private val componentFactory: ComponentFactory
) : ComponentContext by componentContext, RootComponent {

    companion object {
        private const val CHILD_STACK_KEY = "childStack"
    }

    private val navigation = StackNavigation<ChildConfig>()

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = ChildConfig.serializer(),
        initialConfiguration = ChildConfig.Main,
        handleBackButton = true,
        key = CHILD_STACK_KEY,
        childFactory = ::createChild
    )

    private fun createChild(
        config: ChildConfig,
        componentContext: ComponentContext
    ): RootComponent.Child = when (config) {
        is ChildConfig.Main -> RootComponent.Child.Main(
            componentFactory.createMainComponent(
                componentContext,
                ::onMainOutput
            )
        )

        is ChildConfig.Pokemons -> RootComponent.Child.Pokemons(
            componentFactory.createPokemonsComponent(componentContext, config.loadingType)
        )
    }

    private fun onMainOutput(output: MainComponent.Output) {
        when (output) {
            is MainComponent.Output.RequestPokemonList -> {
                navigation.pushNew(ChildConfig.Pokemons(output.loadingType))
            }
        }
    }

    @Serializable
    private sealed class ChildConfig {

        @Serializable
        object Main : ChildConfig()

        @Serializable
        data class Pokemons(val loadingType: LoadingType) : ChildConfig()
    }
}
