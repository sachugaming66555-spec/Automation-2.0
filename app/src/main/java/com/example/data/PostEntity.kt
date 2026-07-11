package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val imageUrl: String? = null,
    val scheduledTimestamp: Long, // Epoch millisecond
    val platforms: String, // Comma separated platforms, e.g., "X,LinkedIn"
    val status: String, // "DRAFT", "SCHEDULED", "PUBLISHED"
    val publishedTimestamp: Long? = null,
    val likes: Int = 0,
    val shares: Int = 0,
    val comments: Int = 0
)
