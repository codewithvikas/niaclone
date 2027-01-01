package com.example.niaclone.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import com.example.common.Dispatcher
import com.example.common.NiaCloneDispatcher
import com.example.common.network.di.ApplicationScope
import com.example.niaclone.datastore.IntToStringIdsMigration
import com.example.niaclone.datastore.UserPreferences
import com.example.niaclone.datastore.UserPreferencesSerializer
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

@InstallIn(SingletonComponent::class)
@Module
class DataStoreModule {

    internal fun providesUserPreferenceDataStore(
        @ApplicationContext context: Context,
        @Dispatcher(NiaCloneDispatcher.IO) ioDispatcher: CoroutineDispatcher,
        userPreferencesSerializer: UserPreferencesSerializer,
        @ApplicationScope scope: CoroutineScope
    ): DataStore<UserPreferences> =
        DataStoreFactory.create(
            serializer = userPreferencesSerializer,
            scope = scope,
            migrations = listOf(IntToStringIdsMigration)
        ) {
            context.dataStoreFile("user_preferences.pb")
        }
}