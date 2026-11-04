package com.example.revelo.data.model
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Generic API Wrapper ---
@Serializable
data class ApiResponse<T>(
    val data: List<T> = emptyList()
)
// --- User Profile ---
@Serializable
data class UserDto(
    val id: String? = null,
    val author: String = "",
    @SerialName("created_utc") val createdUtc: Long? = null,
    @SerialName("_meta") val meta: UserMetaDto? = null
)
@Serializable
data class UserMetaDto(
    @SerialName("total_karma") val totalKarma: Long? = 0,
    @SerialName("num_posts") val numPosts: Int? = 0,
    @SerialName("num_comments") val numComments: Int? = 0,
    @SerialName("earliest_post_at") val earliestPostAt: Long? = null,
    @SerialName("earliest_comment_at") val earliestCommentAt: Long? = null
)
// --- Reddit Post ---
@Serializable
data class PostDto(
    val id: String = "",
    val author: String = "",
    val subreddit: String = "",
    val title: String = "",
    val selftext: String? = "",
    val score: Int? = 0,
    @SerialName("num_comments") val numComments: Int? = 0,
    @SerialName("created_utc") val createdUtc: Long = 0,
    val permalink: String? = null,
    val url: String? = null,
    val thumbnail: String? = null,
    @SerialName("over_18") val over18: Boolean? = false
)
// --- Reddit Comment ---
@Serializable
data class CommentDto(
    val id: String = "",
    val author: String = "",
    val subreddit: String = "",
    val body: String = "",
    val score: Int? = 0,
    @SerialName("created_utc") val createdUtc: Long = 0,
    @SerialName("link_id") val linkId: String? = null,
    val permalink: String? = null
)