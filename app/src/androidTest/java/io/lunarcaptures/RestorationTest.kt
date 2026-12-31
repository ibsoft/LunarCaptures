package io.lunarcaptures
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

class RestorationTest {
 @Test fun nativeBoundsPositivityAndCancellation() {
  val input=FloatArray(64*64) { 37.25f }
  assertArrayEquals(input,NativeRestoration.render(input,64,64,1.3,12,AtomicBoolean(false)),1e-5f)
  assertThrows(CancellationException::class.java) { NativeRestoration.render(input,64,64,1.0,8,AtomicBoolean(true)) }
  for(sigma in listOf(Double.NaN,0.0,4.1)) assertThrows(IllegalArgumentException::class.java) { NativeRestoration.render(input,64,64,sigma,8,AtomicBoolean(false)) }
  assertThrows(IllegalArgumentException::class.java) { NativeRestoration.render(floatArrayOf(-1f),1,1,1.0,8,AtomicBoolean(false)) }
  assertThrows(IllegalArgumentException::class.java) { NativeRestoration.render(input,64,64,1.0,31,AtomicBoolean(false)) }
  val flag=AtomicBoolean(false);val thread=Thread { android.os.SystemClock.sleep(10);flag.set(true) }.apply { start() }
  try { assertThrows(CancellationException::class.java) { NativeRestoration.render(FloatArray(1280*720) { (it%251).toFloat() },1280,720,2.0,30,flag) } } finally { thread.join() }
 }
 @Test fun immutableMasterRecipeAndFitsExport():Unit=runBlocking {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val directory=File(context.cacheDir,"restoration-test-${UUID.randomUUID()}").apply { mkdirs() }
  val file=File(directory,"master.fits")
  val input=FloatArray(64*64) { 110f+30*kotlin.math.sin(it*.17).toFloat() }
  try {
   file.outputStream().use { FitsImage.write(it,64,64,input,5,0,"0".repeat(64)) }
   val original=file.readBytes();val image=FitsImage.readOwnImage(file)
   val master=StackResult(UUID.randomUUID().toString(),64,64,5,0,5,0,8,directory)
   val store=RestorationStore(context);val recipe=RestorationRecipe(1.2,6)
   val edit=store.save(master,image,recipe,AtomicBoolean(false))
   assertEquals(edit,store.load(master));assertArrayEquals(original,file.readBytes());assertArrayEquals(input,image.pixels,0f)
   val output=File(edit.folder,"result.fits");val result=FitsImage.readOwnImage(output)
   assertTrue(result.pixels.all { it.isFinite() && it>=0 });assertFalse(input.contentEquals(result.pixels))
   val cards=output.readBytes().take(2880).toByteArray().toString(Charsets.US_ASCII).chunked(80)
   assertTrue(cards.any { it.startsWith("PSFSIGMA") && it.contains("1.2") });assertTrue(cards.any { it.startsWith("RLITER") && it.contains("6") })
   var canceled=false;try { store.save(master,image,recipe,AtomicBoolean(true)) } catch(_:CancellationException) { canceled=true }
   assertTrue(canceled);assertEquals(edit,store.load(master));assertArrayEquals(original,file.readBytes())
   val evidence=File(context.getExternalFilesDir(null),"review-screens/test-restoration.fits");evidence.parentFile!!.mkdirs();output.copyTo(evidence,overwrite=true)
  } finally { directory.deleteRecursively() }
 }
 @Test fun previewRetainsOriginalPixelScale() {
  val image=FloatImage(512,400,FloatArray(512*400) { it.toFloat() },0,5,null)
  val crop=restorationPreview(image)
  assertEquals(256,crop.width);assertEquals(256,crop.height)
  for(y in 0 until 256) for(x in 0 until 256) assertEquals(image.pixels[(y+72)*512+x+128],crop.pixels[y*256+x],0f)
 }
}
