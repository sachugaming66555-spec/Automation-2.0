package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.PlatformEntity
import com.example.data.PostEntity
import com.example.data.SocialRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface AiState {
    object Idle : AiState
    object Loading : AiState
    data class Success(val response: String) : AiState
    data class Error(val message: String) : AiState
}

class SocialViewModel(private val repository: SocialRepository) : ViewModel() {

    val posts: StateFlow<List<PostEntity>> = repository.allPosts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val platforms: StateFlow<List<PlatformEntity>> = repository.allPlatforms
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    init {
        // Pre-populate platforms if empty
        viewModelScope.launch {
            repository.initializePlatforms()
        }

        // Start automated post execution loop
        viewModelScope.launch {
            while (isActive) {
                delay(8000) // Check every 8 seconds
                val now = System.currentTimeMillis()
                posts.value.forEach { post ->
                    if (post.status == "SCHEDULED" && post.scheduledTimestamp <= now) {
                        val publishedPost = post.copy(
                            status = "PUBLISHED",
                            publishedTimestamp = now,
                            likes = (15..350).random(),
                            shares = (3..98).random(),
                            comments = (2..54).random()
                        )
                        repository.updatePost(publishedPost)

                        // Slightly boost follower counts of associated connected platforms as a reward!
                        val postPlatformsList = post.platforms.split(",").map { it.trim() }
                        platforms.value.forEach { p ->
                            if (postPlatformsList.contains(p.id) && p.isConnected) {
                                val gainedFollowers = (5..35).random()
                                repository.updatePlatform(
                                    p.copy(followerCount = p.followerCount + gainedFollowers)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun schedulePost(
        content: String,
        scheduledTimestamp: Long,
        selectedPlatforms: List<String>,
        imageUrl: String? = null,
        isDraft: Boolean = false
    ) {
        viewModelScope.launch {
            val status = if (isDraft) "DRAFT" else "SCHEDULED"
            val post = PostEntity(
                content = content,
                imageUrl = imageUrl,
                scheduledTimestamp = scheduledTimestamp,
                platforms = selectedPlatforms.joinToString(", "),
                status = status
            )
            repository.insertPost(post)
        }
    }

    fun deletePost(id: Int) {
        viewModelScope.launch {
            repository.deletePost(id)
        }
    }

    fun updatePost(post: PostEntity) {
        viewModelScope.launch {
            repository.updatePost(post)
        }
    }

    fun togglePlatformConnection(platformId: String) {
        viewModelScope.launch {
            val currentList = platforms.value
            val platform = currentList.find { it.id == platformId }
            if (platform != null) {
                repository.updatePlatform(
                    platform.copy(isConnected = !platform.isConnected)
                )
            }
        }
    }

    fun clearAiState() {
        _aiState.value = AiState.Idle
    }

    fun generateAiCaption(topic: String, tone: String, platform: String) {
        viewModelScope.launch {
            _aiState.value = AiState.Loading
            try {
                val systemPrompt = "You are a professional social media marketing copywriter. " +
                        "Your goal is to write high-converting, highly engaging captions tailored to specific social media networks."
                
                val prompt = "Create an engaging social media post caption for $platform about the following topic:\n" +
                        "\"$topic\"\n\n" +
                        "Use a $tone tone of voice. Include relevant hashtags and emojis. Make sure it complies with " +
                        "standard network practices (e.g., keep X captions concise, Instagram visually evocative, LinkedIn professional and thought-provoking)."

                val responseText = GeminiClient.generateContent(prompt, systemPrompt)
                _aiState.value = AiState.Success(responseText)
            } catch (e: Exception) {
                _aiState.value = AiState.Error(e.message ?: "Failed to generate caption.")
            }
        }
    }

    fun optimizeDraftPost(content: String, targetPlatform: String) {
        viewModelScope.launch {
            _aiState.value = AiState.Loading
            try {
                val systemPrompt = "You are a social media copy-editor. Your job is to take a rough draft of a post " +
                        "and optimize it for a specific platform."

                val prompt = "Please optimize the following rough draft for the platform \"$targetPlatform\".\n\n" +
                        "Draft: \"$content\"\n\n" +
                        "Improvements to make:\n" +
                        "1. Improve readability, style, and vocabulary.\n" +
                        "2. Ensure it fits the typical format and style of $targetPlatform.\n" +
                        "3. Add 2-3 optimal hashtags and formatting (e.g., bullet points or clean spacing if helpful).\n" +
                        "4. Strictly abide by the character limits of $targetPlatform (especially X which has 280 character limits for standard accounts).\n\n" +
                        "Return only the optimized post caption."

                val responseText = GeminiClient.generateContent(prompt, systemPrompt)
                _aiState.value = AiState.Success(responseText)
            } catch (e: Exception) {
                _aiState.value = AiState.Error(e.message ?: "Failed to optimize draft.")
            }
        }
    }

    fun generateSmartHashtags(content: String) {
        viewModelScope.launch {
            _aiState.value = AiState.Loading
            try {
                val systemPrompt = "You are an SEO and hashtag optimization assistant."
                val prompt = "Generate a list of 10-15 highly relevant, trending, and targeted hashtags for a social media post with the following content:\n\n" +
                        "\"$content\"\n\n" +
                        "Return only the list of hashtags separated by spaces."

                val responseText = GeminiClient.generateContent(prompt, systemPrompt)
                _aiState.value = AiState.Success(responseText)
            } catch (e: Exception) {
                _aiState.value = AiState.Error(e.message ?: "Failed to generate hashtags.")
            }
        }
    }
}

class SocialViewModelFactory(private val repository: SocialRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SocialViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SocialViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
