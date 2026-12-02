package ucb.edu.bo.core.analytics

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class FirebaseAnalyticsTracker actual constructor() : AnalyticsTracker {

    actual override fun logEvent(name: String, params: Map<String, String>) = Unit

    actual override fun logScreen(name: String) = Unit

    actual override fun setUserId(id: String?) = Unit
}