package ucb.edu.bo.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ucb.edu.bo.core.config.domain.usecase.GetAppConfigUseCase
import ucb.edu.bo.core.config.domain.usecase.ObserveAppConfigUseCase
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.discover.domain.usecase.GetDailyQuoteUseCase
import ucb.edu.bo.discover.domain.usecase.GetEventUseCase
import ucb.edu.bo.discover.domain.usecase.GetEventsUseCase
import ucb.edu.bo.discover.domain.usecase.ObserveFavoriteEventsUseCase
import ucb.edu.bo.discover.domain.usecase.ToggleFavoriteEventUseCase
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.mood.domain.usecase.GetLastMoodUseCase
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase
import ucb.edu.bo.mood.domain.usecase.ObserveMoodHistoryUseCase
import ucb.edu.bo.mood.domain.usecase.SaveMoodUseCase
import ucb.edu.bo.mood.domain.usecase.SyncMoodsUseCase
import ucb.edu.bo.places.domain.usecase.GetPlacesUseCase
import ucb.edu.bo.push.domain.usecase.IsPushEnabledUseCase
import ucb.edu.bo.push.domain.usecase.RefreshPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.UnregisterPushTokenUseCase
import ucb.edu.bo.schedule.domain.usecase.AddClassUseCase
import ucb.edu.bo.schedule.domain.usecase.DeleteClassUseCase
import ucb.edu.bo.schedule.domain.usecase.GetCurrentDayUseCase
import ucb.edu.bo.schedule.domain.usecase.GetScheduleStatusUseCase
import ucb.edu.bo.schedule.domain.usecase.LoadSampleScheduleUseCase
import ucb.edu.bo.schedule.domain.usecase.ObserveScheduleUseCase
import ucb.edu.bo.signin.domain.usecase.LoginUseCase
import ucb.edu.bo.signin.domain.usecase.LogoutUseCase
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.social.domain.usecase.CreateActivityUseCase
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase
import ucb.edu.bo.social.domain.usecase.LeaveActivityUseCase
import ucb.edu.bo.social.domain.usecase.ObserveActivityParticipantsUseCase
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionUseCase
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionsUseCase
import ucb.edu.bo.suggestions.domain.usecase.PrioritizeSuggestionsUseCase
import ucb.edu.bo.register.domain.usecase.RegisterUseCase

val domainModule = module {
    singleOf(::GetHomeSuggestionsUseCase)
    singleOf(::PrioritizeSuggestionsUseCase)
    singleOf(::GetAppConfigUseCase)
    singleOf(::ObserveAppConfigUseCase)
    singleOf(::GetMoodsUseCase)
    singleOf(::SaveMoodUseCase)
    singleOf(::ObserveMoodHistoryUseCase)
    singleOf(::GetLastMoodUseCase)
    singleOf(::SyncMoodsUseCase)
    singleOf(::GetPlacesUseCase)
    singleOf(::GetSocialActivitiesUseCase)
    singleOf(::ObserveActivityParticipantsUseCase)
    singleOf(::JoinActivityUseCase)
    singleOf(::LeaveActivityUseCase)
    singleOf(::CreateActivityUseCase)
    singleOf(::GetEventsUseCase)
    singleOf(::GetEventUseCase)
    singleOf(::GetDailyQuoteUseCase)
    singleOf(::ObserveFavoriteEventsUseCase)
    singleOf(::ToggleFavoriteEventUseCase)
    singleOf(::GetSuggestionsUseCase)
    singleOf(::GetSuggestionUseCase)
    singleOf(::ObserveScheduleUseCase)
    singleOf(::GetScheduleStatusUseCase)
    singleOf(::GetCurrentDayUseCase)
    singleOf(::AddClassUseCase)
    singleOf(::DeleteClassUseCase)
    singleOf(::LoadSampleScheduleUseCase)
    singleOf(::LoginUseCase)
    singleOf(::RegisterUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::ObserveCurrentUserUseCase)
    singleOf(::SyncAllUseCase)
    singleOf(::ObserveConnectivityUseCase)
    singleOf(::RegisterPushTokenUseCase)
    singleOf(::UnregisterPushTokenUseCase)
    singleOf(::RefreshPushTokenUseCase)
    singleOf(::IsPushEnabledUseCase)
}
