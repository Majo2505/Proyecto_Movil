package ucb.edu.bo.core.localization

interface LanguageStorage {
    fun read(): String?

    fun save(value: String)
}