package com.example.clone.analytics

import android.util.Log

/**
 * An implementation of AnalyticsHelper just writes the events to logcat. Used in builds where no
 * analytics events should be sent to a backend.
 */
const val TAG: String = "stubAnalyticsHelper"
internal class StubAnalyticsHelper : AnalyticsHelper {
    override fun logEvent(event: AnalyticsEvent) {
        Log.d(TAG,"event logged : $event")
    }
}