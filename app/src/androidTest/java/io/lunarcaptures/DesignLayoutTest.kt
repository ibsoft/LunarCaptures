package io.lunarcaptures

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Before
import org.junit.After
import org.junit.Test
import java.io.File

class DesignLayoutTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 private fun awaitText(text:String) { ui.waitUntil(10000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() } }
 private fun screenshot(name:String) {
  ui.waitForIdle()
  val instrumentation=InstrumentationRegistry.getInstrumentation()
  val file=File(instrumentation.targetContext.getExternalFilesDir(null),"review-screens/$name.png")
  file.parentFile!!.mkdirs()
  instrumentation.uiAutomation.takeScreenshot().useBitmap { bitmap -> file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) } }
 }
 @Before fun prepare() { prepareTestAppearance() }
 @After fun cleanup() {
  ui.runOnUiThread { ui.activity.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
  prepareTestAppearance();ui.waitForIdle()
 }
 @Test fun portraitGreekLightAndLandscape() {
  awaitText("Projects")
  screenshot("home-en")
  ui.onNodeWithText("Settings").performClick()
  ui.onNodeWithText("Ελληνικά").performClick()
  awaitText("Ρυθμίσεις")
  ui.onNodeWithText("Κόκκινο αστεροσκοπείου").performScrollTo().assertIsDisplayed()
  screenshot("settings-el")
  ui.onNodeWithText("Φωτεινό").performScrollTo().performClick()
  ui.waitUntil(10000) { ui.onAllNodes(hasText("Φωτεινό") and isSelected()).fetchSemanticsNodes().isNotEmpty() }
  screenshot("settings-light-el")
  ui.onNodeWithText("English").performScrollTo().performClick()
  awaitText("Lunar Silver")
  ui.onNodeWithText("Lunar Silver").performScrollTo().performClick()
  ui.waitUntil(10000) { ui.onAllNodes(hasText("Lunar Silver") and isSelected()).fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Projects").performClick()
  ui.runOnUiThread { ui.activity.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
  ui.waitUntil(10000) { ui.activity.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE }
  ui.onNodeWithText("Session name").performScrollTo().assertIsDisplayed()
  ui.onNodeWithText("Create session").performScrollTo().assertIsDisplayed()
  screenshot("landscape-en")
  ui.runOnUiThread { ui.activity.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
 }
}
private inline fun <T> Bitmap.useBitmap(block:(Bitmap)->T):T=try { block(this) } finally { recycle() }
