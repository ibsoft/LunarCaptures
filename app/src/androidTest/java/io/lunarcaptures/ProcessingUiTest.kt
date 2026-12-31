package io.lunarcaptures

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import java.io.File

class ProcessingUiTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 @Test fun analysisSelectionGraphAndLanguageSurviveRecreation() {
  prepareTestAppearance()
  val (_,clip)=analysisFixture()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Processing").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Processing").performClick()
  lateinit var model:ProcessingModel
  ui.runOnUiThread { model=ViewModelProvider(ui.activity)[ProcessingModel::class.java];model.select(clip) }
  ui.waitUntil(10000) { model.clips.value.any { it.id==clip.id } && ui.onAllNodesWithText("Analyze frames",substring=false).fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Analyze frames",substring=false).performScrollTo().performClick()
  ui.waitUntil(30000) { model.report.value!=null || model.error.value }
  assertFalse("Analysis failed",model.error.value);assertEquals(12,model.report.value!!.scores.size)
  ui.onNodeWithTag("quality-graph").performScrollTo().assertIsDisplayed()
  ui.onNodeWithText("50%",substring=false).performScrollTo().performClick()
  ui.onNodeWithText("Best frames 50% · Selected 6/12").assertExists()
  screenshot("analysis-quality-en")
  ui.onNodeWithText("Stack selected frames").performScrollTo().performClick()
  ui.waitUntil(30000) { model.master.value!=null || model.error.value }
  assertFalse("Stack failed",model.error.value);assertEquals(6,model.master.value!!.used)
  ui.waitUntil(10000) { ui.onAllNodesWithTag("stack-master").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithTag("stack-master").performScrollTo().assertIsDisplayed()
  screenshot("stack-master-en")
  ui.onNodeWithText("Wavelet Studio").performScrollTo().performClick()
  lateinit var waves:WaveletModel
  ui.runOnUiThread { waves=ViewModelProvider(ui.activity)[WaveletModel::class.java] }
  ui.waitUntil(15000) { waves.preview.value!=null || waves.error.value }
  assertFalse(waves.error.value)
  ui.onNodeWithText("Gentle detail").performScrollTo().performClick()
  ui.waitUntil(10000) { !waves.previewing.value }
  ui.onNodeWithText("Apply at full resolution").performScrollTo().performClick()
  ui.waitUntil(15000) { waves.saved.value!=null || waves.error.value }
  assertFalse(waves.error.value);assertNotNull(waves.saved.value)
  ui.onNodeWithTag("wavelet-preview").performScrollTo().assertIsDisplayed()
  screenshot("wavelet-studio-en")
  ui.activityRule.scenario.recreate()
  ui.onNodeWithTag("wavelet-preview").assertExists()
  ui.onNodeWithText("Close",substring=false).performScrollTo().performClick()
  ui.onNodeWithText("Restoration Studio").performScrollTo().performClick()
  lateinit var restore:RestorationModel
  ui.runOnUiThread { restore=ViewModelProvider(ui.activity)[RestorationModel::class.java] }
  ui.waitUntil(15000) { restore.preview.value!=null || restore.error.value }
  assertFalse(restore.error.value)
  ui.onNodeWithText("Apply at full resolution").performScrollTo().performClick()
  ui.waitUntil(15000) { restore.saved.value!=null || restore.error.value }
  assertFalse(restore.error.value);assertNotNull(restore.saved.value)
  ui.onNodeWithTag("restoration-preview").performScrollTo()
  screenshot("restoration-studio-en")
  ui.onNode(hasContentDescription("Full screen") and hasAnyAncestor(hasTestTag("restoration-preview"))).performScrollTo().performClick()
  ui.onNodeWithTag("image-fullscreen").assertIsDisplayed()
  screenshot("processing-fullscreen-en")
  val sameActivity=ui.activity;val editId=restore.saved.value!!.id
  ui.runOnUiThread { ui.activity.requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
  ui.waitUntil(10000) { ui.activity.resources.configuration.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE }
  assertSame(sameActivity,ui.activity);assertEquals(editId,restore.saved.value!!.id)
  ui.onNodeWithTag("image-fullscreen").assertIsDisplayed()
  screenshot("processing-fullscreen-landscape")
  ui.runOnUiThread { ui.activity.requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
  ui.waitUntil(10000) { ui.activity.resources.configuration.orientation==android.content.res.Configuration.ORIENTATION_PORTRAIT }
  ui.onNodeWithTag("inspection-close").performClick()
  ui.activityRule.scenario.recreate()
  ui.onNodeWithTag("restoration-preview").assertExists()
  ui.onNodeWithText("Close",substring=false).performScrollTo().performClick()
  ui.onNodeWithTag("analysis-reference").performScrollTo().assertIsDisplayed()
  screenshot("analysis-reference-en")
  ui.activityRule.scenario.recreate()
  ui.onNodeWithText("Best frames 50% · Selected 6/12").assertExists()
  ui.onNodeWithText("Settings").performClick();ui.onNodeWithText("Ελληνικά").performScrollTo().performClick()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Επεξεργασία").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Επεξεργασία").performClick()
  ui.onNodeWithTag("quality-graph").performScrollTo().assertIsDisplayed()
  screenshot("analysis-quality-el")
  prepareTestAppearance()
 }
 private fun screenshot(name:String) {
  ui.waitForIdle()
  android.os.SystemClock.sleep(300)
  val i=InstrumentationRegistry.getInstrumentation();val file=File(i.targetContext.getExternalFilesDir(null),"review-screens/$name.png");file.parentFile!!.mkdirs()
  var capture=i.uiAutomation.takeScreenshot()
  repeat(3) { if(capture==null) { android.os.SystemClock.sleep(250);capture=i.uiAutomation.takeScreenshot() } }
  val bitmap=checkNotNull(capture) { "Emulator screenshot was unavailable after retries" }
  try { file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) } } finally { bitmap.recycle() }
 }
}
