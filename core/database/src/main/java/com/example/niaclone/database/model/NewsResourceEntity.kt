package com.example.niaclone.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.data.NewsResource
import com.example.model.data.Topic
import kotlinx.datetime.Instant

@Entity(tableName = "news_resources")
data class NewsResourceEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val url: String,
    @ColumnInfo(name = "header_image_url")
    val headerImageUrl: String,
    @ColumnInfo(name = "publish_date")
    val publishedDate: Instant,
    val type: String,
)


fun NewsResourceEntity.asExternalModel(): NewsResource = NewsResource(
    id = id,
    title = title,
    content = content,
    url = url,
    headerImageUrl = headerImageUrl,
    publishedDate = publishedDate,
    type = type,
    topics = emptyList()
)
