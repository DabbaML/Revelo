package com.example.revelo.util

import com.example.revelo.data.model.PostDto

object MediaUtils {

    private fun getValidImageUrl(thumbnail: String?, url: String?): String? {
        if (!thumbnail.isNullOrBlank() && thumbnail.startsWith("http")) {
            return thumbnail
        }
        if (!url.isNullOrBlank()) {
            val lower = url.lowercase()
            if (lower.endsWith(".jpg") || lower.endsWith(".png") || lower.endsWith(".jpeg") || lower.endsWith(".webp") || url.contains("i.redd.it")) {
                return url
            }
        }
        return null
    }

    private fun getFullImageUrl(thumbnail: String?, url: String?): String? {
        if (!url.isNullOrBlank()) {
            val lower = url.lowercase()
            if (lower.endsWith(".jpg") || lower.endsWith(".png") || lower.endsWith(".jpeg") || lower.endsWith(".webp") || url.contains("i.redd.it")) {
                return url
            }
        }
        return getValidImageUrl(thumbnail, url)
    }

    fun getPostImageUrls(post: PostDto, preferThumbnail: Boolean = false): List<String> {
        if (post.isGallery == true && post.galleryData != null && post.mediaMetadata != null) {
            val galleryUrls = post.galleryData.items.mapNotNull { item ->
                val entry = post.mediaMetadata[item.mediaId] ?: return@mapNotNull null
                if (entry.status != null && entry.status != "valid") return@mapNotNull null

                val rawUrl = if (preferThumbnail && entry.p.isNotEmpty()) {
                    entry.p.getOrNull(2)?.u ?: entry.p.last().u ?: entry.s?.u ?: entry.s?.gif
                } else {
                    entry.s?.u ?: entry.s?.gif
                }
                rawUrl?.replace("&amp;", "&")
            }
            if (galleryUrls.isNotEmpty()) return galleryUrls
        }

        val singleUrl = if (preferThumbnail) {
            getValidImageUrl(post.thumbnail, post.url)
        } else {
            getFullImageUrl(post.thumbnail, post.url)
        }
        return listOfNotNull(singleUrl?.replace("&amp;", "&"))
    }
}