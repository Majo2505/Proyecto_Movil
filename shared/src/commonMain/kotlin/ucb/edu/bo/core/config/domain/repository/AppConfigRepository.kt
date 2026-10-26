package ucb.edu.bo.core.config.domain.repository

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.core.config.domain.model.AppConfig

interface AppConfigRepository {
    suspend fun getAppConfig(): Result<AppConfig>
    fun observeAppConfig(): Flow<AppConfig>
}
