package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.media3.session.MediaSessionService
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class ExampleRobolectricTest {

  private val robolectricServiceRule = object : ExternalResource() {
    override fun before() {
      val app = ApplicationProvider.getApplicationContext<Application>()
      Shadows.shadowOf(app).declareActionUnbindable(MediaSessionService.SERVICE_INTERFACE)
    }
  }

  private val composeTestRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(robolectricServiceRule).around(composeTestRule)

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SONiQ", appName)
  }

  @Test
  fun `main activity launches cleanly and navigates across tabs and tools`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_favorites_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_songs").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_albums").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_folders").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_playlists").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_home").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_settings_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_eq_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("eq_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tools_row"))
    composeTestRule.onNodeWithTag("home_tools_row").performScrollToNode(hasTestTag("home_chip_themes"))
    composeTestRule.onNodeWithTag("home_chip_themes").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("theme_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_search_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("search_input_field").assertIsDisplayed()
  }
}
