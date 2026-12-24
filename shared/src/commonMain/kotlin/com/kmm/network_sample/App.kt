package com.kmm.network_sample

import com.kmm.network_sample.di.allModules
import org.koin.core.Koin
import org.koin.core.context.startKoin

fun initAndroidShared(): Koin = startKoin { modules(allModules()) }.koin
