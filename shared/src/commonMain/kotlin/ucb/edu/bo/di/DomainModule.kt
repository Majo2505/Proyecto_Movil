package ucb.edu.bo.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ucb.edu.bo.core.config.domain.usecase.GetAppConfigUseCase
import ucb.edu.bo.core.config.domain.usecase.ObserveAppConfigUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.discover.domain.usecase.GetEventsUseCase
import ucb.edu.bo.home.domain.usecase.GetCurrentGapUseCase
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase
import ucb.edu.bo.places.domain.usecase.GetPlacesUseCase
import ucb.edu.bo.push.domain.usecase.RefreshPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.UnregisterPushTokenUseCase
import ucb.edu.bo.signin.domain.usecase.LoginUseCase
import ucb.edu.bo.signin.domain.usecase.LogoutUseCase
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase
import ucb.edu.bo.social.domain.usecase.LeaveActivityUseCase
import ucb.edu.bo.social.domain.usecase.ObserveActivityParticipantsUseCase
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionsUseCase

/** Casos de uso (singleOf). */
val domainModule = module {
    // Home
    singleOf(::GetCurrentGapUseCase)
    singleOf(::GetHomeSuggestionsUseCase)
    singleOf(::GetAppConfigUseCase)
    singleOf(::ObserveAppConfigUseCase)
    // Mood
    singleOf(::GetMoodsUseCase)
    // Places
    singleOf(::GetPlacesUseCase)
    // Social
    singleOf(::GetSocialActivitiesUseCase)
    singleOf(::ObserveActivityParticipantsUseCase)
    singleOf(::JoinActivityUseCase)
    singleOf(::LeaveActivityUseCase)
    // Discover
    singleOf(::GetEventsUseCase)
    // Suggestions
    singleOf(::GetSuggestionsUseCase)
    // Sign in / sesion
    singleOf(::LoginUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::ObserveCurrentUserUseCase)
    singleOf(::SyncAllUseCase)
    singleOf(::RegisterPushTokenUseCase)
    singleOf(::UnregisterPushTokenUseCase)
    singleOf(::RefreshPushTokenUseCase)
}