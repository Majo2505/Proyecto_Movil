package ucb.edu.bo.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ucb.edu.bo.home.domain.usecase.GetCurrentGapUseCase
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase

/** Casos de uso (singleOf). */
val domainModule = module {
    // Home
    singleOf(::GetCurrentGapUseCase)
    singleOf(::GetHomeSuggestionsUseCase)
    // Mood
    singleOf(::GetMoodsUseCase)
}
