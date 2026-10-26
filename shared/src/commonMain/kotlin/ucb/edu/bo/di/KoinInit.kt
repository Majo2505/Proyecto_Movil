package ucb.edu.bo.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.mp.KoinPlatformTools

fun initKoin(config: KoinAppDeclaration? = null) {
    // Evita "KoinApplication already started" si la plataforma recrea la vista
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return
    startKoin {
        config?.invoke(this)
        modules(sharedModules)
    }
}

