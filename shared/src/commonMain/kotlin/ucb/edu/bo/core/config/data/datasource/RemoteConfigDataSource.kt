package ucb.edu.bo.core.config.data.datasource

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.core.config.domain.model.AppConfig

interface RemoteConfigDataSource {
    suspend fun fetchAndGetConfig(): AppConfig
    fun observeConfig(): Flow<AppConfig>
}

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class FirebaseRemoteConfigDataSource() : RemoteConfigDataSource {
    override suspend fun fetchAndGetConfig(): AppConfig
    override fun observeConfig(): Flow<AppConfig>
}
