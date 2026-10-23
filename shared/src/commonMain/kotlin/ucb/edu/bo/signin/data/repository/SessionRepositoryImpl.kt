package ucb.edu.bo.signin.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.SessionRepository

/** Sesion en memoria: se pierde al cerrar la app. */
class SessionRepositoryImpl : SessionRepository {
    private val _currentUser = MutableStateFlow<UserModel?>(null)
    override val currentUser: StateFlow<UserModel?> = _currentUser.asStateFlow()

    override fun save(user: UserModel) {
        _currentUser.value = user
    }

    override fun clear() {
        _currentUser.value = null
    }
}