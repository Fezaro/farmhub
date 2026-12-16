package com.farm_tech.farmhub.repository

import com.farm_tech.farmhub.models.Comment

/**
 * Repository interface for video comments.
 *
 * No comments are displayed until a backend comments endpoint is available.
 * Replace [EmptyCommentRepository] with a network implementation without touching
 * the ViewModel or UI layer.
 */
interface CommentRepository {
    /** Returns the comments for the given [videoId]. Non-suspend; implementations must return quickly. */
    fun getComments(videoId: Int): List<Comment>
}

/**
 * Empty implementation used until a backend comments API is available.
 *
 * To integrate a real API: create a class implementing [CommentRepository] that
 * calls the endpoint, then swap it in [com.farm_tech.farmhub.models.VideoViewModel].
 */
object EmptyCommentRepository : CommentRepository {
    override fun getComments(videoId: Int): List<Comment> = emptyList()
}
