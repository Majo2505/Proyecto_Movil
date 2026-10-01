package ucb.edu.bo.di

import org.koin.dsl.module
import ucb.edu.bo.home.data.datasource.HomeDataSource
import ucb.edu.bo.home.data.datasource.MockHomeDataSource
import ucb.edu.bo.home.data.repository.HomeRepositoryImpl
import ucb.edu.bo.home.domain.repository.HomeRepository

/** Datasources y repositorios (single<Interfaz> { Impl }). */
val dataModule = module {
    // Home
    single<HomeDataSource> { MockHomeDataSource() }
    single<HomeRepository> { HomeRepositoryImpl(get()) }
}
