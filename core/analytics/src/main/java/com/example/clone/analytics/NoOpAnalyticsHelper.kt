package com.example.clone.analytics

/*
Implementation of AnalyticsHelper which does nothing. Useful for tests and previews.
*/
internal class NoOpAnalyticsHelper : AnalyticsHelper {
    override fun logEvent(event: AnalyticsEvent) = Unit
}