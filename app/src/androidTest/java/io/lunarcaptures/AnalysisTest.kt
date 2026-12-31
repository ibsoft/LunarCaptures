package io.lunarcaptures

import android.graphics.Rect
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.util.UUID

internal fun analysisFixture():Pair<CaptureLibrary,Clip> = runBlocking {
 val instrumentation=InstrumentationRegistry.getInstrumentation()
 val library=CaptureLibrary(instrumentation.targetContext)
 val file=library.newFile()
 instrumentation.context.assets.open("quality-fixture.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
 library to library.save(file,CaptureMode("synthetic-test-only",64,64,6,"video/avc",1_000_000,6,6,0,false),null)
}
class AnalysisTest {
 @Test fun decoderPreservesFramesTimestampsAndBlurRanking()=runBlocking {
  val (library,clip)=analysisFixture()
  val scores=mutableListOf<Double>();val pts=mutableListOf<Long>()
  val count=FrameDecoder().decode(library.resolve(clip)) { frame ->
   assertEquals(64,frame.width);assertEquals(64,frame.height);assertEquals(scores.size,frame.index)
   pts.add(frame.timestampUs)
   val q=NativeQuality.measure(frame.pixels,frame.width,frame.height,235)
   assertEquals(4096.0,q.drop(5).sum(),0.0)
   scores.add(q[0]);assertTrue(q[1]>0)
  }
  val extracted=FrameDecoder().extract(library.resolve(clip),8)
  assertEquals(8,extracted.index);assertEquals(pts[8],extracted.timestampUs)
  assertEquals(scores[8],NativeQuality.measure(extracted.pixels,64,64,235)[0],1e-8)
  assertEquals(12,count);assertEquals(0L,pts.first())
  assertTrue(pts.zipWithNext().all { it.second>it.first })
  assertTrue("Blurred frames should rank below sharp frames",scores.take(6).min()>scores.drop(6).max())
 }
 @Test fun cancellationPreservesPreviousAnalysisAndOriginal()=runBlocking {
  val (library,clip)=analysisFixture();val file=library.resolve(clip);val bytes=file.readBytes()
  val dir=File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,"analysis-test-${UUID.randomUUID()}")
  try {
   val store=AnalysisStore(dir);val report=store.analyze(clip,file) { _,_-> }
   assertEquals(12,report.scores.size);assertEquals(3,report.selected(25).size)
   assertTrue(report.selected(25).all { it.index<6 })
   val selection=FrameSelection(50).override(0,false).override(11,true)
   store.writeSelection(report,selection)
   assertEquals(selection,store.readSelection(report));assertFalse(selection.indices(report).contains(0));assertTrue(selection.indices(report).contains(11))
   assertEquals(report,store.load(clip.id));assertEquals(4096,File(store.runDirectory(report),"reference.y8").length().toInt())
   var cancelled=false
   try { store.analyze(clip,file) { _,_-> throw CancellationException("test") } } catch(_:CancellationException) { cancelled=true }
   assertTrue(cancelled);assertEquals(report,store.load(clip.id));assertArrayEquals(bytes,file.readBytes())
   assertTrue(File(dir,clip.id).listFiles()!!.none { it.name.endsWith(".partial") })
  } finally { dir.deleteRecursively() }
 }
 @Test fun croppedPaddedLumaAndInvalidBounds() {
  val buffer=ByteBuffer.allocate(200);buffer.position(3)
  for(y in 0..7) for(x in 0..7) buffer.put(3+y*20+x*2,(y*8+x).toByte())
  val result=ByteArray(9);LumaCopy.copy(buffer,20,2,Rect(1,2,4,5),result)
  assertArrayEquals(byteArrayOf(17,18,19,25,26,27,33,34,35),result)
  buffer.limit(30)
  assertThrows(IllegalArgumentException::class.java) { LumaCopy.copy(buffer,20,2,Rect(1,2,4,5),result) }
  assertThrows(IllegalArgumentException::class.java) { NativeQuality.measure(ByteArray(8),3,3,255) }
 }
 @Test fun damagedVideoIsRejectedAndPlayableOrphanRecovered()=runBlocking {
  val instrumentation=InstrumentationRegistry.getInstrumentation();val library=CaptureLibrary(instrumentation.targetContext)
  val file=library.newFile();instrumentation.context.assets.open("quality-fixture.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
  val original=file.readBytes()
  library.releasePending(file)
  assertEquals(0,library.recover(listOf(file)))
  assertEquals(0,library.recover(listOf(file)))
  val clip=ProjectDatabase.get(instrumentation.targetContext).clips().find(file.nameWithoutExtension)!!
  assertEquals(12L,clip.frames);assertEquals(0,clip.requestedFps);assertArrayEquals(original,file.readBytes())
  val bad=library.newFile().apply { writeText("not a video") }
  library.releasePending(bad)
  try {
   assertEquals(1,library.recover(listOf(bad)))
   var rejected=false;try { FrameDecoder().decode(bad) { fail("Invalid video decoded") } } catch(_:Exception) { rejected=true }
   assertTrue(rejected);assertTrue(bad.exists())
  } finally { bad.delete() }
 }
}

class ImportBoundsTest {
 @Test fun boundedCopyRejectsOversizeAndPreservesSource()=runBlocking {
  val source=ByteArray(70000) { (it%251).toByte() }
  val out=java.io.ByteArrayOutputStream()
  assertEquals(70000L,copyBounded(source.inputStream(),out,70000) {})
  assertArrayEquals(source,out.toByteArray())
  var rejected=false
  try { copyBounded(source.inputStream(),java.io.ByteArrayOutputStream(),69999) {} } catch(_:IllegalArgumentException) { rejected=true }
  assertTrue(rejected)
  var cancelled=false
  try { copyBounded(source.inputStream(),java.io.ByteArrayOutputStream(),70000) { throw CancellationException("cancel import") } } catch(_:CancellationException) { cancelled=true }
  assertTrue(cancelled)
 }
}
