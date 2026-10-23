package ucb.edu.bo.di

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import ucb.edu.bo.core.database.AppDatabase
import ucb.edu.bo.core.database.createAppDatabase
import ucb.edu.bo.core.designsystem.SharedPreferencesThemeStorage
import ucb.edu.bo.core.designsystem.ThemeStorage
import ucb.edu.bo.core.session.SessionStorage
import ucb.edu.bo.core.session.SharedPreferencesSessionStorage

actual fun platformModule(): Module = module {
    single<SessionStorage> { SharedPreferencesSessionStorage(androidContext()) }
    single<ThemeStorage> { SharedPreferencesThemeStorage(androidContext()) }
    single<AppDatabase> { createAppDatabase(androidContext()) }
}
