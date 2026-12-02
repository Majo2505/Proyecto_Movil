package ucb.edu.bo.core.analytics

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class FirebaseAnalyticsTracker() : AnalyticsTracker {
    override fun logEvent(name: String, params: Map<String, String>)

    override fun logScreen(name: String)

    override fun setUserId(id: String?)
}