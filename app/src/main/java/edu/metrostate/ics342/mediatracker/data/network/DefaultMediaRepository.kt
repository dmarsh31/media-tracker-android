package edu.metrostate.ics342.mediatracker.data.network

import android.util.Log
import edu.metrostate.ics342.mediatracker.data.SessionRepository
import edu.metrostate.ics342.mediatracker.data.model.Media
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.model.Review

data class MediaPage(
    val items: List<Media>,
    val nextCursor: String?,
    val hasMore: Boolean
)

class DefaultMediaRepository(sessionRepository: SessionRepository) {

    private val api = RetrofitInstance.mediaApiService(sessionRepository)

    suspend fun search(query: String, type: String?, after: String?): MediaPage {
        val response = api.searchMedia(
            query = query.ifBlank { null },
            type  = type?.ifBlank { null },
            after = after
        )
        val items      = response.body() ?: emptyList()
        val nextCursor = response.headers()["X-Next-Cursor"]
        val hasMore    = response.headers()["X-Has-More"] == "true"
        return MediaPage(items, nextCursor, hasMore)
    }
    suspend fun getMediaDetails(id: Int): MediaDetail {
        return api.getMediaDetails(id)
    }

    suspend fun getReviews(
        mediaId: Int,
        userId: String? = null,
        after: String? = null
    ): List<Review> {
        val response = api.getReviews(
            mediaId = mediaId,
            userId = userId,
            after = after
        )
        return response.body() ?: emptyList()
    }
}