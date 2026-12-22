package com.example.revelo.data.repository

import com.example.revelo.data.model.CommentDto
import com.example.revelo.data.model.PostDto
import com.example.revelo.data.model.UserDto
import com.example.revelo.data.remote.NetworkModule
import kotlinx.coroutines.delay
import retrofit2.HttpException
import retrofit2.Retrofit
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class RedditRepository {

    private suspend fun <T> retryOnTransientError(
        maxAttempts: Int = 2,
        initialDelay: Long = 600L,
        block: suspend () -> T
    ): Result<T> {

        var currentDelay = initialDelay
        var lastException: Throwable? = null

        repeat(maxAttempts) { attempt ->
            try {
                return Result.success(block())
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                lastException = e
                val isTransient = e is IOException ||
                        (e is HttpException && (e.code() == 429 || e.code() in 500..599))

                if (!isTransient || attempt == maxAttempts - 1) {
                    return Result.failure(e)
                }
                delay(currentDelay)
                currentDelay *= 2
            }
        }
        return Result.failure(lastException ?: IllegalStateException("Unknown error"))
    }

    suspend fun searchUser(author: String): Result<UserDto?> {
        return retryOnTransientError {
            NetworkModule.api.searchUser(author).data.firstOrNull()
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
        return retryOnTransientError {
            NetworkModule.api.searchPosts(
                author = author,
                limit = limit,
                subreddit = subreddit?.ifBlank { null },
                title = title?.ifBlank { null },
                sort = sort,
                after = after?.toString(),
                before = before?.toString()
            ).data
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

        return retryOnTransientError {
            NetworkModule.api.searchComments(
                author = author,
                subreddit = subreddit?.ifBlank { null },
                body = body?.ifBlank { null },
                sort = sort,
                limit = limit,
                after = after?.toString(),
                before = before?.toString()
            ).data
        }
    }
}

