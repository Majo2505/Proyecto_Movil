package ucb.edu.bo.signin.domain.model

/** Usuario con sesion iniciada. */
data class UserModel(
    val id: String,
    val email: String,
    val token: String,
)