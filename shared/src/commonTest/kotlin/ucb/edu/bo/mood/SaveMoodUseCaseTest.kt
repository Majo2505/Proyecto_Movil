package ucb.edu.bo.mood

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import ucb.edu.bo.core.session.StoredSession
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.mood.data.dao.MoodEntryDao
import ucb.edu.bo.mood.data.entity.MoodEntryEntity
import ucb.edu.bo.mood.data.repository.MoodHistoryRepositoryImpl
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.usecase.GetLastMoodUseCase
import ucb.edu.bo.mood.domain.usecase.ObserveMoodHistoryUseCase
import ucb.edu.bo.mood.domain.usecase.SaveMoodUseCase
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.testing.FakeSessionStorage

private class FakeMoodEntryDao : MoodEntryDao {
    private val items = MutableStateFlow<List<MoodEntryEntity>>(emptyList())

    private fun List<MoodEntryEntity>.of(userId: String) =
        filter { it.userId == userId }.sortedByDescending { it.timestamp }

    override fun observe(userId: String): Flow<List<MoodEntryEntity>> = items.map { it.of(userId) }

    override suspend fun getAll(userId: String): List<MoodEntryEntity> = items.value.of(userId)

    override suspend fun upsertAll(items: List<MoodEntryEntity>) {
        val ids = items.map { it.id }.toSet()
        this.items.value = this.items.value.filterNot { it.id in ids } + items
    }
}

private class FakeMoodRemote(private val fails: Boolean = false) : RemoteStore<MoodEntryEntity> {
    val saved = mutableListOf<MoodEntryEntity>()

    override suspend fun getAll(): List<MoodEntryEntity> = saved.toList()

    override suspend fun upsert(items: List<MoodEntryEntity>) {
        if (fails) error("sin red")
        saved.addAll(items)
    }
}

class SaveMoodUseCaseTest {

    private var clock = 0L
    private var ids = 0

    private fun repository(remote: FakeMoodRemote) = MoodHistoryRepositoryImpl(
        dao = FakeMoodEntryDao(),
        remote = { remote },
        now = { ++clock },
        newId = { ++ids },
    )

    private fun session(logged: Boolean = true) = SessionRepositoryImpl(
        FakeSessionStorage(session = if (logged) StoredSession("ana@ucb.edu.bo", "ana@ucb.edu.bo") else null),
    )

    @Test
    fun guardarMoodLoEnviaAlRemoto() = runTest {
        val remote = FakeMoodRemote()

        val result = SaveMoodUseCase(repository(remote), session())(Mood.CANSADO)

        assertTrue(result.isSuccess)
        assertEquals("CANSADO", remote.saved.single().mood)
        assertEquals("ana@ucb.edu.bo", remote.saved.single().userId)
    }

    @Test
    fun ultimoMoodEsElMasReciente() = runTest {
        val repository = repository(FakeMoodRemote())
        val session = session()
        val save = SaveMoodUseCase(repository, session)

        save(Mood.CANSADO)
        save(Mood.ENFOCADO)

        assertEquals(Mood.ENFOCADO, GetLastMoodUseCase(ObserveMoodHistoryUseCase(repository, session))().first())
    }

    @Test
    fun sinRedElMoodQuedaGuardadoEnLocal() = runTest {
        val repository = repository(FakeMoodRemote(fails = true))
        val session = session()

        val result = SaveMoodUseCase(repository, session)(Mood.SOCIAL)

        assertTrue(result.isSuccess)
        assertEquals(1, ObserveMoodHistoryUseCase(repository, session)().first().size)
    }

    @Test
    fun sinSesionNoGuarda() = runTest {
        val repository = repository(FakeMoodRemote())
        val session = session(logged = false)

        val result = SaveMoodUseCase(repository, session)(Mood.SOCIAL)

        assertTrue(result.isFailure)
        assertNull(GetLastMoodUseCase(ObserveMoodHistoryUseCase(repository, session))().first())
    }
}
