package ucb.edu.bo.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ucb.edu.bo.core.designsystem.ThemeController
import ucb.edu.bo.core.localization.LanguageController
import ucb.edu.bo.discover.presentation.DiscoverViewModel
import ucb.edu.bo.discover.presentation.EventDetailViewModel
import ucb.edu.bo.home.presentation.HomeViewModel
import ucb.edu.bo.mood.presentation.MoodViewModel
import ucb.edu.bo.places.presentation.PlacesViewModel
import ucb.edu.bo.profile.presentation.ProfileViewModel
import ucb.edu.bo.schedule.presentation.ScheduleViewModel
import ucb.edu.bo.signin.presentation.SignInViewModel
import ucb.edu.bo.social.presentation.SocialViewModel
import ucb.edu.bo.suggestions.presentation.SuggestionsViewModel
import ucb.edu.bo.suggestions.presentation.TimerViewModel
import ucb.edu.bo.register.presentation.RegisterViewModel

val presentationModule = module {
    singleOf(::ThemeController)
    singleOf(::LanguageController)
    viewModelOf(::HomeViewModel)
    viewModelOf(::MoodViewModel)
    viewModelOf(::SuggestionsViewModel)
    viewModelOf(::TimerViewModel)
    viewModelOf(::PlacesViewModel)
    viewModelOf(::SocialViewModel)
    viewModelOf(::DiscoverViewModel)
    viewModelOf(::EventDetailViewModel)
    viewModelOf(::ScheduleViewModel)
    viewModelOf(::SignInViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::ProfileViewModel)
}