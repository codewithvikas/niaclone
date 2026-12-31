package com.example.niaclone.database.di

import android.content.Context
import androidx.room.Room
import com.example.niaclone.database.NiaCloneDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun providesNiaCloneDatabase(@ApplicationContext context: Context): NiaCloneDatabase =
        Room.databaseBuilder(
            context,
            NiaCloneDatabase::class.java,
            "nia-clone-database"
        ).build()

}