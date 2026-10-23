package ucb.edu.bo.signin.domain.vo

import kotlin.jvm.JvmInline

@JvmInline
value class Email(val value: String) {
    /** Valido si tiene una sola @, texto antes y un punto con texto despues de la @. */
    fun isValid(): Boolean {
        val at = value.indexOf('@')
        return at > 0 &&
            at == value.lastIndexOf('@') &&
            value.indexOf('.', at) > at + 1 &&
            !value.endsWith(".")
    }
}