package com.example.niaclone.database.di

import com.example.niaclone.database.NiaCloneDatabase
import com.example.niaclone.database.dao.NewsResourceDao
import com.example.niaclone.database.dao.RecentSearchQueryDao
import com.example.niaclone.database.dao.TopicDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DaosModule {

    @Provides
    fun providesTopicsDao(database: NiaCloneDatabase): TopicDao = database.topicDao()

    @Provides
    fun newsResourcesDao(database: NiaCloneDatabase): NewsResourceDao = database.newsResourceDao()

    @Provides
    fun recentSearchQueryDao(database: NiaCloneDatabase): RecentSearchQueryDao =
        database.recentSearchQueryDao()

}