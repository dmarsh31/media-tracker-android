package edu.metrostate.ics342.mediatracker.ui.detail

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.metrostate.ics342.mediatracker.data.datastore.DefaultSessionRepository
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.model.Review
import edu.metrostate.ics342.mediatracker.data.network.DefaultMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MediaDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val mediaRepository = DefaultMediaRepository(DefaultSessionRepository(application))

    private val _mediaId = MutableStateFlow(-1)
    val mediaId: StateFlow<Int> = _mediaId.asStateFlow()

    private val _mediaDetail = MutableStateFlow<MediaDetail?>(null)
    val mediaDetail = _mediaDetail.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    fun setMediaId(id: Int) {
        _mediaId.value = id
    }

    fun loadMediaDetails(id: Int) {
        viewModelScope.launch {
            try {
                _mediaDetail.value = mediaRepository.getMediaDetails(id)
                _reviews.value = mediaRepository.getReviews(mediaId = id)
            } catch (e: Exception) {
                Log.e("MediaDetails", "Failed to load", e)
            }
        }
    }
}