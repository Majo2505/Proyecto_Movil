package ucb.edu.bo.di

import android.content.pm.ApplicationInfo
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import ucb.edu.bo.core.database.AppDatabase
import ucb.edu.bo.core.database.createAppDatabase
import ucb.edu.bo.core.designsystem.SharedPreferencesThemeStorage
import ucb.edu.bo.core.designsystem.ThemeStorage
import ucb.edu.bo.core.localization.LanguageStorage
import ucb.edu.bo.core.localization.SharedPreferencesLanguageStorage
import ucb.edu.bo.core.network.AndroidConnectivityObserver
import ucb.edu.bo.core.network.ConnectivityObserver
import ucb.edu.bo.core.network.NetworkConfig
import ucb.edu.bo.core.session.SessionStorage
import ucb.edu.bo.core.session.SharedPreferencesSessionStorage
import ucb.edu.bo.core.time.AndroidLocalTimeProvider
import ucb.edu.bo.core.time.LocalTimeProvider

actual fun platformModule(): Module = module {
    single<SessionStorage> { SharedPreferencesSessionStorage(androidContext()) }
    single<ThemeStorage> { SharedPreferencesThemeStorage(androidContext()) }
    single<LanguageStorage> { SharedPreferencesLanguageStorage(androidContext()) }
    single<AppDatabase> { createAppDatabase(androidContext()) }
    single<LocalTimeProvider> { AndroidLocalTimeProvider() }
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
    single { NetworkConfig(logRequests = androidContext().applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) }
}