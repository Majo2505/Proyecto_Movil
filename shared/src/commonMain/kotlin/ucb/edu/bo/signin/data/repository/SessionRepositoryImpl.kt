
package ucb.edu.bo.signin.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ucb.edu.bo.core.session.SessionStorage
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.SessionRepository

class SessionRepositoryImpl(
    private val storage: SessionStorage,
    private val authenticatedUser: (() -> UserModel?)? = null,
) : SessionRepository {

    private val _currentUser = MutableStateFlow(restore())

    override val currentUser: StateFlow<UserModel?> =
        _currentUser.asStateFlow()

    override fun save(user: UserModel) {
        _currentUser.value = user
        runCatching {
            storage.save(user.id, user.email)
        }
    }

    override fun clear() {
        _currentUser.value = null
        runCatching {
            storage.clear()
        }
    }

    private fun restore(): UserModel? {
        if (authenticatedUser != null) {
            val user = authenticatedUser.invoke()

            if (user == null) {
                runCatching { storage.clear() }
            } else {
                runCatching {
                    storage.save(user.id, user.email)
                }
            }

            return user
        }

        return runCatching {
            storage.read()
        }.getOrNull()?.let {
            UserModel(
                id = it.userId,
                email = it.email,
                token = "",
            )
        }
    }
}
