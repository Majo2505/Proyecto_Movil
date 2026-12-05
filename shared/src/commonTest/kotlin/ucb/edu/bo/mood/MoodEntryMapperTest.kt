package ucb.edu.bo.mood

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import ucb.edu.bo.mood.data.mapper.toDocument
import ucb.edu.bo.mood.data.mapper.toEntity
import ucb.edu.bo.mood.data.mapper.toModel
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry

class MoodEntryMapperTest {

    private val entry = MoodEntry(id = 3, mood = Mood.ENERGETICO, timestamp = 100)

    @Test
    fun entidadYDominioConservanLosDatos() {
        assertEquals(entry, entry.toEntity("ana").toModel())
    }

    @Test
    fun documentoYEntidadConservanLosDatos() {
        val entity = entry.toEntity("ana")

        assertEquals(entity, entity.toDocument().toEntity())
    }

    @Test
    fun moodDesconocidoSeDescarta() {
        assertNull(entry.toEntity("ana").copy(mood = "OTRO").toModel())
    }
}
