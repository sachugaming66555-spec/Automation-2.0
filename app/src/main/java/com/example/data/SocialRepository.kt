package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SocialRepository(private val socialDao: SocialDao) {
    val allPosts: Flow<List<PostEntity>> = socialDao.getAllPosts()
    val allPlatforms: Flow<List<PlatformEntity>> = socialDao.getAllPlatforms()

    suspend fun getPostById(id: Int): PostEntity? = socialDao.getPostById(id)

    suspend fun insertPost(post: PostEntity): Long = socialDao.insertPost(post)

    suspend fun updatePost(post: PostEntity) = socialDao.updatePost(post)

    suspend fun deletePost(id: Int) = socialDao.deletePostById(id)

    suspend fun insertPlatform(platform: PlatformEntity) = socialDao.insertPlatform(platform)

    suspend fun updatePlatform(platform: PlatformEntity) = socialDao.updatePlatform(platform)

    suspend fun initializePlatforms() {
        val current = socialDao.getAllPlatforms().first()
        if (current.isEmpty()) {
            val defaults = listOf(
                PlatformEntity("X", "X (Twitter)", "@marketing_pro", true, 1420, "X_profile"),
                PlatformEntity("LinkedIn", "LinkedIn", "Professional Sync", true, 890, "LI_profile"),
                PlatformEntity("Instagram", "Instagram", "@socialsync_creatives", false, 4350, "IG_profile"),
                PlatformEntity("Facebook", "Facebook Page", "SocialSync Marketing", false, 2150, "FB_profile")
            )
            socialDao.insertPlatforms(defaults)
        }
    }
}
