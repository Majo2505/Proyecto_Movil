package ucb.edu.bo.di

import org.koin.dsl.module
import ucb.edu.bo.discover.data.datasource.DiscoverDataSource
import ucb.edu.bo.discover.data.datasource.MockDiscoverDataSource
import ucb.edu.bo.discover.data.repository.DiscoverRepositoryImpl
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.home.data.datasource.HomeDataSource
import ucb.edu.bo.mood.data.datasource.MockMoodDataSource
import ucb.edu.bo.places.data.datasource.MockPlacesDataSource
import ucb.edu.bo.places.data.datasource.PlacesDataSource
import ucb.edu.bo.places.data.repository.PlacesRepositoryImpl
import ucb.edu.bo.places.domain.repository.PlacesRepository
import ucb.edu.bo.mood.data.datasource.MoodDataSource
import ucb.edu.bo.mood.data.repository.MoodRepositoryImpl
import ucb.edu.bo.mood.domain.repository.MoodRepository
import ucb.edu.bo.push.data.datasource.PushTokenDataBase
import ucb.edu.bo.push.data.datasource.PushTokenDataSource
import ucb.edu.bo.push.data.provider.PushTokenProvider
import ucb.edu.bo.push.data.repository.PushTokenRepositoryImpl
import ucb.edu.bo.push.domain.repository.PushTokenRepository
import ucb.edu.bo.signin.data.repository.AuthRepositoryImpl
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.repository.SessionRepository
import ucb.edu.bo.social.data.datasource.MockSocialDataSource
import ucb.edu.bo.social.data.datasource.SocialDataSource
import ucb.edu.bo.social.data.repository.SocialRepositoryImpl
import ucb.edu.bo.social.domain.repository.SocialRepository
import ucb.edu.bo.suggestions.data.datasource.MockSuggestionsDataSource
import ucb.edu.bo.suggestions.data.datasource.SuggestionsDataSource
import ucb.edu.bo.suggestions.data.repository.SuggestionsRepositoryImpl
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository
import ucb.edu.bo.home.data.datasource.MockHomeDataSource
import ucb.edu.bo.home.data.repository.HomeRepositoryImpl
import ucb.edu.bo.home.domain.repository.HomeRepository

/** Datasources y repositorios (single<Interfaz> { Impl }). */
val dataModule = module {
    // Home
    single<HomeDataSource> { MockHomeDataSource() }
    single<HomeRepository> { HomeRepositoryImpl(get()) }
    // Mood
    single<MoodDataSource> { MockMoodDataSource() }
    single<MoodRepository> { MoodRepositoryImpl(get()) }
    // Places
    single<PlacesDataSource> { MockPlacesDataSource() }
    single<PlacesRepository> { PlacesRepositoryImpl(get()) }
    // Social
    single<SocialDataSource> { MockSocialDataSource() }
    single<SocialRepository> { SocialRepositoryImpl(get()) }
    // Discover
    single<DiscoverDataSource> { MockDiscoverDataSource() }
    single<DiscoverRepository> { DiscoverRepositoryImpl(get()) }
    // Suggestions
    single<SuggestionsDataSource> { MockSuggestionsDataSource() }
    single<SuggestionsRepository> { SuggestionsRepositoryImpl(get()) }
    // Sign in / sesion
    single<AuthRepository> { AuthRepositoryImpl() }
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    single { PushTokenProvider() }
    single<PushTokenDataSource> { PushTokenDataBase() }
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get(), get()) }
}