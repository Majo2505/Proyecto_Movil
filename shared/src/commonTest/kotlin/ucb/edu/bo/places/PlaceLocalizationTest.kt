package ucb.edu.bo.places

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import ucb.edu.bo.places.data.seed.PlacesSeed
import ucb.edu.bo.places.presentation.placeTextResource

class PlaceLocalizationTest {

    @Test
    fun todosLosTextosDeLaSemillaTienenTraduccion() {
        PlacesSeed.items.forEach { place ->
            assertNotNull(placeTextResource(place.name), place.name)
            assertNotNull(placeTextResource(place.place), place.place)
        }
    }

    @Test
    fun unTextoDesconocidoSeDejaComoEsta() {
        assertNull(placeTextResource("Lugar nuevo"))
    }
}
