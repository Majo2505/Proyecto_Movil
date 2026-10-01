package ucb.edu.bo.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ucb.edu.bo.home.presentation.HomeViewModel
import ucb.edu.bo.mood.presentation.MoodViewModel
import ucb.edu.bo.suggestions.presentation.SuggestionsViewModel

/** ViewModels (viewModelOf). */
val presentationModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::MoodViewModel)
    viewModelOf(::SuggestionsViewModel)
}
