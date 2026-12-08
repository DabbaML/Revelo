package com.example.revelo.data.repository

import com.example.revelo.data.model.CommentDto
import com.example.revelo.data.model.PostDto
import com.example.revelo.data.model.UserDto
import com.example.revelo.data.remote.NetworkModule
import retrofit2.Retrofit

class RedditRepository {

    suspend fun searchUser(author: String): Result<UserDto?> {
        return kotlin.runCatching {
            NetworkModule.api.searchUser(author).data.first()
        }.onFailure { exception ->
            println("An Error has occured: ${exception.message}")
        }
    }

    suspend fun searchPosts(
        author: String,
        limit: Int = 20,
        subreddit: String? = null,
        title: String? = null,
        before: Long? = null,
        after: Long? = null,
        sort: String = "desc"
    ): Result<List<PostDto>> {
        return kotlin.runCatching {
            NetworkModule.api.searchPosts(
                author = author,
                limit = limit,
                subreddit = subreddit?.ifBlank { null },
                title = title?.ifBlank { null },
                sort = sort,
                after = after?.toString(),
                before = before?.toString()
            ).data
        }.onFailure { exception ->
            println("Error fetching posts: ${exception.message}")
        }
    }

    suspend fun searchComments(
        author: String,
        limit: Int = 20,
        subreddit: String? = null,
        body: String? = null,
        before: Long? = null,
        after: Long? = null,
        sort: String = "desc"
    ): Result<List<CommentDto>> {
        return kotlin.runCatching {
            NetworkModule.api.searchComments(
                author = author,
                subreddit = subreddit?.ifBlank { null },
                body = body?.ifBlank { null },
                sort = sort,
                limit = limit,
                after = after?.toString(),
                before = before?.toString()
            ).data
        }.onFailure { exception ->
            println("Error fetching comments: ${exception.message}")
        }
    }
}

