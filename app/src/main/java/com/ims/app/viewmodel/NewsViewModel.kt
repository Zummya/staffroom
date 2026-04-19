package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.NewsEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val newsDao = (application as IMSApplication).database.newsDao()
    private val userDao = (application as IMSApplication).database.userDao()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val newsFeed: Flow<List<NewsEntity>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            newsDao.getAll()
        } else {
            newsDao.search(query.trim())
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
}
