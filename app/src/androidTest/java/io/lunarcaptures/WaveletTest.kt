package io.lunarcaptures
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

class WaveletTest {
 @Test fun reconstructionNativeCancellationAndBounds() {
  val input=FloatArray(64*64) { (it*37%251).toFloat()+.25f }
  val unity=FloatArray(6) { 1f };val zero=FloatArray(6)
  assertArrayEquals(input,NativeWavelet.render(input,64,64,unity,zero,AtomicBoolean(false)),1e-5f)
  assertThrows(CancellationException::class.java) { NativeWavelet.render(input,64,64,unity,zero,AtomicBoolean(true)) }
  assertThrows(IllegalArgumentException::class.java) { NativeWavelet.render(input,64,64,FloatArray(6) { Float.NaN },zero,AtomicBoolean(false)) }
  val flag=AtomicBoolean(false);val thread=Thread { android.os.SystemClock.sleep(5);flag.set(true) }.apply { start() }
  try { assertThrows(CancellationException::class.java) { NativeWavelet.render(FloatArray(1280*720) { (it%251).toFloat() },1280,720,unity,zero,flag) } }
  finally { thread.join() }
 }
 @Test fun editsRemainSeparateFromMasterAndReloadRecipe():Unit=runBlocking {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val directory=File(context.cacheDir,"wavelet-test-${UUID.randomUUID()}").apply { mkdirs() }
  val file=File(directory,"master.fits")
  val input=FloatArray(64*64) { 110f+30*kotlin.math.sin(it*.17).toFloat() }
  try {
   file.outputStream().use { FitsImage.write(it,64,64,input,5,0,"0".repeat(64)) }
   val original=file.readBytes();val image=FitsImage.readOwnImage(file);assertArrayEquals(input,image.pixels,0f)
   val master=StackResult(UUID.randomUUID().toString(),64,64,5,0,5,0,8,directory)
   val store=WaveletStore(context);val recipe=WaveletRecipe(listOf(1.2f,1.1f,1f,1f,1f,1f),listOf(1f,0f,0f,0f,0f,0f))
   val edit=store.save(master,image,recipe,AtomicBoolean(false))
   assertEquals(edit,store.load(master));assertArrayEquals(original,file.readBytes());assertArrayEquals(input,image.pixels,0f)
   val result=FitsImage.readOwnImage(File(edit.folder,"result.fits"))
   assertEquals(input.map(Float::toDouble).average(),result.pixels.map(Float::toDouble).average(),1e-5)
   assertFalse(input.contentEquals(result.pixels))
   var canceled=false;try { store.save(master,image,recipe,AtomicBoolean(true)) } catch(_:CancellationException) { canceled=true }
   assertTrue(canceled);assertEquals(edit,store.load(master));assertArrayEquals(original,file.readBytes())
   val evidence=File(context.getExternalFilesDir(null),"review-screens/test-wavelet.fits");evidence.parentFile!!.mkdirs();File(edit.folder,"result.fits").copyTo(evidence,overwrite=true)
  } finally { directory.deleteRecursively() }
 }
}
