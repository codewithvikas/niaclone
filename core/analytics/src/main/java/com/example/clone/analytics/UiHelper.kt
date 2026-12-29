package com.example.clone.analytics

import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalAnalyticsHelper = staticCompositionLocalOf { NoOpAnalyticsHelper() }