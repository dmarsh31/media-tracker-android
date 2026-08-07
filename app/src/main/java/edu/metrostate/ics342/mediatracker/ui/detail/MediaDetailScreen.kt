package edu.metrostate.ics342.mediatracker.ui.detail

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.StarHalf
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import edu.metrostate.ics342.mediatracker.R
import edu.metrostate.ics342.mediatracker.data.FakeMediaRepository
import edu.metrostate.ics342.mediatracker.data.model.LibraryStatus
import edu.metrostate.ics342.mediatracker.data.model.MediaDetail
import edu.metrostate.ics342.mediatracker.data.model.Review
import edu.metrostate.ics342.mediatracker.data.model.creatorCredit
import edu.metrostate.ics342.mediatracker.theme.MovieContainer
import edu.metrostate.ics342.mediatracker.theme.OnMovieContainer
import kotlin.math.roundToInt



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailScreen(
    mediaId: Int,
    onNavigateBack: () -> Unit,
    onWriteReview: (Int) -> Unit,
    viewModel: MediaDetailViewModel = viewModel()
) {
    LaunchedEffect(mediaId) {
        viewModel.loadMediaDetails(mediaId)
    }

    val detailState  by viewModel.mediaDetail.collectAsState()
    val reviews by viewModel.reviews.collectAsState()
    val libraryStatus = viewModel.libraryStatus.collectAsState()
    val isLibraryLoading = viewModel.isLibraryLoading.collectAsState()
    val isFavorite = viewModel.isFavorite.collectAsState()
    val isFavoriteLoading = viewModel.isFavoriteLoading.collectAsState()
    val reviewState = viewModel.reviewState.collectAsState()
    val hasReviewed = viewModel.hasReviewed.collectAsState()

    var showMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (detailState  == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    val detail: MediaDetail = detailState!!

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {},
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }
            },
            actions = {
                IconButton(onClick = { /* TODO: overflow menu */ }) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = stringResource(R.string.action_more_options)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ── Cover + title + credit + rating ──────────────────────────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MediaCover(detail)

                Spacer(Modifier.height(14.dp))

                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = detail.creatorCredit(LocalContext.current),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(8.dp))
                RatingSummary(
                    averageRating = detail.averageRating,
                    ratingCount = detail.ratingCount
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Action buttons ───────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isLibraryLoading.value) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp)
                    )
                } else if (libraryStatus.value == null) {
                    Button(
                        onClick = {
                            viewModel.addToLibrary(mediaId, LibraryStatus.WANT_TO)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.detail_add_want_to))
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.removeFromLibrary(mediaId)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.remove_from_library))
                    }
                }

                if (isFavoriteLoading.value) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    OutlinedButton(
                        onClick = {
                            if (isFavorite.value) {
                                viewModel.removeFavorite(mediaId)
                            } else {
                                viewModel.addFavorite(mediaId)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = if (isFavorite.value)
                                stringResource(R.string.remove_favorite)
                            else
                                stringResource(R.string.detail_save)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── About ────────────────────────────────────────────────────────
            if (!detail.description.isNullOrBlank()) {
                SectionCaption(stringResource(R.string.detail_about))
                Spacer(Modifier.height(6.dp))
                Text(
                    text = detail.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }

            // ── Stat grid ────────────────────────────────────────────────────
            StatGrid(detail)

            Spacer(Modifier.height(20.dp))

            if (reviewState.value == MediaDetailViewModel.ReviewState.Loading){
                CircularProgressIndicator()
                return
            }
            // ── Reviews ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionCaption(
                    text = stringResource(
                        R.string.detail_reviews_count,
                        reviews.size
                    ),
                    modifier = Modifier.weight(1f)
                )
                if (hasReviewed.value == true) {
                    Box {
                        TextButton(
                            onClick = {
                                showMenu = true
                            }
                        ) {
                            Text(stringResource(R.string.your_review))
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = {
                                showMenu = false
                            }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(R.string.edit_review))
                                },
                                onClick = {
                                    showMenu = false
                                    onWriteReview(detail.id)
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(R.string.delete_review))
                                },
                                onClick = {
                                    showMenu = false
                                    showDeleteConfirmation = true
                                }
                            )
                        }
                    }
                } else {
                    TextButton(
                        onClick = {
                            onWriteReview(detail.id)
                        }
                    ) {
                        Text(stringResource(R.string.detail_write_review))
                    }
                }

                if (showDeleteConfirmation) {
                    AlertDialog(
                        onDismissRequest = {
                            showDeleteConfirmation = false
                        },
                        title = {
                            Text(stringResource(R.string.confirm_delete_title))
                        },
                        text = {
                            Text(stringResource(R.string.confirm_delete_message))
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showDeleteConfirmation = false
                                    viewModel.deleteReview()
                                }
                            ) {
                                Text(stringResource(R.string.delete_review))
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showDeleteConfirmation = false
                                }
                            ) {
                                Text(stringResource(R.string.cancel))
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            if (reviewState.value == MediaDetailViewModel.ReviewState.Empty) {
                Text(
                    text = stringResource(R.string.detail_no_reviews),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                reviews.forEach { review ->
                    ReviewCard(review)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun MediaCover(detail: MediaDetail) {
    val containerColor = when (detail.mediaType) {
        "book"  -> MaterialTheme.colorScheme.primaryContainer
        "movie" -> MovieContainer
        else    -> MaterialTheme.colorScheme.secondaryContainer
    }
    val iconTint = when (detail.mediaType) {
        "book"  -> MaterialTheme.colorScheme.onPrimaryContainer
        "movie" -> OnMovieContainer
        else    -> MaterialTheme.colorScheme.secondary
    }
    val placeholder = when (detail.mediaType) {
        "book"  -> R.drawable.book_icon
        "movie" -> R.drawable.movie_icon
        else    -> R.drawable.tv_icon
    }

    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (detail.coverUrl != null) {
            AsyncImage(
                model = detail.coverUrl,
                contentDescription = detail.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                painter = painterResource(placeholder),
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = iconTint
            )
        }
    }
}

@Composable
private fun RatingSummary(averageRating: Float, ratingCount: Int) {
    if (ratingCount <= 0) {
        Text(
            text = stringResource(R.string.detail_not_yet_rated),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        StarRow(rating = averageRating)
        Spacer(Modifier.width(6.dp))
        Text(
            text = "%.1f".format(averageRating),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "(${"%,d".format(ratingCount)})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Renders 5 stars (full / half / empty) for a 0–5 [rating], in the amber accent. */
@Composable
private fun StarRow(rating: Float, starSize: Int = 16) {
    val rounded = (rating * 2).roundToInt()          // nearest half-star
    Row {
        for (i in 1..5) {
            val icon = when {
                rounded >= i * 2     -> Icons.Filled.Star
                rounded == i * 2 - 1 -> Icons.Outlined.StarHalf
                else                 -> Icons.Outlined.StarBorder
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(starSize.dp),
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun StatGrid(detail: MediaDetail) {
    val stats = buildList {
        detail.publishedYear?.let { add(stringResource(R.string.detail_stat_year) to it.toString()) }
        when (detail.mediaType) {
            "book" -> detail.pageCount?.let {
                add(stringResource(R.string.detail_stat_pages) to it.toString())
            }
            "movie" -> detail.runtimeMinutes?.let {
                add(stringResource(R.string.detail_stat_runtime) to stringResource(R.string.detail_runtime_minutes, it))
            }
            "show" -> detail.seasonCount?.let {
                add(stringResource(R.string.detail_stat_seasons) to it.toString())
            }
        }
        detail.genres.firstOrNull()?.let {
            add(stringResource(R.string.detail_stat_genre) to it)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        stats.forEach { (label, value) ->
            StatBox(label = label, value = value, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionCaption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
private fun ReviewCard(review: Review) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            // Avatar
            val displayName = review.user?.displayName ?: "?"
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = review.user?.username?.let { "@$it" } ?: displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = relativeTime(review.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                StarRow(rating = review.rating.toFloat(), starSize = 14)
                if (!review.reviewText.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = review.reviewText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Minimal ISO-8601 → date label. Real relative-time formatting arrives with API wiring. */
private fun relativeTime(iso: String): String = iso.take(10)