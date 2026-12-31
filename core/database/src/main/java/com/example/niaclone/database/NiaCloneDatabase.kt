package com.example.niaclone.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.niaclone.database.dao.NewsResourceDao
import com.example.niaclone.database.dao.NewsResourceFtsDao
import com.example.niaclone.database.dao.RecentSearchQueryDao
import com.example.niaclone.database.dao.TopicDao
import com.example.niaclone.database.dao.TopicFtsDao
import com.example.niaclone.database.model.NewsResourceEntity
import com.example.niaclone.database.model.NewsResourceFtsEntity
import com.example.niaclone.database.model.NewsResourceTopicCrossRef
import com.example.niaclone.database.model.RecentSearchQueryEntity
import com.example.niaclone.database.model.TopicEntity
import com.example.niaclone.database.model.TopicFtsEntity

@Database(
    version = 1,
    entities = [
        NewsResourceEntity::class,
        NewsResourceTopicCrossRef::class,
        TopicEntity::class,
        RecentSearchQueryEntity::class,
        TopicFtsEntity::class,
        NewsResourceFtsEntity::class
    ],
    exportSchema = true
)
@TypeConverters(InstantConverter::class)
internal abstract class NiaCloneDatabase : RoomDatabase() {

    abstract fun topicDao(): TopicDao
    abstract fun newsResourceDao(): NewsResourceDao
    abstract fun recentSearchQueryDao(): RecentSearchQueryDao

    abstract fun topicFtsDao(): TopicFtsDao
    abstract fun newsResourceFtsDao(): NewsResourceFtsDao
}