package ucb.edu.bo.discover

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import ucb.edu.bo.discover.data.seed.EventsSeed
import ucb.edu.bo.discover.presentation.eventTextResource

class EventLocalizationTest {

    @Test
    fun todosLosTextosDeLaSemillaTienenTraduccion() {
        EventsSeed.items.forEach { event ->
            assertNotNull(eventTextResource(event.title), event.title)
            assertNotNull(eventTextResource(event.place), event.place)
            assertNotNull(eventTextResource(event.description), event.description)
            if (event.time.first().isLetter()) assertNotNull(eventTextResource(event.time), event.time)
        }
    }

    @Test
    fun unTextoDesconocidoSeDejaComoEsta() {
        assertNull(eventTextResource("Evento nuevo"))
    }
}
