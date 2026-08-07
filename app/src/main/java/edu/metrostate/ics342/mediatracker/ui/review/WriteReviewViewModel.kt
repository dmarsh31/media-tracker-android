package edu.metrostate.ics342.mediatracker.ui.review

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.metrostate.ics342.mediatracker.data.datastore.DefaultSessionRepository
import edu.metrostate.ics342.mediatracker.data.model.Media
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.network.DefaultMediaRepository
import edu.metrostate.ics342.mediatracker.data.network.ReviewAlreadyExistsException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class WriteReviewViewModel(application: Application) : AndroidViewModel(application) {
    // TODO (Week 8): Add rating StateFlow, reviewText StateFlow, shareToFeed StateFlow.
    // Wire to POST /reviews on submit.

    private val mediaRepository =
        DefaultMediaRepository(DefaultSessionRepository(application))

    private val sessionRepository =
        DefaultSessionRepository(application)

    private val _rating = MutableStateFlow(0)
    val rating: StateFlow<Int> = _rating.asStateFlow()

    private val _mediaDetail = MutableStateFlow<MediaDetail?>(null)
    val mediaDetail: StateFlow<MediaDetail?> = _mediaDetail.asStateFlow()

    private val _reviewText = MutableStateFlow("")
    val reviewText: StateFlow<String> = _reviewText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private var _hasReviewed = MutableStateFlow<Boolean?>(null)
    val hasReviewed: StateFlow<Boolean?> = _hasReviewed.asStateFlow()
    private var _reviewId = MutableStateFlow<Int?>(null)
    val reviewID: StateFlow<Int?> = _reviewId.asStateFlow()

    private val _reviewSaved = MutableStateFlow(false)
    val reviewSaved: StateFlow<Boolean> = _reviewSaved.asStateFlow()

    fun clearReviewSaved() {
        _reviewSaved.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }
    fun onRatingChange(value: Int) { _rating.value = value }

    fun onReviewTextChange(value: String) {
        _reviewText.value = value
    }
    fun loadMediaDetails(id: Int) {
        viewModelScope.launch {
            try {
                _mediaDetail.value =
                    mediaRepository.getMediaDetails(id)
                checkIfReviewed(id)

            } catch (e: Exception) {
                Log.e(
                    "MediaDetails",
                    "Failed to load media details",
                    e
                )
            }
        }
    }

    fun postReview(id: Int, review: String) {
        viewModelScope.launch {

            if (rating.value !in 1..5) {
                _errorMessage.value =
                    "Please select a rating between 1 and 5 stars."
                return@launch
            }

            val result = mediaRepository.createReview(
                mediaId = id,
                rating = rating.value,
                reviewText = review
            )

            result.fold(
                onSuccess = {
                    _errorMessage.value = null
                    _reviewSaved.value = true
                },
                onFailure = { error ->
                    _reviewSaved.value = false

                    _errorMessage.value = when (error) {
                        is ReviewAlreadyExistsException ->
                            "You have already reviewed this item."

                        is IllegalArgumentException ->
                            error.message ?: "Invalid review information."

                        is HttpException -> when (error.code()) {
                            400 -> "The review information is invalid."
                            401 -> "Your session has expired. Please sign in again."
                            403 -> "You do not have permission to post this review."
                            404 -> "The requested item could not be found."
                            500 -> "The server encountered a problem. Please try again."
                            else -> "Unable to post your review."
                        }

                        else ->
                            error.message ?: "Unable to post your review."
                    }

                    Log.e(
                        "review",
                        "Failed to post review",
                        error
                    )
                }
            )
        }
    }

    private suspend fun checkIfReviewed(id: Int) {
        val userId = sessionRepository.getUser()?.id

        if (userId == null) {
            _hasReviewed.value = false
            _reviewId.value = null
            _reviewText.value = ""
            _rating.value = 0
            return
        }

        try {
            val userReviews = mediaRepository.getReviews(
                mediaId = id,
                userId = userId
            )

            val userReview = userReviews.firstOrNull()

            _hasReviewed.value = userReview != null
            _reviewId.value = userReview?.id
            _reviewText.value = userReview?.reviewText ?: ""
            _rating.value = userReview?.rating ?: 0

            Log.d(
                "hasReview",
                "Has reviewed: ${_hasReviewed.value}, review ID: ${_reviewId.value}"
            )
        } catch (e: Exception) {
            _hasReviewed.value = false
            _reviewId.value = null
            _reviewText.value = ""
            _rating.value = 0

            Log.e(
                "MediaDetails",
                "Failed to load user's review",
                e
            )
        }
    }

    fun updateReview() {
        viewModelScope.launch {
            val reviewId = _reviewId.value

            if (reviewId == null) {
                _errorMessage.value = "The review could not be found."
                return@launch
            }

            if (_rating.value !in 1..5) {
                _errorMessage.value =
                    "Please select a rating between 1 and 5 stars."
                return@launch
            }

            try {
                mediaRepository.updateReview(
                    reviewId = reviewId,
                    rating = _rating.value,
                    reviewText = _reviewText.value
                )

                _hasReviewed.value = true
                _errorMessage.value = null
                _reviewSaved.value = true
            } catch (e: HttpException) {
                _reviewSaved.value = false

                _errorMessage.value = when (e.code()) {
                    400 -> "The review information is invalid."
                    401 -> "Your session has expired. Please sign in again."
                    403 -> "You can only edit your own review."
                    404 -> "The review could not be found."
                    500 -> "The server encountered a problem. Please try again."
                    else -> "Unable to update your review."
                }

                Log.e(
                    "MediaDetails",
                    "Failed to update review",
                    e
                )
            } catch (e: Exception) {
                _reviewSaved.value = false
                _errorMessage.value =
                    e.message ?: "Unable to update your review."

                Log.e(
                    "MediaDetails",
                    "Failed to update review",
                    e
                )
            }
        }
    }
}
