package com.kmm.network_sample.di

import org.koin.core.Koin
import org.koin.core.component.KoinComponent

/**
 * Provides the application’s Koin instance to Decompose component factories.
 */
class ComponentFactory(private val localKoin: Koin) : KoinComponent {

    override fun getKoin(): Koin = localKoin
}
