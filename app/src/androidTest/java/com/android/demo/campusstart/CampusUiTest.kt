package com.android.demo.campusstart

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class CampusUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunches_andDisplaysInitialScreen() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("CampusStart", substring = true, ignoreCase = true)
            .assertIsDisplayed()
    }

    @Test
    fun splashToWelcome_showsGetStartedAction() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeTestRule.onNodeWithText("Get Started", substring = true).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeTestRule.onNodeWithText("Get Started", substring = true).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Continue in Demo Mode", substring = true).assertIsDisplayed()
    }
}
