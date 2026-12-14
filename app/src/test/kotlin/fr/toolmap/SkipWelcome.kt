package fr.toolmap

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

/**
 * A test of the whole app starts as a first installation, so the tutorial's welcome covers the map (P41.17.2):
 * « Passer le tuto », below the fold of the small test screen, closes it as a user would, before the test goes on.
 */
fun ComposeTestRule.skipWelcome() {
    waitForIdle()
    if (onAllNodesWithText("Passer le tuto").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithText("Passer le tuto").performScrollTo().performClick()
        waitForIdle()
    }
}
