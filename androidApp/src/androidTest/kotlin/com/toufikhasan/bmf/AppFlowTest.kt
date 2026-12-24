package com.toufikhasan.bmf

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun readsABookFromWelcomeToFinished() {
        capture("1-welcome")
        compose.onNodeWithTag("name").performScrollTo().performTextInput("Mina")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithTag("start").performScrollTo().performClick()

        compose.onNodeWithTag("home").assertIsDisplayed()
        capture("2-home")

        compose.onNodeWithText("Explore").performClick()
        capture("3-explore")
        compose.onNodeWithTag("search").performTextInput("treasure")
        compose.onNodeWithContentDescription("Treasure Island by Robert Louis Stevenson").performClick()

        compose.onNodeWithTag("detail").assertIsDisplayed()
        compose.onNodeWithTag("save").performClick()
        capture("4-detail")
        compose.onNodeWithTag("read").performScrollTo().performClick()

        capture("5-reader")
        compose.onNodeWithTag("reader-settings").performClick()
        compose.onNodeWithText("Sepia").performClick()
        capture("6-reader-settings")
        Espresso.pressBack()
        compose.waitForIdle()

        compose.onNodeWithTag("reader").performScrollToNode(hasTestTag("finish"))
        compose.onNodeWithTag("finish").performClick()
        compose.onNodeWithText("Read again").assertIsDisplayed()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        compose.onNodeWithText("Library").performClick()
        compose.onNodeWithText("Saved").performClick()
        compose.onNodeWithContentDescription("Treasure Island by Robert Louis Stevenson").assertIsDisplayed()
        capture("7-library")

        compose.onNodeWithText("You").performClick()
        capture("8-you")
        compose.onNodeWithText("বাংলা").performScrollTo().performClick()
        compose.onNodeWithText("হোম").performClick()
        capture("9-home-bangla")
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir("screenshots")
        File(directory, "$name.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
