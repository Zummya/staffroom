package com.ims.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import com.ims.app.data.model.CommentEntity
import com.ims.app.data.model.ReactionType
import com.ims.app.data.model.NewsEntity
import com.ims.app.data.model.Role
import com.ims.app.data.model.UserEntity
import com.ims.app.viewmodel.CommentViewModel
import com.ims.app.viewmodel.NewsViewModel
import com.ims.app.ui.components.HtmlText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    postId: Int,
    currentUser: UserEntity,
    newsViewModel: NewsViewModel,
    commentViewModel: CommentViewModel,
    onBack: () -> Unit
) {
    var news by remember { mutableStateOf<NewsEntity?>(null) }
    var authorEmail by remember { mutableStateOf("") }
    val comments by remember(postId) { commentViewModel.getCommentsByPost(postId) }.collectAsState(initial = emptyList())
    var commentText by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val canManage = currentUser.role == Role.ACADS_ADMIN || currentUser.role == Role.DEAN
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()) }

    val likes by newsViewModel.getLikesCount(postId).collectAsState(initial = 0)
    val dislikes by newsViewModel.getDislikesCount(postId).collectAsState(initial = 0)
    val userReaction by newsViewModel.getUserReaction(postId, currentUser.userId).collectAsState(initial = null as com.ims.app.data.model.NewsReactionEntity?)

    // Derived counts or display logic if needed
    val netScore = likes - dislikes

    LaunchedEffect(postId) {
        news = newsViewModel.getNewsById(postId)
        news?.let {
            authorEmail = newsViewModel.getAuthorEmail(it.authorId)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Post") },
            text = { Text("Are you sure you want to delete this news post? All comments will also be deleted.") },
            confirmButton = {
                Button(
                    onClick = {
                        newsViewModel.deleteNews(postId)
                        showDeleteDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("News Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (canManage) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            news?.let { newsItem ->
                // Title
                item {
                    Text(
                        text = newsItem.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Meta
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = authorEmail,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = dateFormat.format(Date(newsItem.publishedOn)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Body
                item {
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    // Render body with RTF HTML
                    HtmlText(
                        html = newsItem.body,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Engagement Bar (Material 3 Reddit Style)
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Upvote Chip
                        val isUpvoted = userReaction?.reactionType == ReactionType.LIKE
                        AssistChip(
                            onClick = { newsViewModel.toggleReaction(postId, currentUser.userId, ReactionType.LIKE) },
                            label = { Text(likes.toString()) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isUpvoted) Icons.Filled.KeyboardArrowUp else Icons.Outlined.KeyboardArrowUp,
                                    contentDescription = "Upvote",
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            colors = if (isUpvoted) {
                                AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    leadingIconContentColor = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                AssistChipDefaults.assistChipColors()
                            }
                        )

                        // Downvote Chip
                        val isDownvoted = userReaction?.reactionType == ReactionType.DISLIKE
                        AssistChip(
                            onClick = { newsViewModel.toggleReaction(postId, currentUser.userId, ReactionType.DISLIKE) },
                            label = { Text(dislikes.toString()) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isDownvoted) Icons.Filled.KeyboardArrowDown else Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Downvote",
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            colors = if (isDownvoted) {
                                AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    labelColor = MaterialTheme.colorScheme.onErrorContainer,
                                    leadingIconContentColor = MaterialTheme.colorScheme.error
                                )
                            } else {
                                AssistChipDefaults.assistChipColors()
                            }
                        )
                    }
                }

                // Image Attachments
                item {
                    val uris = remember(newsItem.imagesJson) {
                        try {
                            val array = JSONArray(newsItem.imagesJson)
                            List(array.length()) { i -> array.getString(i) }
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }
                    if (uris.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(uris, key = { it }) { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "News Attachment",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                        }
                    }
                }

                // Comments header
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Comments (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Add comment
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                placeholder = { Text("Write a comment...") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium
                            )
                            IconButton(
                                onClick = {
                                    if (commentText.isNotBlank()) {
                                        commentViewModel.postComment(postId, currentUser.userId, commentText)
                                        commentText = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Post comment", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Comments list
                if (comments.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No comments yet. Be the first to comment!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(comments, key = { it.commentId }) { comment ->
                        CommentCard(
                            comment = comment,
                            currentUser = currentUser,
                            commentViewModel = commentViewModel,
                            dateFormat = dateFormat
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CommentCard(
    comment: CommentEntity,
    currentUser: UserEntity,
    commentViewModel: CommentViewModel,
    dateFormat: SimpleDateFormat
) {
    var authorEmail by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val canDelete = commentViewModel.canDeleteComment(comment, currentUser.userId, currentUser.role)

    LaunchedEffect(comment.authorId) {
        authorEmail = commentViewModel.getAuthorEmail(comment.authorId)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val isDeleted = comment.isDeletedByUser || comment.isDeletedByModerator
            val canManage = currentUser.role == Role.ACADS_ADMIN || currentUser.role == Role.DEAN

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (isDeleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = authorEmail,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDeleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else Color.Unspecified
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dateFormat.format(Date(comment.postedOn)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (canDelete && !isDeleted) {
                        IconButton(
                            onClick = { 
                                val isModAction = currentUser.userId != comment.authorId && canManage
                                commentViewModel.deleteComment(comment.commentId, isModAction) 
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Delete comment",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            val commentDisplayContent = when {
                comment.isDeletedByModerator -> "[Removed by moderator]"
                comment.isDeletedByUser -> "[Comment deleted]"
                else -> comment.content
            }
            Text(
                text = commentDisplayContent,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDeleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else Color.Unspecified,
                fontWeight = if (isDeleted) FontWeight.Light else FontWeight.Normal
            )
        }
    }
}
