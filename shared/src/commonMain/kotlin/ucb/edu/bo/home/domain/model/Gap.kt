package ucb.edu.bo.home.domain.model

/** Brecha de tiempo libre actual entre clases. */
data class Gap(
    val freeMinutes: Int,
    val nextClass: String,
    val nextClassTime: String,
    /** Avance de la brecha entre 0f y 1f. */
    val progress: Float,
)
