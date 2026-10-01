package ucb.edu.bo.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ucb.edu.bo.discover.domain.usecase.GetEventsUseCase
import ucb.edu.bo.home.domain.usecase.GetCurrentGapUseCase
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase
import ucb.edu.bo.places.domain.usecase.GetPlacesUseCase
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionsUseCase

/** Casos de uso (singleOf). */
val domainModule = module {
    // Home
    singleOf(::GetCurrentGapUseCase)
    singleOf(::GetHomeSuggestionsUseCase)
    // Mood
    singleOf(::GetMoodsUseCase)
    // Places
    singleOf(::GetPlacesUseCase)
    // Social
    singleOf(::GetSocialActivitiesUseCase)
    singleOf(::JoinActivityUseCase)
    // Discover
    singleOf(::GetEventsUseCase)
    // Suggestions
    singleOf(::GetSuggestionsUseCase)
}
