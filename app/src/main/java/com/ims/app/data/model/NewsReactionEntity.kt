package com.ims.app.data.model

import androidx.room.*

@Entity(
    tableName = "news_reactions",
    primaryKeys = ["postId", "userId"],
    foreignKeys = [
        ForeignKey(
            entity = NewsEntity::class,
            parentColumns = ["postId"],
            childColumns = ["postId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("postId")]
)
data class NewsReactionEntity(
    val postId: Int,
    val userId: Int,
    val reactionType: ReactionType
)
