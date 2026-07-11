package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PlatformEntity
import com.example.data.PostEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SocialViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val platforms by viewModel.platforms.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) } // 0: Queue, 1: AI Composer, 2: Channels

    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "SocialSync Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "SocialSync",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI Marketing Automation",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Engine status indicator
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF4CAF50), CircleShape)
                            )
                            Text(
                                text = "Automation Active",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Default.Schedule else Icons.Outlined.Schedule,
                            contentDescription = "Queue"
                        )
                    },
                    label = { Text("Queue") },
                    modifier = Modifier.testTag("tab_queue")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Default.AutoAwesome else Icons.Outlined.AutoAwesome,
                            contentDescription = "AI Composer"
                        )
                    },
                    label = { Text("AI Composer") },
                    modifier = Modifier.testTag("tab_composer")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 2) Icons.Default.Hub else Icons.Outlined.Hub,
                            contentDescription = "Channels"
                        )
                    },
                    label = { Text("Channels") },
                    modifier = Modifier.testTag("tab_channels")
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> QueueTab(
                    posts = posts,
                    onDelete = { viewModel.deletePost(it) },
                    onPostNow = { post ->
                        viewModel.updatePost(
                            post.copy(
                                status = "PUBLISHED",
                                publishedTimestamp = System.currentTimeMillis(),
                                likes = (20..310).random(),
                                shares = (5..85).random(),
                                comments = (3..42).random()
                            )
                        )
                    },
                    onMoveToDrafts = { post ->
                        viewModel.updatePost(post.copy(status = "DRAFT"))
                    },
                    onSelectComposeTab = { selectedTab = 1 }
                )
                1 -> ComposerTab(
                    viewModel = viewModel,
                    platforms = platforms,
                    aiState = aiState,
                    onSubmit = { content, delayMs, selectedPlats, isDraft ->
                        val scheduleTime = System.currentTimeMillis() + delayMs
                        viewModel.schedulePost(
                            content = content,
                            scheduledTimestamp = scheduleTime,
                            selectedPlatforms = selectedPlats,
                            isDraft = isDraft
                        )
                        viewModel.clearAiState()
                        selectedTab = 0 // Return to Queue to see it schedule
                    }
                )
                2 -> ChannelsTab(
                    platforms = platforms,
                    posts = posts,
                    onToggleConnection = { viewModel.togglePlatformConnection(it) }
                )
            }
        }
    }
}

// --- QUEUE TAB ---

@Composable
fun QueueTab(
    posts: List<PostEntity>,
    onDelete: (Int) -> Unit,
    onPostNow: (PostEntity) -> Unit,
    onMoveToDrafts: (PostEntity) -> Unit,
    onSelectComposeTab: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, SCHEDULED, PUBLISHED, DRAFT

    val filteredPosts = remember(posts, selectedFilter) {
        when (selectedFilter) {
            "SCHEDULED" -> posts.filter { it.status == "SCHEDULED" }
            "PUBLISHED" -> posts.filter { it.status == "PUBLISHED" }
            "DRAFT" -> posts.filter { it.status == "DRAFT" }
            else -> posts
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Horizontal Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf("ALL", "SCHEDULED", "PUBLISHED", "DRAFT")
            filters.forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = filter.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        if (filteredPosts.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PostAdd,
                        contentDescription = "No posts found",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "No Posts Found",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (selectedFilter == "ALL") {
                            "Get started by writing and scheduling your first automated social media campaign."
                        } else {
                            "No posts match the selected filter '$selectedFilter'."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onSelectComposeTab,
                        modifier = Modifier.testTag("create_first_post_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Post")
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onDelete = { onDelete(post.id) },
                        onPostNow = { onPostNow(post) },
                        onMoveToDrafts = { onMoveToDrafts(post) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun PostCard(
    post: PostEntity,
    onDelete: () -> Unit,
    onPostNow: () -> Unit,
    onMoveToDrafts: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Platforms + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Target platforms list
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    post.platforms.split(",").map { it.trim() }.forEach { platform ->
                        PlatformIconBadge(platform = platform)
                    }
                }

                // Status Badge
                val badgeColor = when (post.status) {
                    "PUBLISHED" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                    "SCHEDULED" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
                    else -> Color(0xFFECEFF1) to Color(0xFF455A64) // DRAFT
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.first
                ) {
                    Text(
                        text = post.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor.second
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body content
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (post.status == "PUBLISHED") Icons.Default.CheckCircle else Icons.Default.Schedule,
                        contentDescription = "Time Icon",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (post.status == "PUBLISHED") {
                            "Published ${formatRelativeTime(post.publishedTimestamp ?: post.scheduledTimestamp)}"
                        } else {
                            "Schedule: ${formatTimestamp(post.scheduledTimestamp)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive Engagement Metrics for PUBLISHED posts
            if (post.status == "PUBLISHED") {
                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EngagementMetric(icon = Icons.Default.FavoriteBorder, count = post.likes, label = "Likes")
                    EngagementMetric(icon = Icons.Default.ChatBubbleOutline, count = post.comments, label = "Comments")
                    EngagementMetric(icon = Icons.Default.Loop, count = post.shares, label = "Shares")
                }
            }

            // Action row for Draft/Scheduled
            if (post.status != "PUBLISHED") {
                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_post_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Post",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }

                    if (post.status == "SCHEDULED") {
                        TextButton(onClick = onMoveToDrafts) {
                            Text("Move to Drafts")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onPostNow,
                            modifier = Modifier.testTag("post_now_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Post", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Post Now")
                        }
                    } else if (post.status == "DRAFT") {
                        Button(
                            onClick = onPostNow, // Publishes instantly
                            modifier = Modifier.testTag("publish_draft_button")
                        ) {
                            Text("Publish Now")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EngagementMetric(icon: ImageVector, count: Int, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PlatformIconBadge(platform: String) {
    val config = when (platform) {
        "X" -> Color(0xFF111111) to "X"
        "LinkedIn" -> Color(0xFF0A66C2) to "In"
        "Instagram" -> Color(0xFFE1306C) to "IG"
        "Facebook" -> Color(0xFF1877F2) to "FB"
        else -> Color.DarkGray to "S"
    }

    Box(
        modifier = Modifier
            .size(24.dp)
            .background(config.first, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = config.second,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}


// --- COMPOSER TAB ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposerTab(
    viewModel: SocialViewModel,
    platforms: List<PlatformEntity>,
    aiState: AiState,
    onSubmit: (content: String, delayMs: Long, selectedPlatforms: List<String>, isDraft: Boolean) -> Unit
) {
    var contentText by remember { mutableStateOf("") }
    val selectedPlatforms = remember { mutableStateListOf<String>() }

    // Initialize with connected platforms automatically
    LaunchedEffect(platforms) {
        if (selectedPlatforms.isEmpty()) {
            platforms.filter { it.isConnected }.forEach {
                selectedPlatforms.add(it.id)
            }
        }
    }

    // Time delay selector
    var selectedTimePresetIndex by remember { mutableStateOf(0) }
    val timePresets = listOf(
        "In 15 seconds (Test Mode)" to 15000L,
        "In 1 hour" to 3600000L,
        "In 4 hours" to 14400000L,
        "Tomorrow morning" to 86400000L
    )

    // Gemini Caption Assistant states
    var isAssistantExpanded by remember { mutableStateOf(false) }
    var assistantTopic by remember { mutableStateOf("") }
    var selectedTone by remember { mutableStateOf("Professional") }
    var selectedTargetPlatform by remember { mutableStateOf("X") }

    val focusManager = LocalFocusManager.current

    // Observe AI changes
    LaunchedEffect(aiState) {
        if (aiState is AiState.Success) {
            contentText = aiState.response
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Platform Selection Row
        item {
            Text(
                text = "Target Platforms",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                platforms.forEach { platform ->
                    val isSelected = selectedPlatforms.contains(platform.id)
                    val isConnected = platform.isConnected

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (isConnected) {
                                if (isSelected) selectedPlatforms.remove(platform.id)
                                else selectedPlatforms.add(platform.id)
                            }
                        },
                        label = {
                            Text("${platform.platformName} (${if (isConnected) platform.username else "Offline"})")
                        },
                        leadingIcon = {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.Add, contentDescription = "Unselected", modifier = Modifier.size(16.dp))
                            }
                        },
                        enabled = isConnected,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        // Post Composer Text Area
        item {
            OutlinedTextField(
                value = contentText,
                onValueChange = { contentText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .testTag("post_text_input"),
                placeholder = { Text("What would you like to share automatically across your social channels?") },
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            // Dynamic Character Warnings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${contentText.length} characters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (selectedPlatforms.contains("X") && contentText.length > 280) {
                    Text(
                        text = "Exceeds X (Twitter) 280 char limit!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Time Presets
        item {
            Text(
                text = "Scheduling Automation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timePresets.forEachIndexed { index, (label, _) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedTimePresetIndex = index }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTimePresetIndex == index,
                                onClick = { selectedTimePresetIndex = index }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selectedTimePresetIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Expanded Gemini Assistant Panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAssistantExpanded = !isAssistantExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Gemini",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Gemini Marketing Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = if (isAssistantExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand Assistant"
                        )
                    }

                    AnimatedVisibility(
                        visible = isAssistantExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "AI Caption Generator",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = assistantTopic,
                                onValueChange = { assistantTopic = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Describe what your post is about... e.g., grand opening of our tech café") },
                                textStyle = MaterialTheme.typography.bodyMedium,
                                shape = RoundedCornerShape(8.dp)
                            )

                            // Assistant Tone selectors
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val tones = listOf("Professional", "Playful", "Bold", "Insightful")
                                tones.forEach { tone ->
                                    val isToneSelected = selectedTone == tone
                                    ElevatedFilterChip(
                                        selected = isToneSelected,
                                        onClick = { selectedTone = tone },
                                        label = { Text(tone, fontSize = 12.sp) }
                                    )
                                }
                            }

                            // Platform Selector inside assistant
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Target Platform style:", style = MaterialTheme.typography.bodySmall)
                                val targetPlats = listOf("X", "LinkedIn", "Instagram")
                                targetPlats.forEach { plat ->
                                    val isPlatSelected = selectedTargetPlatform == plat
                                    ElevatedFilterChip(
                                        selected = isPlatSelected,
                                        onClick = { selectedTargetPlatform = plat },
                                        label = { Text(plat, fontSize = 12.sp) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Clear prompt option
                                TextButton(
                                    onClick = {
                                        assistantTopic = ""
                                        viewModel.clearAiState()
                                    }
                                ) {
                                    Text("Reset")
                                }

                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.generateAiCaption(
                                            topic = assistantTopic,
                                            tone = selectedTone,
                                            platform = selectedTargetPlatform
                                        )
                                    },
                                    enabled = assistantTopic.isNotEmpty() && aiState !is AiState.Loading,
                                    modifier = Modifier.testTag("generate_caption_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate Caption")
                                }
                            }

                            // Output section
                            when (aiState) {
                                is AiState.Loading -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                }
                                is AiState.Success -> {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "Suggested Content:",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = aiState.response,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                                is AiState.Error -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = aiState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                else -> {}
                            }

                            // Quick Actions: Optimize current post / Get Hashtags
                            Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.optimizeDraftPost(
                                            contentText,
                                            selectedPlatforms.firstOrNull() ?: "X"
                                        )
                                    },
                                    enabled = contentText.isNotEmpty() && aiState !is AiState.Loading,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Optimize Text", fontSize = 11.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.generateSmartHashtags(contentText)
                                    },
                                    enabled = contentText.isNotEmpty() && aiState !is AiState.Loading,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Suggest Tags", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Primary Composer buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSubmit(
                            contentText,
                            timePresets[selectedTimePresetIndex].second,
                            selectedPlatforms.toList(),
                            true // isDraft
                        )
                    },
                    enabled = contentText.isNotEmpty() && selectedPlatforms.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Draft")
                }

                Button(
                    onClick = {
                        onSubmit(
                            contentText,
                            timePresets[selectedTimePresetIndex].second,
                            selectedPlatforms.toList(),
                            false // isDraft (Scheduled)
                        )
                    },
                    enabled = contentText.isNotEmpty() && selectedPlatforms.isNotEmpty(),
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("schedule_post_button")
                ) {
                    Icon(Icons.Default.ScheduleSend, contentDescription = "Schedule")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Schedule Post")
                }
            }
        }
    }
}


// --- CHANNELS TAB ---

@Composable
fun ChannelsTab(
    platforms: List<PlatformEntity>,
    posts: List<PostEntity>,
    onToggleConnection: (String) -> Unit
) {
    val totalFollowers = remember(platforms) {
        platforms.filter { it.isConnected }.sumOf { it.followerCount }
    }

    val totalPublished = remember(posts) {
        posts.count { it.status == "PUBLISHED" }
    }

    val totalLikes = remember(posts) {
        posts.filter { it.status == "PUBLISHED" }.sumOf { it.likes }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytics Summary Cards
        item {
            Text(
                text = "Analytics Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnalyticsStatCard(
                    title = "Total Audience",
                    value = totalFollowers.toString(),
                    icon = Icons.Default.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsStatCard(
                    title = "Automated Posts",
                    value = totalPublished.toString(),
                    icon = Icons.Default.Publish,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsStatCard(
                    title = "Total Likes",
                    value = totalLikes.toString(),
                    icon = Icons.Default.Favorite,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Custom drawn Analytics Canvas Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Audience Engagement Trends",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Automated post engagement over current campaign",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    EngagementLineChart(
                        points = listOf(40f, 65f, 52f, 85f, 110f, 95f, 130f, 155f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                }
            }
        }

        // Channel List
        item {
            Text(
                text = "Social Channels",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(platforms, key = { it.id }) { platform ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (platform.isConnected) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlatformIconBadge(platform = platform.id)
                        Column {
                            Text(
                                text = platform.platformName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (platform.isConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Text(
                                text = if (platform.isConnected) platform.username else "Disconnected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (platform.isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (platform.isConnected) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${platform.followerCount}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "followers",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = platform.isConnected,
                            onCheckedChange = { onToggleConnection(platform.id) },
                            modifier = Modifier.testTag("platform_switch_${platform.id.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EngagementLineChart(
    points: List<Float>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val maxPoint = points.maxOrNull() ?: 1f
        val minPoint = points.minOrNull() ?: 0f
        val delta = (maxPoint - minPoint).let { if (it == 0f) 1f else it }

        val spacingX = width / (points.size - 1)

        // Draw horizontal grid lines
        val gridLinesCount = 4
        for (i in 0..gridLinesCount) {
            val y = height * i / gridLinesCount
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Construct Path
        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { index, value ->
            val cx = index * spacingX
            // Normalize Y to range 0-1 and flip for Android Coordinates (0 is top)
            val normalizedY = (value - minPoint) / delta
            val cy = height - (normalizedY * height * 0.8f) - (height * 0.1f) // 10% safety padding top/bottom

            if (index == 0) {
                path.moveTo(cx, cy)
                fillPath.moveTo(cx, height)
                fillPath.lineTo(cx, cy)
            } else {
                val prevX = (index - 1) * spacingX
                val prevValue = points[index - 1]
                val prevNormalizedY = (prevValue - minPoint) / delta
                val prevCy = height - (prevNormalizedY * height * 0.8f) - (height * 0.1f)

                // Draw a beautiful bezier curve between adjacent nodes
                val controlPointX1 = prevX + spacingX / 2f
                val controlPointY1 = prevCy
                val controlPointX2 = prevX + spacingX / 2f
                val controlPointY2 = cy

                path.cubicTo(
                    controlPointX1, controlPointY1,
                    controlPointX2, controlPointY2,
                    cx, cy
                )

                fillPath.cubicTo(
                    controlPointX1, controlPointY1,
                    controlPointX2, controlPointY2,
                    cx, cy
                )
            }

            if (index == points.size - 1) {
                fillPath.lineTo(cx, height)
                fillPath.close()
            }
        }

        // Draw dynamic gradient fill
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.3f),
                    Color.Transparent
                )
            )
        )

        // Draw main line
        drawPath(
            path = path,
            color = primaryColor,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw nodes/points
        points.forEachIndexed { index, value ->
            val cx = index * spacingX
            val normalizedY = (value - minPoint) / delta
            val cy = height - (normalizedY * height * 0.8f) - (height * 0.1f)

            // Draw outer glow ring
            drawCircle(
                color = secondaryColor.copy(alpha = 0.4f),
                radius = 7.dp.toPx(),
                center = Offset(cx, cy)
            )

            // Draw inner solid dot
            drawCircle(
                color = primaryColor,
                radius = 4.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}


// --- UTILITIES ---

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 0 -> "Upcoming"
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        else -> {
            val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}
