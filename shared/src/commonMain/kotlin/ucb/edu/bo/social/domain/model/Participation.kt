package ucb.edu.bo.social.domain.model

typealias LiveParticipants = Map<Int, Set<String>>

private val InvalidKeyCharacters = mapOf(
    '%' to "%25",
    '.' to "%2E",
    '#' to "%23",
    '$' to "%24",
    '[' to "%5B",
    ']' to "%5D",
    '/' to "%2F",
)

fun participantKey(userId: String): String =
    userId.map { char -> InvalidKeyCharacters[char] ?: char.toString() }.joinToString("")

fun applyParticipants(
    activities: List<SocialActivity>,
    participants: LiveParticipants,
    userId: String?,
): List<SocialActivity> {
    val key = userId?.let(::participantKey)
    return activities.map { activity ->
        val live = participants[activity.id].orEmpty()
        activity.copy(people = activity.people + live.size, joined = key != null && key in live)
    }
}
