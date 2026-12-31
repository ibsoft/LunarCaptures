package io.lunarcaptures
import android.app.Application
import android.content.ContentValues
import android.provider.MediaStore
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class DocumentIoTest {
 private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
 private fun destination(extension:String,mime:String)=context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,ContentValues().apply {
  put(MediaStore.MediaColumns.DISPLAY_NAME,"LunarCaptures-test-${UUID.randomUUID()}.$extension")
  put(MediaStore.MediaColumns.MIME_TYPE,mime)
  put(MediaStore.MediaColumns.RELATIVE_PATH,"Download/LunarCaptures-tests")
 })!!
 @Test fun contentProviderImportPreservesSource()=runBlocking {
  val uri=destination("mp4","video/mp4");val resolver=context.contentResolver
  try {
   val source=InstrumentationRegistry.getInstrumentation().context.assets.open("quality-fixture.mp4").use { it.readBytes() }
   resolver.openOutputStream(uri)!!.use { it.write(source) }
   val library=CaptureLibrary(context);val clip=library.importVideo(resolver,uri) {}
   assertEquals(12L,clip.frames);assertEquals("imported",clip.cameraId)
   assertArrayEquals(source,library.resolve(clip).readBytes())
   assertArrayEquals(source,resolver.openInputStream(uri)!!.use { it.readBytes() })
  } finally { resolver.delete(uri,null,null) }
 }
 @Test fun contentProviderExportPreservesFloatMaster()=runBlocking {
  val uri=destination("fits","application/fits");val resolver=context.contentResolver
  val directory=File(context.cacheDir,"export-test-${UUID.randomUUID()}").apply { mkdirs() }
  try {
   val file=File(directory,"master.fits")
   file.outputStream().use { FitsImage.write(it,3,3,FloatArray(9) { it+.125f },2,0) }
   val expected=file.readBytes()
   val model=ProcessingModel(context.applicationContext as Application)
   model.master.value=StackResult(UUID.randomUUID().toString(),3,3,2,0,2,0,8,directory)
   model.exportMaster(uri)
   withTimeout(10000) { model.busy.filter { !it }.first() }
   assertTrue(model.exported.value);assertFalse(model.error.value)
   assertArrayEquals(expected,resolver.openInputStream(uri)!!.use { it.readBytes() });assertArrayEquals(expected,file.readBytes())
  } finally { resolver.delete(uri,null,null);directory.deleteRecursively() }
 }
}
