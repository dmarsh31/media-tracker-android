package edu.metrostate.ics342.mediatracker.ui.detail

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.metrostate.ics342.mediatracker.data.datastore.DefaultSessionRepository
import edu.metrostate.ics342.mediatracker.data.model.LibraryStatus
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.model.Review
import edu.metrostate.ics342.mediatracker.data.network.DefaultMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MediaDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val mediaRepository =
        DefaultMediaRepository(DefaultSessionRepository(application))

    private val _mediaId = MutableStateFlow(-1)
    val mediaId: StateFlow<Int> = _mediaId.asStateFlow()

    private val _mediaDetail = MutableStateFlow<MediaDetail?>(null)
    val mediaDetail: StateFlow<MediaDetail?> = _mediaDetail.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    // Library state

    private val _libraryStatus = MutableStateFlow<LibraryStatus?>(null)
    val libraryStatus: StateFlow<LibraryStatus?> =
        _libraryStatus.asStateFlow()

    private val _isLibraryLoading = MutableStateFlow(false)
    val isLibraryLoading: StateFlow<Boolean> =
        _isLibraryLoading.asStateFlow()

    // Favorite state

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> =
        _isFavorite.asStateFlow()

    private val _isFavoriteLoading = MutableStateFlow(false)
    val isFavoriteLoading: StateFlow<Boolean> =
        _isFavoriteLoading.asStateFlow()

    fun setMediaId(id: Int) {
        _mediaId.value = id
    }

    fun addToLibrary(
        mediaId: Int,
        status: LibraryStatus
    ) {
        viewModelScope.launch {
            _isLibraryLoading.value = true

            try {
                mediaRepository.addToLibrary(
                    mediaId = mediaId,
                    status = status
                )

                _libraryStatus.value = status
            } catch (e: Exception) {
                Log.e(
                    "MediaDetails",
                    "Failed to add media to library",
                    e
                )
            } finally {
                _isLibraryLoading.value = false
            }
        }
    }

    fun removeFromLibrary(mediaId: Int) {
        viewModelScope.launch {
            _isLibraryLoading.value = true

            try {
                mediaRepository.removeLibraryItem(mediaId)
                _libraryStatus.value = null
            } catch (e: Exception) {
                Log.e(
                    "MediaDetails",
                    "Failed to remove media from library",
                    e
                )
            } finally {
                _isLibraryLoading.value = false
            }
        }
    }

    fun addFavorite(mediaId: Int) {
        viewModelScope.launch {
            _isFavoriteLoading.value = true

            try {
                mediaRepository.addFavorite(mediaId)
                _isFavorite.value = true
            } catch (e: Exception) {
                Log.e(
                    "MediaDetails",
                    "Failed to add favorite",
                    e
                )
            } finally {
                _isFavoriteLoading.value = false
            }
        }
    }

    fun removeFavorite(mediaId: Int) {
        viewModelScope.launch {
            _isFavoriteLoading.value = true

            try {
                mediaRepository.removeFavorite(mediaId)
                _isFavorite.value = false
            } catch (e: Exception) {
                Log.e(
                    "MediaDetails",
                    "Failed to remove favorite",
                    e
                )
            } finally {
                _isFavoriteLoading.value = false
            }
        }
    }

    fun loadMediaDetails(id: Int) {
        viewModelScope.launch {
            _isLibraryLoading.value = true
            _isFavoriteLoading.value = true

            try {
                _mediaDetail.value =
                    mediaRepository.getMediaDetails(id)

                _reviews.value =
                    mediaRepository.getReviews(mediaId = id)

                val libraryItem =
                    mediaRepository.getLibraryItem(mediaId = id)

                _libraryStatus.value = libraryItem?.status

                val favoriteItem =
                    mediaRepository.getFavorite(mediaId = id)

                _isFavorite.value = favoriteItem != null

                Log.d(
                    "MediaDetails",
                    "Library status: ${_libraryStatus.value}"
                )

                Log.d(
                    "MediaDetails",
                    "Is favorite: ${_isFavorite.value}"
                )
            } catch (e: Exception) {
                Log.e(
                    "MediaDetails",
                    "Failed to load media details",
                    e
                )
            } finally {
                _isLibraryLoading.value = false
                _isFavoriteLoading.value = false
            }
        }
    }
}