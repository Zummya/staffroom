package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.CommentEntity
import com.ims.app.data.model.Role
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CommentViewModel(application: Application) : AndroidViewModel(application) {

    private val commentDao = (application as IMSApplication).database.commentDao()
    private val userDao = (application as IMSApplication).database.userDao()

    fun getCommentsByPost(postId: Int): Flow<List<CommentEntity>> =
        commentDao.getByPost(postId)

    fun postComment(postId: Int, authorId: Int, content: String) {
        viewModelScope.launch {
            if (content.isNotBlank()) {
                commentDao.insert(
                    CommentEntity(
                        postId = postId,
                        authorId = authorId,
                        content = content.trim(),
                        postedOn = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun canDeleteComment(comment: CommentEntity, currentUserId: Int, currentUserRole: Role): Boolean {
        return currentUserRole == Role.ACADS_ADMIN ||
                currentUserRole == Role.DEAN ||
                comment.authorId == currentUserId
    }

    fun deleteComment(commentId: Int, isModerator: Boolean) {
        viewModelScope.launch {
            if (isModerator) {
                commentDao.setDeletedStatus(commentId, isMod = true, isUser = false)
            } else {
                commentDao.setDeletedStatus(commentId, isMod = false, isUser = true)
            }
        }
    }

    suspend fun getAuthorEmail(authorId: Int): String {
        return userDao.getById(authorId)?.email ?: "Unknown"
    }
}
