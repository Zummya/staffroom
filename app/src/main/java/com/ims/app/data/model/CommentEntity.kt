package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "comments",
    foreignKeys = [
        ForeignKey(
            entity = NewsEntity::class,
            parentColumns = ["postId"],
            childColumns = ["postId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["postId"])]
)
data class CommentEntity(
    @PrimaryKey(autoGenerate = true)
    val commentId: Int = 0,
    val postId: Int,
    val authorId: Int,
    val content: String,
    val postedOn: Long = System.currentTimeMillis(),
    val isDeletedByModerator: Boolean = false,
    val isDeletedByUser: Boolean = false
)
