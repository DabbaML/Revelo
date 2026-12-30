package com.example.revelo.util

import com.example.revelo.data.model.CommentDto
import com.example.revelo.data.model.PostDto
import com.example.revelo.data.model.UserDto
import com.example.revelo.data.model.UserMetaDto

object DemoData {

    fun createDemoUser(): UserDto = UserDto(
        id = "demo_01",
        author = "RelicExplorer",
        createdUtc = 1420070400L, // Jan 2015
        meta = UserMetaDto(
            totalKarma = 48250,
            numPosts = 6,
            numComments = 4,
            earliestPostAt = 1420070400L
        )
    )

    fun createDemoPosts(author: String = "RelicExplorer"): List<PostDto> {
        val now = System.currentTimeMillis() / 1000
        return listOf(
            PostDto("d1", author, "AskHistorians", "How were sandstone tablets preserved in arid ruins?", "They were buried beneath dry windblown sand for centuries.", 1420, 84, now - 86400 * 30, "/r/AskHistorians/comments/d1"),
            PostDto("d2", author, "Fitness", "15-minute morning mobility routine", "Start with thoracic rotations and hip openers.", 318, 22, now - 86400 * 120, "/r/Fitness/comments/d2"),
            PostDto("d3", author, "AskReddit", "Behind-the-scenes story that got cut", "[removed]", 95, 14, now - 86400 * 240, "/r/AskReddit/comments/d3", over18 = true),
            PostDto("d4", author, "movies", "Old thread I scrubbed later", "[deleted]", 12, 3, now - 86400 * 400, "/r/movies/comments/d4"),
            PostDto("d5", author, "Fitness", "Favorite kettlebell complexes", "", 640, 41, now - 86400 * 500, "/r/Fitness/comments/d5")
        )
    }

    fun createDemoComments(author: String = "RelicExplorer"): List<CommentDto> {
        val now = System.currentTimeMillis() / 1000
        return listOf(
            CommentDto("c1", author, "AskHistorians", "Great breakdown of the excavation layers!", 210, now - 86400 * 15),
            CommentDto("c2", author, "Fitness", "[deleted]", 4, now - 86400 * 90),
            CommentDto("c3", author, "movies", "[removed]", -2, now - 86400 * 180)
        )
    }
}