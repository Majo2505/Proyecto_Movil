package ucb.edu.bo.social.domain.model

import ucb.edu.bo.core.designsystem.Category

data class SocialActivity(
    val id: Int,
    val title: String,
    val description: String,
    val place: String,
    val minutes: Int,
    val people: Int,
    val category: Category,
    /** true si el usuario ya se unió (solo puede unirse una vez). */
    val joined: Boolean = false,
)
