package io.lunarcaptures
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class StackingTest {
 @Test fun streamingStackPreservesMasterAndCancellation()=runBlocking {
  val (library,clip)=analysisFixture();val context=InstrumentationRegistry.getInstrumentation().targetContext
  val directory=File(context.cacheDir,"stack-test-${UUID.randomUUID()}")
  try {
   val analysis=AnalysisStore(directory);val report=analysis.analyze(clip,library.resolve(clip)) { _,_-> }
   val store=StackStore(context,analysis)
   val result=store.stack(clip,library.resolve(clip),report,FrameSelection(50),8) { _,_-> }
   assertEquals(6,result.used);assertEquals(0,result.rejected);assertEquals(6,result.selected)
   assertEquals(result,store.load(report))
   val master=File(result.folder,"master.fits");val bytes=master.readBytes()
   assertEquals(0,bytes.size%2880)
   assertTrue(String(bytes,0,2880,Charsets.US_ASCII).contains("BITPIX  =                  -32"))
   var cancelled=false
   try { store.stack(clip,library.resolve(clip),report,FrameSelection(50),8) { _,_-> throw CancellationException("cancel stack") } } catch(_:CancellationException) { cancelled=true }
   assertTrue(cancelled);assertEquals(result,store.load(report));assertArrayEquals(bytes,master.readBytes())
   assertTrue(result.folder.parentFile!!.listFiles()!!.none { it.name.endsWith(".partial") })
   val evidence=File(context.getExternalFilesDir(null),"review-screens/test-master.fits");evidence.parentFile!!.mkdirs();master.copyTo(evidence,overwrite=true)
   val altered=File(directory,"changed.mp4");library.resolve(clip).copyTo(altered);altered.appendText("changed")
   var rejected=false;try { store.stack(clip,altered,report,FrameSelection(50),8) { _,_-> } } catch(_:IllegalArgumentException) { rejected=true }
   assertTrue(rejected);assertEquals(result,store.load(report))
  } finally { directory.deleteRecursively() }
 }
 @Test fun nativeOwnershipAndInputBounds() {
  assertThrows(IllegalArgumentException::class.java) { NativeStack.create(ByteArray(5),64,64,8) }
  val handle=NativeStack.create(ByteArray(4096) { 100 },64,64,8)
  assertThrows(IllegalArgumentException::class.java) { NativeStack.add(handle,ByteArray(12)) }
  assertEquals(1,NativeStack.add(handle,ByteArray(4096) { 100 })[3].toInt())
  assertThrows(IllegalArgumentException::class.java) { NativeStack.master(handle) }
  NativeStack.close(handle);NativeStack.close(handle)
  assertThrows(IllegalArgumentException::class.java) { NativeStack.info(handle) }
 }
}
