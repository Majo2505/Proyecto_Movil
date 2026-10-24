package ucb.edu.bo.core.config.domain.usecase

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.repository.AppConfigRepository

class ObserveAppConfigUseCase(private val repository: AppConfigRepository) {
    operator fun invoke(): Flow<AppConfig> = repository.observeAppConfig()
}
