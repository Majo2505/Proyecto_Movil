package ucb.edu.bo.push.domain.usecase

import ucb.edu.bo.push.domain.repository.PushTokenRepository

class IsPushEnabledUseCase(private val repository: PushTokenRepository) {
    operator fun invoke(): Boolean = repository.isRegistered()
}
