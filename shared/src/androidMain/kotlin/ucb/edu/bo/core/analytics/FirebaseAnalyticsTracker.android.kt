package ucb.edu.bo.core.analytics

import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class FirebaseAnalyticsTracker actual constructor() : AnalyticsTracker {

    private val analytics by lazy { Firebase.analytics }

    actual override fun logEvent(name: String, params: Map<String, String>) {
        val bundle = Bundle()
        params.forEach { (key, value) -> bundle.putString(key, value) }
        analytics.logEvent(name, bundle)
    }

    actual override fun logScreen(name: String) {
        logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, mapOf(FirebaseAnalytics.Param.SCREEN_NAME to name))
    }

    actual override fun setUserId(id: String?) {
        analytics.setUserId(id)
    }
}