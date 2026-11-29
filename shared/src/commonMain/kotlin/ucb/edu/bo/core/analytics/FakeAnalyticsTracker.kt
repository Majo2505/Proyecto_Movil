package ucb.edu.bo.core.analytics

data class TrackedEvent(val name: String, val params: Map<String, String> = emptyMap())

class FakeAnalyticsTracker : AnalyticsTracker {

    private val _events = mutableListOf<TrackedEvent>()
    val events: List<TrackedEvent> get() = _events.toList()

    var userId: String? = null
        private set

    override fun logEvent(name: String, params: Map<String, String>) {
        _events.add(TrackedEvent(name, params))
    }

    override fun logScreen(name: String) {
        logEvent(AnalyticsEvents.SCREEN_VIEW, mapOf(AnalyticsParams.SCREEN_NAME to name))
    }

    override fun setUserId(id: String?) {
        userId = id
    }

    fun eventNames(): List<String> = _events.map { it.name }

    fun clear() {
        _events.clear()
        userId = null
    }
}