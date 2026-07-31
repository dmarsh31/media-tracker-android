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

    private val _rating = MutableStateFlow(0)
    val rating: StateFlow<Int> = _rating.asStateFlow()

    private val _mediaDetail = MutableStateFlow<MediaDetail?>(null)
    val mediaDetail: StateFlow<MediaDetail?> = _mediaDetail.asStateFlow()

    private val _reviewText = MutableStateFlow("")
    val reviewText: StateFlow<String> = _reviewText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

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
                _errorMessage.value = "Please select a rating between 1 and 5 stars."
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
                },
                onFailure = { error ->
                    _errorMessage.value = when (error) {
                        is ReviewAlreadyExistsException ->
                            "You have already reviewed this item."

                        is IllegalArgumentException ->
                            "Rating must be between 1 and 5."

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
}
