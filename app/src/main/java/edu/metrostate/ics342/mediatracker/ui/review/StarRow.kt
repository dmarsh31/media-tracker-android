package edu.metrostate.ics342.mediatracker.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import edu.metrostate.ics342.mediatracker.R
import edu.metrostate.ics342.mediatracker.theme.starEmpty
import edu.metrostate.ics342.mediatracker.theme.starFilled

@Composable
fun StarRatingRow(
    rating: Int,
    onRatingChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        for (starNumber in 1..5) {
            IconButton(
                onClick = {
                    onRatingChange(starNumber)
                }
            ) {
                Icon(
                    painter = painterResource(
                        id = R.drawable.star
                    ),
                    contentDescription = "$starNumber star rating",
                    tint = if (starNumber <= rating) {
                        starFilled
                    } else {
                        starEmpty
                    },
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}