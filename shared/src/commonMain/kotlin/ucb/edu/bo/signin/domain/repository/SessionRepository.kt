package ucb.edu.bo.signin.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ucb.edu.bo.signin.domain.model.UserModel

/** Sesion actual: null = nadie ha iniciado sesion. */
interface SessionRepository {
    val currentUser: StateFlow<UserModel?>

    fun save(user: UserModel)

    fun clear()
}