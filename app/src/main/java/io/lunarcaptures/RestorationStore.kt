package io.lunarcaptures
import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.AtomicFile
import kotlinx.coroutines.*
import org.json.*
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.*

data class RestorationRecipe(val sigma:Double=1.0,val iterations:Int=8) {
 fun validate() { require(sigma.isFinite() && sigma in .4..4.0 && iterations in 1..30) }
}
data class RestorationEdit(val id:String,val folder:File,val recipe:RestorationRecipe,val clippedFraction:Double)
class RestorationStore(private val context:Context) {
 fun load(master:StackResult):RestorationEdit? {
  val base=File(master.folder,"restorations");val id=readAtomicText(File(base,"latest"),40)?.trim() ?: return null
  require(UUID.fromString(id).toString()==id)
  val folder=File(base,id);val metadata=File(folder,"recipe.json");require(metadata.length() in 1..65536)
  val j=JSONObject(metadata.readText());require(j.getInt("version")==1 && j.getString("sourceMaster")==master.runId)
  val recipe=RestorationRecipe(j.getDouble("sigma"),j.getInt("iterations")).also { it.validate() }
  require(File(folder,"result.fits").isFile)
  return RestorationEdit(id,folder,recipe,j.getDouble("previewClippedFraction"))
 }
 suspend fun save(master:StackResult,source:FloatImage,recipe:RestorationRecipe,cancelled:AtomicBoolean):RestorationEdit {
  recipe.validate();require(source.width==master.width && source.height==master.height && source.used==master.used)
  val scope=currentCoroutineContext();scope.ensureActive()
  val memory=ActivityManager.MemoryInfo();context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
  require(!memory.lowMemory && memory.availMem>(source.pixels.size.toLong()*88+128L*1024*1024)*2) { "restoration_memory_budget" }
  require(master.folder.usableSpace>source.pixels.size.toLong()*5+64L*1024*1024)
  val id=UUID.randomUUID().toString();val base=File(master.folder,"restorations").apply { mkdirs() };val temporary=File(base,"$id.partial").apply { check(mkdir()) }
  try {
   val values=NativeRestoration.render(source.pixels,source.width,source.height,recipe.sigma,recipe.iterations,cancelled)
   scope.ensureActive();if(cancelled.get()) throw CancellationException()
   val clipped=values.count { it<0 || it>255 }.toDouble()/values.size
   File(temporary,"result.fits").outputStream().buffered(65536).use { FitsImage.write(it,source.width,source.height,values,source.used,source.rotation,source.sourceSha256,stage="RESTORE",sigma=recipe.sigma,iterations=recipe.iterations) }
   val bitmap=displayBitmap(source.copy(pixels=values))
   try { File(temporary,"preview.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) } } finally { bitmap.recycle() }
   val recipeJson=JSONObject().put("version",1).put("sourceMaster",master.runId).put("algorithm","gaussian-rl-reflect101-adjoint-normalized-v1")
    .put("sigma",recipe.sigma).put("iterations",recipe.iterations).put("previewClippedFraction",clipped).put("createdUtcMillis",System.currentTimeMillis())
   File(temporary,"recipe.json").writeText(recipeJson.toString())
   scope.ensureActive();if(cancelled.get()) throw CancellationException()
   val final=File(base,id);check(temporary.renameTo(final));val atomic=AtomicFile(File(base,"latest"));val out=atomic.startWrite()
   try { out.write(id.toByteArray());atomic.finishWrite(out) } catch(e:Exception) { atomic.failWrite(out);throw e }
   return RestorationEdit(id,final,recipe,clipped)
  } finally { if(temporary.exists()) temporary.deleteRecursively() }
 }
}
