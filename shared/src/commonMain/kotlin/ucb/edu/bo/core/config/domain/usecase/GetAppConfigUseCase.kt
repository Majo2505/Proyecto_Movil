package ucb.edu.bo.core.config.domain.usecase

import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.repository.AppConfigRepository

class GetAppConfigUseCase(private val repository: AppConfigRepository) {
    suspend operator fun invoke(): Result<AppConfig> = repository.getAppConfig()
}
