package ucb.edu.bo.core.data

import ucb.edu.bo.core.domain.Category

fun String.toCategory(): Category = Category.entries.firstOrNull { it.name == this } ?: Category.ESTUDIO
