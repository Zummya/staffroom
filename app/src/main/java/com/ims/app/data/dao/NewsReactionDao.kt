package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.NewsReactionEntity
import com.ims.app.data.model.ReactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsReactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reaction: NewsReactionEntity)

    @Query("DELETE FROM news_reactions WHERE postId = :postId AND userId = :userId")
    suspend fun delete(postId: Int, userId: Int)

    @Query("SELECT * FROM news_reactions WHERE postId = :postId AND userId = :userId")
    fun getReaction(postId: Int, userId: Int): Flow<NewsReactionEntity?>

    @Query("SELECT COUNT(*) FROM news_reactions WHERE postId = :postId AND reactionType = :type")
    fun getCount(postId: Int, type: ReactionType): Flow<Int>
}
