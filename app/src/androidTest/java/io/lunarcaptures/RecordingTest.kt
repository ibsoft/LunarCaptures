package io.lunarcaptures

import android.Manifest
import android.media.MediaExtractor
import android.media.MediaFormat
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RecordingTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 private lateinit var model:CaptureModel
 @Before fun setup() {
  prepareTestAppearance()
  InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission("io.lunarcaptures",Manifest.permission.CAMERA)
  ui.waitUntil(10000) { ui.onAllNodesWithText("Projects").fetchSemanticsNodes().isNotEmpty() }
  ui.runOnUiThread { model=ViewModelProvider(ui.activity)[CaptureModel::class.java] }
  ui.onNodeWithText("Camera",useUnmergedTree=true).performClick()
  ui.onNodeWithText("Start preview").performScrollTo().performClick()
  ui.waitUntil(20000) { model.engine.status.value.phase in listOf(CapturePhase.PREVIEW,CapturePhase.ERROR) }
  assertEquals(model.engine.status.value.toString(),CapturePhase.PREVIEW,model.engine.status.value.phase)
 }
 private fun saved(previous:String?):Clip {
  ui.waitUntil(20000) { model.engine.status.value.lastClipId!=previous }
  val id=model.engine.status.value.lastClipId!!
  val clip=runBlocking { ProjectDatabase.get(ui.activity).clips().find(id) }!!
  val file=model.library.resolve(clip)
  assertTrue(file.length()>1024)
  assertTrue(clip.frames>1)
  assertTrue(clip.durationUs in 100_000..7_000_000L)
  assertTrue(clip.rotation in listOf(0,90,180,270))
  val ex=MediaExtractor()
  try {
   ex.setDataSource(file.absolutePath)
   assertEquals(1,ex.trackCount)
   assertTrue(ex.getTrackFormat(0).getString(MediaFormat.KEY_MIME)!!.startsWith("video/"))
  } finally { ex.release() }
  return clip
 }
 @Test fun fullScreenViewfinderPortraitLandscapeAndControls() {
  fun screenshot(name:String) {
   val instrumentation=InstrumentationRegistry.getInstrumentation()
   val file=java.io.File(ui.activity.getExternalFilesDir(null),"review-screens/$name.png");file.parentFile!!.mkdirs()
   var capture=instrumentation.uiAutomation.takeScreenshot()
   repeat(3) { if(capture==null) { android.os.SystemClock.sleep(250);capture=instrumentation.uiAutomation.takeScreenshot() } }
   val bitmap=checkNotNull(capture) { "Emulator screenshot was unavailable after retries" }
   try { file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it) } } finally { bitmap.recycle() }
  }
  try {
   ui.onNodeWithTag("capture-fullscreen").assertIsDisplayed()
   val bounds=ui.onNodeWithTag("camera-preview").fetchSemanticsNode().boundsInRoot
   assertTrue("Viewfinder should use the screen height",bounds.height>ui.activity.resources.displayMetrics.heightPixels*.85f)
   ui.onNodeWithTag("capture-record").assertIsDisplayed()
   val density=ui.activity.resources.displayMetrics.density
   assertTrue(ui.onNodeWithTag("capture-toolbar").fetchSemanticsNode().boundsInRoot.height<=57*density)
   assertTrue(ui.onNodeWithTag("capture-topbar").fetchSemanticsNode().boundsInRoot.height<=49*density)
   screenshot("camera-fullscreen-portrait")
   ui.onNodeWithTag("capture-focus-toggle").performClick()
   ui.onNodeWithTag("capture-autofocus").performClick()
   ui.onNodeWithTag("capture-focus").assertIsDisplayed()
   screenshot("camera-focus-portrait")
   ui.onNodeWithTag("capture-focus-toggle").performClick()
   ui.onNodeWithTag("capture-controls").performClick()
   ui.onNodeWithText("10 s",substring=false).performClick()
   ui.onNodeWithTag("capture-controls").performClick()
   val originalActivity=ui.activity
   ui.runOnUiThread { ui.activity.requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
   ui.waitUntil(20000) { ui.activity.resources.configuration.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE && model.engine.status.value.phase==CapturePhase.PREVIEW }
   assertSame(originalActivity,ui.activity)
   ui.onNodeWithTag("capture-fullscreen").assertIsDisplayed()
   ui.onNodeWithTag("capture-record").assertIsDisplayed()
   screenshot("camera-fullscreen-landscape")
   ui.onNodeWithTag("capture-controls").performClick()
   ui.onNodeWithTag("capture-record").assertIsDisplayed()
   screenshot("camera-controls-landscape")
   ui.onNodeWithTag("capture-close").performClick()
   ui.waitUntil(10000) { model.engine.status.value.phase==CapturePhase.IDLE }
  } finally {
   ui.runOnUiThread { ui.activity.requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
  }
 }
 @Test fun rotationDoesNotRestartActiveRecording() {
  val activity=ui.activity;val previous=model.engine.status.value.lastClipId
  try {
   model.engine.record(15,0,null)
   ui.waitUntil(15000) { model.engine.status.value.phase==CapturePhase.RECORDING && model.engine.status.value.elapsedMs>800 }
   ui.runOnUiThread { ui.activity.requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
   ui.waitUntil(10000) { ui.activity.resources.configuration.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE }
   assertSame(activity,ui.activity)
   assertEquals(CapturePhase.RECORDING,model.engine.status.value.phase)
   assertEquals(previous,model.engine.status.value.lastClipId)
   model.engine.stop()
   ui.waitUntil(20000) { model.engine.status.value.lastClipId!=previous }
   val clip=runBlocking { ProjectDatabase.get(ui.activity).clips().find(model.engine.status.value.lastClipId!!) }!!
   assertTrue(clip.durationUs>500_000);assertTrue(model.library.resolve(clip).length()>1024)
  } finally { model.engine.stop();ui.runOnUiThread { ui.activity.requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT } }
 }
 @Test fun durationLimitAndSecondRecordingSurviveRecreation() {
  val before=model.engine.status.value.lastClipId
  ui.onNodeWithTag("capture-record").performClick()
  ui.waitUntil(15000) { model.engine.status.value.phase==CapturePhase.RECORDING || model.engine.status.value.phase==CapturePhase.ERROR }
  assertEquals(model.engine.status.value.toString(),CapturePhase.RECORDING,model.engine.status.value.phase)
  val first=saved(before)
  var decoded=0
  runBlocking { decoded=FrameDecoder().decode(model.library.resolve(first)) { frame -> assertEquals(first.width,frame.width);assertEquals(first.height,frame.height) } }
  assertEquals(first.frames,decoded.toLong())
  assertTrue("5-second clip was unexpectedly short: ${first.durationUs}",first.durationUs>=3_000_000)
  ui.waitUntil(15000) { model.engine.status.value.phase==CapturePhase.PREVIEW }
  model.engine.record(5,0,null)
  ui.waitUntil(15000) { model.engine.status.value.elapsedMs>1200 }
  ui.activityRule.scenario.recreate()
  val second=saved(first.id)
  assertNotEquals(first.id,second.id)
  model.engine.stop();model.engine.stop()
  assertEquals(second.id,model.engine.status.value.lastClipId)
  assertEquals(first,runBlocking { ProjectDatabase.get(ui.activity).clips().find(first.id) })
 }
}
