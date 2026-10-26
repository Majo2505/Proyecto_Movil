package ucb.edu.bo.core.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class IosConnectivityObserver : ConnectivityObserver {
    override fun observe(): Flow<Boolean> = flowOf(true)
}
