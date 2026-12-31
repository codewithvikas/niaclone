package com.example.niaclone.database.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.model.data.NewsResource
import com.example.model.data.Topic

data class PopulatedNewsResource(
    @Embedded
    val entity: NewsResourceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NewsResourceTopicCrossRef::class,
            parentColumn = "news_resource_id",
            entityColumn = "topic_id"
        ),
    )
    val topics: List<TopicEntity>
)

fun PopulatedNewsResource.asExternalModel() = NewsResource(
    id = entity.id,
    title = entity.title,
    url = entity.url,
    content = entity.content,
    publishedDate = entity.publishedDate,
    headerImageUrl = entity.headerImageUrl,
    type = entity.type,
    topics = topics.map { it.asExternalModel() }
)

