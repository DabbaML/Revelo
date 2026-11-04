package com.example.revelo.data.remote

import com.example.revelo.data.model.ApiResponse
import com.example.revelo.data.model.CommentDto
import com.example.revelo.data.model.PostDto
import com.example.revelo.data.model.UserDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ArcticShiftApi {

    @GET("api/users/search")
    suspend fun searchUser(
        @Query("author") author: String
    ): ApiResponse<UserDto>

    @GET("api/posts/search")
    suspend fun searchPosts(
        @Query("author") author: String,
        @Query("subreddit") subreddit: String? = null,
        @Query("title") title: String? = null,
        @Query("sort") sort: String = "desc",
        @Query("limit") limit: Int = 20,
        @Query("after") after: String? = null,
        @Query("before") before: String? = null
    ): ApiResponse<PostDto>

    @GET("api/comments/search")
    suspend fun searchComments(
        @Query("author") author: String,
        @Query("subreddit") subreddit: String? = null,
        @Query("body") body: String? = null,
        @Query("sort") sort: String = "desc",
        @Query("limit") limit: Int = 20,
        @Query("after") after: String? = null,
        @Query("before") before: String? = null
    ): ApiResponse<CommentDto>

    @GET("api/posts/search?sort=asc&after=2019-12-30&subreddit=worldnews&title=wuhan&limit=10")
    suspend fun exampleSearch() : ApiResponse<PostDto>
}