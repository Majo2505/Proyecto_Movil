package ucb.edu.bo.di

import org.koin.core.module.Module
import org.koin.dsl.module
import ucb.edu.bo.core.database.AppDatabase
import ucb.edu.bo.core.database.createAppDatabase
import ucb.edu.bo.core.designsystem.ThemeStorage
import ucb.edu.bo.core.designsystem.UserDefaultsThemeStorage
import ucb.edu.bo.core.localization.LanguageStorage
import ucb.edu.bo.core.localization.UserDefaultsLanguageStorage
import ucb.edu.bo.core.network.ConnectivityObserver
import ucb.edu.bo.core.network.IosConnectivityObserver
import ucb.edu.bo.core.session.SessionStorage
import ucb.edu.bo.core.session.UserDefaultsSessionStorage
import ucb.edu.bo.core.time.IosLocalTimeProvider
import ucb.edu.bo.core.time.LocalTimeProvider

actual fun platformModule(): Module = module {
    single<SessionStorage> { UserDefaultsSessionStorage() }
    single<ThemeStorage> { UserDefaultsThemeStorage() }
    single<LanguageStorage> { UserDefaultsLanguageStorage() }
    single<AppDatabase> { createAppDatabase() }
    single<LocalTimeProvider> { IosLocalTimeProvider() }
    single<ConnectivityObserver> { IosConnectivityObserver() }
}