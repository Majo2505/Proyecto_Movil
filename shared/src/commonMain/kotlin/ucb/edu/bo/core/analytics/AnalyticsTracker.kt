package ucb.edu.bo.core.analytics

interface AnalyticsTracker {
    fun logEvent(name: String, params: Map<String, String> = emptyMap())

    fun logScreen(name: String)

    fun setUserId(id: String?)
}