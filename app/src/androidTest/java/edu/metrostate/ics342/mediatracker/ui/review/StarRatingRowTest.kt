package edu.metrostate.ics342.mediatracker.ui.review

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StarRatingRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun clickFourthStar_returnsRatingFour() {

        var selectedRating = 0

        composeTestRule.setContent {
            StarRatingRow(
                rating = 0,
                onRatingChange = {
                    selectedRating = it
                }
            )
        }

        // Find star #4 and click it
        composeTestRule
            .onNodeWithTag("rating_star_4")
            .performClick()

        // Make sure the callback received 4
        composeTestRule.runOnIdle {
            assertEquals(4, selectedRating)
        }
    }
}