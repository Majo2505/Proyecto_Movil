package ucb.edu.bo.core.domain

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.core.network.ConnectivityObserver

class ObserveConnectivityUseCase(private val observer: ConnectivityObserver) {
    operator fun invoke(): Flow<Boolean> = observer.observe()
}
