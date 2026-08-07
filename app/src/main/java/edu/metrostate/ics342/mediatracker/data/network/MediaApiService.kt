package edu.metrostate.ics342.mediatracker.data.network

import edu.metrostate.ics342.mediatracker.data.Favorite
import edu.metrostate.ics342.mediatracker.data.model.CreateReviewRequest
import edu.metrostate.ics342.mediatracker.data.model.LibraryItem
import edu.metrostate.ics342.mediatracker.data.model.LibraryStatus
import edu.metrostate.ics342.mediatracker.data.model.Media
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.model.Review
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MediaApiService {
    @GET("media")
    suspend fun searchMedia(
        @Query("query") query: String? = null,
        @Query("type") type: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("after") after: String? = null
    ): Response<List<Media>>

    @GET("media/{id}")
    suspend fun getMediaDetails(
        @Path("id") id: Int
    ): MediaDetail

    @GET("reviews")
    suspend fun getReviews(
        @Query("mediaId") mediaId: Int? = null,
        @Query("userId") userId: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("after") after: String? = null
    ) : Response<List<Review>>

    @Serializable
    data class AddToLibraryRequest(
        val mediaId: Int,
        val status: LibraryStatus
    )
    @POST("library")
    suspend fun addToLibrary(
        @Body request: AddToLibraryRequest
    )

    @GET("library/{mediaId}")
    suspend fun getLibraryItem(
        @Path("mediaId") mediaId: Int
    ): Response<LibraryItem>


    @DELETE("library/{mediaId}")
    suspend fun removeLibraryItem(
        @Path("mediaId") mediaId : Int
    )  : Response<Unit>

    @GET("library")
    suspend fun getLibrary(
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("after") after: String? = null
    ): Response<List<LibraryItem>>

    @GET("favorites/{mediaId}")
    suspend fun getFavorite(
        @Path("mediaId") mediaId: Int
    ): Response<Favorite>

    @Serializable
    data class AddFavoriteRequest(
        val mediaId: Int
    )
    @POST("favorites")
    suspend fun addFavorite(
        @Body request: AddFavoriteRequest
    ): Response<Favorite>

    @DELETE("favorites/{mediaId}")
    suspend fun removeFavorite(
        @Path("mediaId") mediaId: Int
    ): Response<Unit>

    @POST("reviews")
    suspend fun postReview(
        @Body request: CreateReviewRequest
    ): Response<Review>

    @Serializable
    data class UpdateReviewRequest(
        val rating: Int,
        val reviewText: String
    )

    @PATCH("reviews/{id}")
    suspend fun updateReview(
        @Path("id") reviewId: Int,
        @Body request: UpdateReviewRequest
    ): Response<Review>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(
        @Path("id") reviewId: Int
    ): Response<Unit>
}