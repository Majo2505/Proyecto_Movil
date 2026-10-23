package ucb.edu.bo.core.designsystem

interface ThemeStorage {
    fun read(): String?

    fun save(value: String)
}
