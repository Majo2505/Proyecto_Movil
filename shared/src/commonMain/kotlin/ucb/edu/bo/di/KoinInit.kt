package ucb.edu.bo.di

import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    // Evita "KoinApplication already started" si la plataforma recrea la vista
    if (GlobalContext.getOrNull() != null) return
    startKoin {
        config?.invoke(this)
        modules(sharedModules)
    }
}
