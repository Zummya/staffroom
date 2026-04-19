package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.CommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: CommentEntity)

    @Delete
    suspend fun delete(comment: CommentEntity)

    @Query("DELETE FROM comments WHERE commentId = :commentId")
    suspend fun deleteById(commentId: Int)

    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY postedOn DESC")
    fun getByPost(postId: Int): Flow<List<CommentEntity>>

    @Query("UPDATE comments SET isDeletedByModerator = :isMod, isDeletedByUser = :isUser WHERE commentId = :commentId")
    suspend fun setDeletedStatus(commentId: Int, isMod: Boolean, isUser: Boolean)
}
