package ucb.edu.bo.di

import io.ktor.client.HttpClient
import org.koin.dsl.module
import ucb.edu.bo.core.network.KtorRemoteApi
import ucb.edu.bo.core.network.NetworkConfig
import ucb.edu.bo.core.network.RemoteApi
import ucb.edu.bo.core.network.createHttpClient
import ucb.edu.bo.core.network.httpClientEngine
import ucb.edu.bo.discover.data.repository.QuoteRepositoryImpl
import ucb.edu.bo.discover.domain.repository.QuoteRepository
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.core.analytics.FirebaseAnalyticsTracker
import ucb.edu.bo.core.config.data.datasource.FirebaseRemoteConfigDataSource
import ucb.edu.bo.core.config.data.datasource.RemoteConfigDataSource
import ucb.edu.bo.core.config.data.repository.AppConfigRepositoryImpl
import ucb.edu.bo.core.config.domain.repository.AppConfigRepository
import ucb.edu.bo.core.database.AppDatabase
import ucb.edu.bo.discover.data.datasource.DiscoverFirestoreDataSource
import ucb.edu.bo.discover.data.datasource.DiscoverLocalDataSource
import ucb.edu.bo.discover.data.repository.DiscoverRepositoryImpl
import ucb.edu.bo.discover.data.repository.InMemoryFavoriteEventsRepository
import ucb.edu.bo.discover.domain.repository.FavoriteEventsRepository
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.mood.data.datasource.MockMoodDataSource
import ucb.edu.bo.mood.data.datasource.MoodDataSource
import ucb.edu.bo.mood.data.datasource.MoodFirestoreDataSource
import ucb.edu.bo.mood.data.repository.MoodHistoryRepositoryImpl
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository
import ucb.edu.bo.mood.data.repository.MoodRepositoryImpl
import ucb.edu.bo.mood.domain.repository.MoodRepository
import ucb.edu.bo.places.data.datasource.PlacesFirestoreDataSource
import ucb.edu.bo.places.data.datasource.PlacesLocalDataSource
import ucb.edu.bo.places.data.repository.PlacesRepositoryImpl
import ucb.edu.bo.places.domain.repository.PlacesRepository
import ucb.edu.bo.push.data.datasource.PushTokenDataBase
import ucb.edu.bo.push.data.datasource.PushTokenDataSource
import ucb.edu.bo.push.data.provider.PushTokenProvider
import ucb.edu.bo.push.data.repository.PushTokenRepositoryImpl
import ucb.edu.bo.push.domain.repository.PushTokenRepository
import ucb.edu.bo.schedule.data.repository.ScheduleRepositoryImpl
import ucb.edu.bo.schedule.domain.repository.ScheduleRepository
import ucb.edu.bo.register.data.repository.FirebaseAuthRepositoryImpl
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

val dataModule = module {
    single<MoodDataSource> { MockMoodDataSource() }
    single<MoodRepository> { MoodRepositoryImpl(get()) }
    single<MoodHistoryRepository> { MoodHistoryRepositoryImpl(get<AppDatabase>().moodEntryDao(), { MoodFirestoreDataSource(it) }) }
    single<PlacesRepository> { PlacesRepositoryImpl(PlacesLocalDataSource(get<AppDatabase>().placeDao()), PlacesFirestoreDataSource()) }
    single<SocialRepository> { SocialRepositoryImpl(SocialLocalDataSource(get<AppDatabase>().activityDao()), SocialFirestoreDataSource()) }
    single<ActivityLiveDataSource> { ActivityLiveDatabase() }
    single<ParticipationRepository> { ParticipationRepositoryImpl(get()) }
    single<DiscoverRepository> { DiscoverRepositoryImpl(DiscoverLocalDataSource(get<AppDatabase>().eventDao()), DiscoverFirestoreDataSource()) }
    single<SuggestionsRepository> { SuggestionsRepositoryImpl(SuggestionsLocalDataSource(get<AppDatabase>().suggestionDao()), SuggestionsFirestoreDataSource()) }
    single<ScheduleRepository> { ScheduleRepositoryImpl(get<AppDatabase>().classSessionDao()) }
    single { FirebaseAuthRepositoryImpl() }

    single<AuthRepository> {
        get<FirebaseAuthRepositoryImpl>()
    }

    single<SessionRepository> {
        val auth = get<FirebaseAuthRepositoryImpl>()

        SessionRepositoryImpl(
            storage = get(),
            authenticatedUser = auth::currentUser,
        )
    }
    single { PushTokenProvider() }
    single<PushTokenDataSource> { PushTokenDataBase() }
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get(), get()) }
    single<RemoteConfigDataSource> { FirebaseRemoteConfigDataSource() }
    single<AppConfigRepository> { AppConfigRepositoryImpl(get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker() }
    single<HttpClient> { createHttpClient(httpClientEngine(), get<NetworkConfig>().logRequests) }
    single<RemoteApi> { KtorRemoteApi(get()) }
    single<QuoteRepository> { QuoteRepositoryImpl(get()) }
    single<FavoriteEventsRepository> { InMemoryFavoriteEventsRepository() }
}
