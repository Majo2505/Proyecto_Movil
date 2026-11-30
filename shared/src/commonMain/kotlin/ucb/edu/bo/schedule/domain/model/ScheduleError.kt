package ucb.edu.bo.schedule.domain.model

enum class ScheduleError {
    LOGIN_REQUIRED,
    EMPTY_NAME,
    INVALID_DAY,
    INVALID_START,
    INVALID_END,
    END_BEFORE_START,
    OVERLAP,
}

class ScheduleException(val error: ScheduleError) : IllegalStateException(error.name)
