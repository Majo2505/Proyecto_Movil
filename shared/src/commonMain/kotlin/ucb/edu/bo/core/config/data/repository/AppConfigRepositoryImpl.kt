package ucb.edu.bo.core.config.data.repository

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.core.config.data.datasource.RemoteConfigDataSource
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.repository.AppConfigRepository
import ucb.edu.bo.core.domain.safeCall

class AppConfigRepositoryImpl(
    private val dataSource: RemoteConfigDataSource,
) : AppConfigRepository {

    override suspend fun getAppConfig(): Result<AppConfig> = safeCall {
        dataSource.fetchAndGetConfig()
    }.recover { AppConfig.DEFAULT }

    override fun observeAppConfig(): Flow<AppConfig> = dataSource.observeConfig()
}
