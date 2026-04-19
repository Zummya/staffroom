package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true)
    val postId: Int = 0,
    val authorId: Int,
    val title: String,
    val body: String,
    val imagesJson: String = "[]",
    val publishedOn: Long = System.currentTimeMillis()
)
