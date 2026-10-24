package ucb.edu.bo.di

import org.koin.dsl.module
import ucb.edu.bo.core.database.AppDatabase
import ucb.edu.bo.discover.data.datasource.DiscoverFirestoreDataSource
import ucb.edu.bo.discover.data.datasource.DiscoverLocalDataSource
import ucb.edu.bo.discover.data.repository.DiscoverRepositoryImpl
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.home.data.datasource.HomeDataSource
import ucb.edu.bo.mood.data.datasource.MockMoodDataSource
import ucb.edu.bo.places.data.datasource.PlacesFirestoreDataSource
import ucb.edu.bo.places.data.datasource.PlacesLocalDataSource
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
import ucb.edu.bo.social.data.datasource.ActivityLiveDataSource
import ucb.edu.bo.social.data.datasource.ActivityLiveDatabase
import ucb.edu.bo.social.data.datasource.SocialFirestoreDataSource
import ucb.edu.bo.social.data.datasource.SocialLocalDataSource
import ucb.edu.bo.social.data.repository.ParticipationRepositoryImpl
import ucb.edu.bo.social.data.repository.SocialRepositoryImpl
import ucb.edu.bo.social.domain.repository.ParticipationRepository
import ucb.edu.bo.social.domain.repository.SocialRepository
import ucb.edu.bo.suggestions.data.datasource.SuggestionsFirestoreDataSource
import ucb.edu.bo.suggestions.data.datasource.SuggestionsLocalDataSource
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
    single<PlacesRepository> { PlacesRepositoryImpl(PlacesLocalDataSource(get<AppDatabase>().placeDao()), PlacesFirestoreDataSource()) }
    // Social
    single<SocialRepository> { SocialRepositoryImpl(SocialLocalDataSource(get<AppDatabase>().activityDao()), SocialFirestoreDataSource()) }
    single<ActivityLiveDataSource> { ActivityLiveDatabase() }
    single<ParticipationRepository> { ParticipationRepositoryImpl(get()) }
    // Discover
    single<DiscoverRepository> { DiscoverRepositoryImpl(DiscoverLocalDataSource(get<AppDatabase>().eventDao()), DiscoverFirestoreDataSource()) }
    // Suggestions
    single<SuggestionsRepository> { SuggestionsRepositoryImpl(SuggestionsLocalDataSource(get<AppDatabase>().suggestionDao()), SuggestionsFirestoreDataSource()) }
    // Sign in / sesion
    single<AuthRepository> { AuthRepositoryImpl() }
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    // Push
    single { PushTokenProvider() }
    single<PushTokenDataSource> { PushTokenDataBase() }
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get(), get()) }
    // Remote Config
    single<ucb.edu.bo.core.config.data.datasource.RemoteConfigDataSource> {
        ucb.edu.bo.core.config.data.datasource.FirebaseRemoteConfigDataSource()
    }
    single<ucb.edu.bo.core.config.domain.repository.AppConfigRepository> {
        ucb.edu.bo.core.config.data.repository.AppConfigRepositoryImpl(get())
    }
}