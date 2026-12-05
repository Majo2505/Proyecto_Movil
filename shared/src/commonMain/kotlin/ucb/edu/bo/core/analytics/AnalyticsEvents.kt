package ucb.edu.bo.core.analytics

object AnalyticsEvents {
    const val SCREEN_VIEW = "screen_view"
    const val LOGIN_SUCCESS = "login_success"
    const val LOGOUT = "logout"
    const val MOOD_SELECTED = "mood_selected"
    const val SUGGESTION_STARTED = "suggestion_started"
    const val TIMER_COMPLETED = "timer_completed"
    const val ACTIVITY_JOINED = "activity_joined"
    const val ACTIVITY_CREATED = "activity_created"
    const val EVENT_OPENED = "event_opened"
    const val THEME_CHANGED = "theme_changed"
}

object AnalyticsParams {
    const val SCREEN_NAME = "screen_name"
    const val MOOD = "mood"
    const val CATEGORY = "category"
    const val EVENT_ID = "event_id"
    const val MODE = "mode"
    const val METHOD = "method"
    const val ACTIVITY_ID = "activity_id"
    const val MINUTES = "minutes"
}

object AnalyticsScreens {
    const val HOME = "home"
    const val MOOD = "mood"
    const val SUGGESTIONS = "suggestions"
    const val TIMER = "timer"
    const val PROFILE = "profile"
}