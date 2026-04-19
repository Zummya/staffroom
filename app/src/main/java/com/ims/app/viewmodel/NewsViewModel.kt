package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.NewsEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.ims.app.data.model.ReactionType
import com.ims.app.data.model.NewsReactionEntity

class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val newsDao = (application as IMSApplication).database.newsDao()
    private val userDao = (application as IMSApplication).database.userDao()
    private val reactionDao = (application as IMSApplication).database.newsReactionDao()

    data class NewsPostWithMetrics(
        val news: NewsEntity,
        val likes: Int,
        val dislikes: Int
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val newsFeed: Flow<List<NewsPostWithMetrics>> = _searchQuery.flatMapLatest { query ->
        val baseFlow = if (query.isBlank()) {
            newsDao.getAll()
        } else {
            newsDao.search(query.trim())
        }
        
        baseFlow.flatMapLatest { list ->
            if (list.isEmpty()) return@flatMapLatest flowOf(emptyList<NewsPostWithMetrics>())
            
            // Combine each news item with its respective reaction counts
            combine(
                list.map { news ->
                    combine(
                        reactionDao.getCount(news.postId, ReactionType.LIKE),
                        reactionDao.getCount(news.postId, ReactionType.DISLIKE)
                    ) { likes, dislikes ->
                        NewsPostWithMetrics(news, likes, dislikes)
                    }
                }
            ) { it.toList() }
        }
    }

    private val _publishSuccess = MutableStateFlow(false)
    val publishSuccess: StateFlow<Boolean> = _publishSuccess.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun createNews(authorId: Int, title: String, body: String, imagesJson: String = "[]") {
        viewModelScope.launch {
            if (title.isNotBlank() && body.isNotBlank()) {
                newsDao.insert(
                    NewsEntity(
                        authorId = authorId,
                        title = title.trim(),
                        body = body.trim(),
                        imagesJson = imagesJson,
                        publishedOn = System.currentTimeMillis()
                    )
                )
                _publishSuccess.value = true
            }
        }
    }

    fun deleteNews(postId: Int) {
        viewModelScope.launch {
            newsDao.deleteById(postId)
        }
    }

    suspend fun getNewsById(postId: Int): NewsEntity? = newsDao.getById(postId)

    suspend fun getAuthorEmail(authorId: Int): String {
        return userDao.getById(authorId)?.email ?: "Unknown"
    }

    fun resetPublishSuccess() {
        _publishSuccess.value = false
    }

    // ── Reactions Logic ──

    fun toggleReaction(postId: Int, userId: Int, type: ReactionType) {
        viewModelScope.launch {
            val existing = reactionDao.getReaction(postId, userId).first()
            if (existing != null) {
                if (existing.reactionType == type) {
                    // Remove if same type (Toggle off)
                    reactionDao.delete(postId, userId)
                } else {
                    // Update if different type
                    reactionDao.insert(NewsReactionEntity(postId, userId, type))
                }
            } else {
                // Insert new
                reactionDao.insert(NewsReactionEntity(postId, userId, type))
            }
        }
    }

    fun getLikesCount(postId: Int): Flow<Int> = reactionDao.getCount(postId, ReactionType.LIKE)
    fun getDislikesCount(postId: Int): Flow<Int> = reactionDao.getCount(postId, ReactionType.DISLIKE)
    fun getUserReaction(postId: Int, userId: Int): Flow<NewsReactionEntity?> = reactionDao.getReaction(postId, userId)
}
