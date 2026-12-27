package com.example.model.data

/** An entity that holds the search result */
data class SearchResult(
    val topics: List<Topic>,
    val newsResource: List<NewsResource>
)
