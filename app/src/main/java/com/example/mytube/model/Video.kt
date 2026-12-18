package com.example.mytube.model

/**
 * Film z YouTube. Odpowiada tabeli `video`.
 */
data class Video(
    val id: Long,
    val youtubeId: String,
    val categoryId: Long,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val viewCount: Long,
    val likeCount: Long?,
    val description: String,
    val durationSeconds: Int,
    val isProductive: Boolean?,
    val checkedAt: Long?,
    val feedPosition: Int?,
    val isSaved: Boolean,
    val savedAt: Long?,
    val lastWatchedAt: Long?,
    val lastPositionSeconds: Int
)
