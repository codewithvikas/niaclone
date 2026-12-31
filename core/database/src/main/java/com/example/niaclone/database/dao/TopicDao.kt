package com.example.niaclone.database.dao

import androidx.room.Dao
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.model.data.Topic
import com.example.niaclone.database.model.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {

    @Query(
        value = """
            SELECT * from topics
            where id = :topicId
        """
    )
    fun getTopicEntity(topicId: String): Flow<TopicEntity>

    @Query(
        value = "SELECT * from topics"
    )
    fun getTopicEntities(): Flow<List<TopicEntity>>

    @Query(value = "SELECT * from topics")
    suspend fun getOneOffTopicEntities(): List<TopicEntity>

    @Query(
        value = """
            SELECT * from topics WHERE id IN (:ids)
        """
    )
    fun getTopicEntities(ids: Set<String>): Flow<List<TopicEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrIgnoreTopics(topicEntities: List<TopicEntity>)

    @Upsert
    suspend fun upsertTopics(entities: List<TopicEntity>)

    @Query(
        value = """
        DELETE FROM topics
        WHERE id in (:ids)
    """
    )
    suspend fun deleteTopics(ids: List<String>)
}