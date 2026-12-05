package ucb.edu.bo.social.domain.model

enum class SocialError { EMPTY_TITLE, EMPTY_PLACE, DURATION_RANGE }

class SocialException(val error: SocialError) : IllegalArgumentException(error.name)
