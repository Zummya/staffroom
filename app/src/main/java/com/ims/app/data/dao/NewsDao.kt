package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.NewsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(news: NewsEntity)

    @Delete
    suspend fun delete(news: NewsEntity)

    @Query("DELETE FROM news WHERE postId = :postId")
    suspend fun deleteById(postId: Int)

    @Query("SELECT * FROM news ORDER BY publishedOn DESC")
    fun getAll(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM news WHERE postId = :postId LIMIT 1")
    suspend fun getById(postId: Int): NewsEntity?

    @Query("SELECT * FROM news WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' ORDER BY publishedOn DESC")
    fun search(query: String): Flow<List<NewsEntity>>
}
