package ucb.edu.bo.core.localization

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class FakeLanguageStorage(var value: String? = null) : LanguageStorage {
    override fun read(): String? = value

    override fun save(value: String) {
        this.value = value
    }
}

private class FailingLanguageStorage : LanguageStorage {
    override fun read(): String? = error("fallo")

    override fun save(value: String) = error("fallo")
}

class LanguageControllerTest {

    @Test
    fun arrancaConElIdiomaDelSistema() {
        val controller = LanguageController(FakeLanguageStorage())
        assertEquals(AppLanguage.SYSTEM, controller.language.value)
    }

    @Test
    fun guardaElIdiomaElegido() {
        val storage = FakeLanguageStorage()
        LanguageController(storage).setLanguage(AppLanguage.ENGLISH)
        assertEquals("ENGLISH", storage.value)
    }

    @Test
    fun recuperaElIdiomaGuardado() {
        val storage = FakeLanguageStorage()
        LanguageController(storage).setLanguage(AppLanguage.SPANISH)
        assertEquals(AppLanguage.SPANISH, LanguageController(storage).language.value)
    }

    @Test
    fun unValorDesconocidoVuelveAlSistema() {
        val controller = LanguageController(FakeLanguageStorage("NO_EXISTE"))
        assertEquals(AppLanguage.SYSTEM, controller.language.value)
    }

    @Test
    fun siElAlmacenFallaElIdiomaSigueFuncionando() {
        val controller = LanguageController(FailingLanguageStorage())
        assertEquals(AppLanguage.SYSTEM, controller.language.value)
        controller.setLanguage(AppLanguage.ENGLISH)
        assertEquals(AppLanguage.ENGLISH, controller.language.value)
    }

    @Test
    fun cadaIdiomaTieneSuEtiqueta() {
        assertNull(AppLanguage.SYSTEM.tag)
        assertEquals("es", AppLanguage.SPANISH.tag)
        assertEquals("en", AppLanguage.ENGLISH.tag)
    }
}