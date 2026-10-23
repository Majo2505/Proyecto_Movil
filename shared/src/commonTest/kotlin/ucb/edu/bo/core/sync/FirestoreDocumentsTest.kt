package ucb.edu.bo.core.sync

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import ucb.edu.bo.discover.data.datasource.EventDocument
import ucb.edu.bo.places.data.datasource.PlaceDocument
import ucb.edu.bo.social.data.datasource.ActivityDocument
import ucb.edu.bo.social.data.mapper.toEntity
import ucb.edu.bo.suggestions.data.datasource.SuggestionDocument

class FirestoreDocumentsTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun unDocumentoDeSugerenciaConCamposFaltantesSeDecodificaConValoresPorDefecto() {
        val document = json.decodeFromString(SuggestionDocument.serializer(), """{"id": 3, "title": "Caminata"}""")

        assertEquals(3, document.id)
        assertEquals("Caminata", document.title)
        assertEquals("", document.place)
        assertEquals(0, document.minutes)
        assertEquals("ESTUDIO", document.category)
        assertEquals(0L, document.updatedAt)
    }

    @Test
    fun unDocumentoDeLugarConCamposFaltantesSeDecodifica() {
        val document = json.decodeFromString(PlaceDocument.serializer(), """{"id": 2}""")

        assertEquals(2, document.id)
        assertEquals("", document.name)
        assertEquals(0L, document.updatedAt)
    }

    @Test
    fun unDocumentoDeEventoSinPestanaUsaHoy() {
        val document = json.decodeFromString(EventDocument.serializer(), """{"id": 5, "title": "Feria"}""")

        assertEquals("HOY", document.tab)
        assertEquals("", document.time)
    }

    @Test
    fun unDocumentoDeActividadSinContadorQuedaEnCeroYNoMarcaQueTeUniste() {
        val document = json.decodeFromString(ActivityDocument.serializer(), """{"id": 1, "title": "Tutorias"}""")
        val entity = document.toEntity()

        assertEquals(0, entity.people)
        assertEquals(false, entity.joined)
        assertEquals(0L, entity.updatedAt)
    }

    @Test
    fun unDocumentoSoloConIdNoEsValido() {
        val document = json.decodeFromString(SuggestionDocument.serializer(), """{"id": 99}""")

        assertFalse(document.isValid)
    }

    @Test
    fun unDocumentoConIdYTextoEsValido() {
        val suggestion = json.decodeFromString(SuggestionDocument.serializer(), """{"id": 1, "title": "Deep Work"}""")
        val place = json.decodeFromString(PlaceDocument.serializer(), """{"id": 1, "name": "Cafeteria"}""")

        assertTrue(suggestion.isValid)
        assertTrue(place.isValid)
    }

    @Test
    fun unDocumentoConIdSinDefinirNoEsValido() {
        val document = json.decodeFromString(ActivityDocument.serializer(), """{"title": "Tutorias"}""")

        assertFalse(document.isValid)
    }
}
