package com.example.model.data

import kotlinx.datetime.Instant

/**
 * External data layer representation of a fully populated NiA news resource
 */
data class NewsResource(
    val id: String,
    val title: String,
    val content: String,
    val url: String,
    val headImageUrl: String,
    val publishDate: Instant,
    val type: String,
    val topics: List<Topic>
)
