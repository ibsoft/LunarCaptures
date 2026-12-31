package io.lunarcaptures
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.UUID

class DeletionTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 @Test fun rightSwipeConfirmsAndCancelPreservesSessionAndVideo() {
  prepareTestAppearance()
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val db=ProjectDatabase.get(context);val name="Delete test ${UUID.randomUUID().toString().take(6)}"
  val id=runBlocking { db.projects().insert(Project(name=name,created=System.currentTimeMillis())) }
  ui.waitUntil(10000) { ui.onAllNodesWithTag("swipe-session-$id").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithTag("swipe-session-$id").performScrollTo().performTouchInput { swipeLeft() }
  ui.onNodeWithTag("confirm-delete").assertDoesNotExist()
  ui.onNodeWithTag("swipe-session-$id").performTouchInput { swipeRight() }
  ui.onNodeWithTag("cancel-delete").performClick()
  assertNotNull(runBlocking { db.projects().find(id) })
  ui.onNodeWithTag("swipe-session-$id").performTouchInput { swipeRight() }
  ui.onNodeWithTag("confirm-delete").performClick()
  ui.waitUntil(10000) { runBlocking { db.projects().find(id)==null } }
  val (library,clip)=analysisFixture();val bytes=library.resolve(clip).readBytes()
  ui.onNodeWithText("Camera",useUnmergedTree=true).performClick()
  ui.waitUntil(10000) { ui.onAllNodesWithTag("swipe-video-${clip.id}").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithTag("swipe-video-${clip.id}").performScrollTo().performTouchInput { swipeRight() }
  ui.onNodeWithTag("cancel-delete").performClick()
  assertArrayEquals(bytes,library.resolve(clip).readBytes())
  ui.onNodeWithTag("swipe-video-${clip.id}").performTouchInput { swipeRight() }
  ui.onNodeWithTag("confirm-delete").performClick()
  ui.waitUntil(10000) { runBlocking { db.clips().find(clip.id)==null } && !library.resolve(clip).exists() }
  ui.onNodeWithTag("swipe-video-${clip.id}").assertDoesNotExist()
 }
 @Test fun sessionDetachAndInterruptedDeletionRecovery():Unit=runBlocking {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val db=ProjectDatabase.get(context);val id=db.projects().insert(Project(name="Deletion recovery fixture",created=1))
  val library=CaptureLibrary(context);val file=library.newFile()
  InstrumentationRegistry.getInstrumentation().context.assets.open("quality-fixture.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
  val clip=library.save(file,CaptureMode("synthetic-test",64,64,6,"video/avc",1000000,6,6,0,false),id)
  val original=file.readBytes()
  val outside=File(context.cacheDir,"outside-${UUID.randomUUID()}.mp4").apply { writeBytes(original) }
  val results=File(context.filesDir,"analysis/${clip.id}").apply { mkdirs() }
  File(results,"derived.fixture").writeText("test only")
  try {
   db.deleteSession(id)
   assertNull(db.projects().find(id));assertNull(db.clips().find(clip.id)!!.projectId)
   assertArrayEquals(original,file.readBytes())
   library.delete(clip)
   assertNull(db.clips().find(clip.id));assertFalse(file.exists());assertFalse(results.exists());assertEquals(1,db.deletions().contains(clip.id))
   // Re-create only this test-owned copy to emulate interruption after the database commit.
   file.writeBytes(original);results.mkdirs();File(results,"pending.fixture").writeText("test only")
   assertEquals(0,library.recover(listOf(file)))
   assertFalse(file.exists());assertFalse(results.exists());assertNull(db.clips().find(clip.id))
   assertArrayEquals(original,outside.readBytes())
   library.delete(clip) // Idempotent retry.
  } finally { outside.delete();library.delete(clip);db.deleteSession(id) }
 }
}
