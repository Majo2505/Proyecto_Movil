package ucb.edu.bo.places

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.places.data.entity.PlaceEntity
import ucb.edu.bo.places.data.mapper.toEntity
import ucb.edu.bo.places.data.repository.PlacesRepositoryImpl
import ucb.edu.bo.places.data.seed.PlacesSeed
import ucb.edu.bo.places.domain.model.CampusPlace

class PlacesDuplicatesTest {

    private class FakeLocal(private val stored: List<PlaceEntity>) : LocalStore<PlaceEntity> {
        override suspend fun getAll(): List<PlaceEntity> = stored

        override suspend fun upsert(items: List<PlaceEntity>) = Unit
    }

    private class FakeRemote : RemoteStore<PlaceEntity> {
        override suspend fun getAll(): List<PlaceEntity> = emptyList()

        override suspend fun upsert(items: List<PlaceEntity>) = Unit
    }

    @Test
    fun losLugaresRepetidosSeMuestranUnaSolaVez() = runTest {
        val stored = listOf(
            CampusPlace(1, "Caminata", "Jardines", 15, Category.ENERGIA),
            CampusPlace(8, "Caminata", "Jardines", 15, Category.ENERGIA),
            CampusPlace(5, "Study Session", "Sala de estudio", 25, Category.ESTUDIO),
            CampusPlace(2, "Study Session", "Biblioteca", 25, Category.ESTUDIO),
        ).map { it.toEntity(1L) }

        val places = PlacesRepositoryImpl(FakeLocal(stored), FakeRemote()).getPlaces().getOrThrow()

        assertEquals(listOf(1, 5, 2), places.map { it.id })
    }

    @Test
    fun laSemillaNoTraeLugaresRepetidos() {
        assertEquals(PlacesSeed.items.size, PlacesSeed.items.distinctBy { it.copy(id = 0) }.size)
    }
}
