package com.example.niaclone.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant

/*
Define a db entity that stored recent search queries
 */
@Entity(
    tableName = "recentSearchQueries"
)
data class RecentSearchQueryEntity(
    @PrimaryKey
    val query: String,
    val queriedDate: Instant
) {
}