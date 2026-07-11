package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "platforms")
data class PlatformEntity(
    @PrimaryKey val id: String, // "X", "LinkedIn", "Instagram", "Facebook"
    val platformName: String,
    val username: String,
    val isConnected: Boolean,
    val followerCount: Int,
    val profileImageSeed: String
)
