package edu.metrostate.ics342.mediatracker.data.network

import android.util.Log
import edu.metrostate.ics342.mediatracker.data.Favorite
import edu.metrostate.ics342.mediatracker.data.SessionRepository
import edu.metrostate.ics342.mediatracker.data.model.CreateReviewRequest
import edu.metrostate.ics342.mediatracker.data.model.LibraryItem
import edu.metrostate.ics342.mediatracker.data.model.LibraryStatus
import edu.metrostate.ics342.mediatracker.data.model.Media
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.model.Review
import kotlinx.serialization.Serializable
import retrofit2.HttpException

data class MediaPage(
    val items: List<Media>,
    val nextCursor: String?,
    val hasMore: Boolean
)

data class LibraryPage(
    val items: List<LibraryItem>,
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

    suspend fun addToLibrary(mediaId: Int, status: LibraryStatus) {
        api.addToLibrary(
            MediaApiService.AddToLibraryRequest(
                mediaId = mediaId,
                status = status
            )
        )
    }

    suspend fun getLibraryItem(mediaId: Int): LibraryItem? {
        val response = api.getLibraryItem(mediaId)

        return when {
            response.isSuccessful -> response.body()

            response.code() == 404 -> null

            else -> throw HttpException(response)
        }
    }

    suspend fun removeLibraryItem(mediaId: Int) {
        val response = api.removeLibraryItem(mediaId)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun getFavorite(mediaId: Int): Favorite? {
        val response = api.getFavorite(mediaId)

        return when {
            response.isSuccessful -> response.body()
            response.code() == 404 -> null
            else -> throw HttpException(response)
        }
    }

    suspend fun addFavorite(mediaId: Int): Favorite? {
        val response = api.addFavorite(
            MediaApiService.AddFavoriteRequest(mediaId)
        )

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        return response.body()
    }

    suspend fun removeFavorite(mediaId: Int) {
        val response = api.removeFavorite(mediaId)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    suspend fun getLibrary(
        status: LibraryStatus? = null,
        limit: Int = 20,
        after: String? = null
    ): LibraryPage {
        val apiStatus = when (status) {
            null -> null
            LibraryStatus.WANT_TO -> "want_to"
            LibraryStatus.IN_PROGRESS -> "in_progress"
            LibraryStatus.FINISHED -> "finished"
        }
        val response = api.getLibrary(
            status = apiStatus,
            limit = limit,
            after = after
        )

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        val items = response.body().orEmpty()

        val nextCursor = response.headers()["X-Next-Cursor"]

        val hasMore = response.headers()["X-Has-More"]
            ?.toBooleanStrictOrNull()
            ?: false

        return LibraryPage(
            items = items,
            nextCursor = nextCursor,
            hasMore = hasMore
        )
    }

    suspend fun createReview(
        mediaId: Int,
        rating: Int,
        reviewText: String? = null,
        shareToFeed: Boolean = false
    ): Result<Review> {
        return try {
            val response = api.postReview(
                CreateReviewRequest(
                    mediaId = mediaId,
                    rating = rating,
                    reviewText = reviewText,
                    shareToFeed = shareToFeed
                )
            )

            when {
                response.isSuccessful -> {
                    val review = response.body()

                    if (review != null) {
                        Result.success(review)
                    } else {
                        Result.failure(
                            Exception("The server returned an empty response.")
                        )
                    }
                }

                response.code() == 409 -> {
                    Result.failure(ReviewAlreadyExistsException())
                }

                else -> {
                    Result.failure(
                        Exception(
                            "Failed to create review. Error ${response.code()}."
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReview(
        reviewId: Int,
        rating: Int,
        reviewText: String
    ): Review {
        require(rating in 1..5) {
            "Rating must be between 1 and 5."
        }

        require(reviewText.length <= 500) {
            "Review text cannot exceed 500 characters."
        }

        val response = api.updateReview(
            reviewId = reviewId,
            request = MediaApiService.UpdateReviewRequest(
                rating = rating,
                reviewText = reviewText
            )
        )

        if (response.isSuccessful) {
            return response.body()
                ?: throw IllegalStateException(
                    "Update succeeded, but the response body was empty."
                )
        }

        throw HttpException(response)
    }

    suspend fun deleteReview(reviewId: Int) {
        val response = api.deleteReview(reviewId)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }


}


class ReviewAlreadyExistsException :
    Exception("You have already reviewed this item.")

