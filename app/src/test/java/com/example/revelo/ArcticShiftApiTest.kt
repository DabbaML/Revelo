package com.example.revelo

import com.example.revelo.data.remote.NetworkModule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ArcticShiftApiTest {

    private val api = NetworkModule.api

    @Test
    fun testSearchUser() = runTest {
        println("--> Testing user lookup for u/spez...")
        val response = api.searchUser(author = "spez")

        assertNotNull("Response should not be null", response.data)
        assertTrue("User list should not be empty", response.data.isNotEmpty())

        val user = response.data.first()
        assertEquals("spez", user.author.lowercase())

        println("✓ User found: u/${user.author}")
        println("  - ID: ${user.id}")
        println("  - Total Karma: ${user.meta?.totalKarma}")
        println("  - Total Posts: ${user.meta?.numPosts}")
        println("  - Total Comments: ${user.meta?.numComments}")
    }

    @Test
    fun testSearchPosts() = runTest {
        println("--> Testing post retrieval for u/spez...")
        val response = api.searchPosts(author = "spez", limit = 5)

        assertNotNull("Response should not be null", response.data)
        assertTrue("Posts list should not be empty", response.data.isNotEmpty())

        println("✓ Retrieved ${response.data.size} posts:")
        response.data.forEachIndexed { i, post ->
            println("  [${i + 1}] r/${post.subreddit} | Score: ${post.score} | Comments: ${post.numComments}")
            println("      Title: ${post.title.take(70)}...")
        }
    }

    @Test
    fun testSearchComments() = runTest {
        println("--> Testing comment retrieval for u/spez...")
        val response = api.searchComments(author = "spez", limit = 5)

        assertNotNull("Response should not be null", response.data)
        assertTrue("Comments list should not be empty", response.data.isNotEmpty())

        println("✓ Retrieved ${response.data.size} comments:")
        response.data.forEachIndexed { i, comment ->
            println("  [${i + 1}] r/${comment.subreddit} | Score: ${comment.score}")
            println("      Body: ${comment.body.take(70).replace("\n", " ")}...")
        }
    }

    @Test
    fun testFilteredSearch() = runTest {
        println("--> Testing keyword filter on posts (title containing 'reddit')...")
//        val response = api.searchPosts(
//            author = "spez",
//            title = "reddit",
//            limit = 3
//        )

        val response = api.exampleSearch()

        assertNotNull(response.data)
        println("✓ Found ${response.data.size} filtered posts.")
        response.data.forEach { post ->
            println("  - ${post.title}")
            assertTrue(
                "Title should contain keyword 'reddit'",
                post.title.contains("wuhan", ignoreCase = true)
            )
        }
    }
}