package com.example.clone.analytics

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
internal abstract class AnalyticsModule {

    @Binds
    abstract fun bindsAnalyticsHelper(analyticsHelperImpl: NoOpAnalyticsHelper): AnalyticsHelper
}