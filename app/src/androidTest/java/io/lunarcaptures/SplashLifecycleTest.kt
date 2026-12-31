package io.lunarcaptures
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*
import org.junit.Assert.*
class SplashLifecycleTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 @Test fun startupFinishesAndRotationDoesNotReplayIt() {
  prepareTestAppearance()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Projects").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Settings").performClick()
  val original=ui.activity
  try {
   ui.runOnUiThread { ui.activity.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
   ui.waitUntil(10000) { ui.activity.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE }
   assertSame(original,ui.activity)
   ui.onNodeWithTag("launch-intro").assertDoesNotExist()
   ui.onNodeWithText("English").assertExists()
   ui.activityRule.scenario.recreate()
   ui.onNodeWithTag("launch-intro").assertDoesNotExist()
   ui.onNodeWithText("English").assertExists()
  } finally { ui.runOnUiThread { ui.activity.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_PORTRAIT } }
 }
}
