package ucb.edu.bo.signin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import ucb.edu.bo.core.session.StoredSession
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.testing.FailingSessionStorage
import ucb.edu.bo.testing.FakeSessionStorage

class SessionRepositoryTest {

    private val user = UserModel(id = "ana@ucb.edu.bo", email = "ana@ucb.edu.bo", token = "t")

    @Test
    fun sinSesionPersistidaNoHayUsuario() {
        val repository = SessionRepositoryImpl(FakeSessionStorage())

        assertNull(repository.currentUser.value)
    }

    @Test
    fun saveGuardaLaSesionYUnRepositorioNuevoLaRecupera() {
        val storage = FakeSessionStorage()
        SessionRepositoryImpl(storage).save(user)

        val recovered = SessionRepositoryImpl(storage).currentUser.value

        assertEquals(user.id, recovered?.id)
        assertEquals(user.email, recovered?.email)
    }

    @Test
    fun clearBorraLaSesionPersistida() {
        val storage = FakeSessionStorage(StoredSession("ana", "ana@ucb.edu.bo"), "token-1")
        val repository = SessionRepositoryImpl(storage)

        repository.clear()

        assertNull(repository.currentUser.value)
        assertNull(storage.read())
        assertNull(SessionRepositoryImpl(storage).currentUser.value)
    }

    @Test
    fun siElAlmacenamientoFallaNoHayCrashYLaSesionVivaEnMemoria() {
        val repository = SessionRepositoryImpl(FailingSessionStorage())
        assertNull(repository.currentUser.value)

        repository.save(user)
        assertEquals(user, repository.currentUser.value)

        repository.clear()
        assertNull(repository.currentUser.value)
    }
}
