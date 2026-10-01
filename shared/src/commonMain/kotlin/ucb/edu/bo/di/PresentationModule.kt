package ucb.edu.bo.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ucb.edu.bo.home.presentation.HomeViewModel
import ucb.edu.bo.mood.presentation.MoodViewModel

/** ViewModels (viewModelOf). */
val presentationModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::MoodViewModel)
}
