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

data class WaveletRecipe(val gains:List<Float> = List(6) { 1f },val thresholds:List<Float> = List(6) { 0f }) {
 fun validate() { require(gains.size==6 && thresholds.size==6 && gains.all { it.isFinite() && it in 0f..3f } && thresholds.all { it.isFinite() && it in 0f..12f }) }
}
data class WaveletEdit(val id:String,val folder:File,val recipe:WaveletRecipe,val clippedFraction:Double)
internal fun reducedImage(image:FloatImage,edge:Int):FloatImage {
 val scale=min(1.0,edge.toDouble()/max(image.width,image.height));val w=max(3,(image.width*scale).toInt());val h=max(3,(image.height*scale).toInt())
 if(w==image.width && h==image.height) return image
 val data=FloatArray(w*h)
 for(y in 0 until h) for(x in 0 until w) {
  val x0=x*image.width/w;val x1=max(x0+1,(x+1)*image.width/w);val y0=y*image.height/h;val y1=max(y0+1,(y+1)*image.height/h)
  var sum=0.0;for(yy in y0 until y1) for(xx in x0 until x1) sum+=image.pixels[yy*image.width+xx]
  data[y*w+x]=(sum/((x1-x0)*(y1-y0))).toFloat()
 }
 return image.copy(width=w,height=h,pixels=data)
}
internal fun displayBitmap(image:FloatImage):Bitmap {
 val small=reducedImage(image,512);val rgb=IntArray(small.pixels.size) { i -> val v=small.pixels[i].roundToInt().coerceIn(0,255);0xff000000.toInt() or (v shl 16) or (v shl 8) or v }
 val base=Bitmap.createBitmap(rgb,small.width,small.height,Bitmap.Config.ARGB_8888)
 val rotated=Bitmap.createBitmap(base,0,0,small.width,small.height,Matrix().apply { postRotate(image.rotation.toFloat()) },true)
 if(rotated!==base) base.recycle();return rotated
}
class WaveletStore(private val context:Context) {
 fun load(master:StackResult):WaveletEdit? {
  val base=File(master.folder,"edits");val id=readAtomicText(File(base,"latest"),40)?.trim() ?: return null
  require(UUID.fromString(id).toString()==id)
  val folder=File(base,id);val metadata=File(folder,"recipe.json");require(metadata.length() in 1..65536)
  val j=JSONObject(metadata.readText());require(j.getInt("version")==1 && j.getString("sourceMaster")==master.runId)
  fun values(key:String):List<Float> { val a=j.getJSONArray(key);require(a.length()==6);return (0..5).map { a.getDouble(it).toFloat() } }
  val recipe=WaveletRecipe(values("gains"),values("thresholds")).also { it.validate() }
  require(File(folder,"result.fits").isFile)
  return WaveletEdit(id,folder,recipe,j.getDouble("previewClippedFraction"))
 }
 suspend fun save(master:StackResult,source:FloatImage,recipe:WaveletRecipe,cancelled:AtomicBoolean):WaveletEdit {
  recipe.validate();require(source.width==master.width && source.height==master.height && source.used==master.used)
  val scope=currentCoroutineContext();scope.ensureActive()
  val memory=ActivityManager.MemoryInfo();context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
  require(!memory.lowMemory && memory.availMem>(source.pixels.size.toLong()*48+128L*1024*1024)*2) { "wavelet_memory_budget" }
  require(master.folder.usableSpace>source.pixels.size.toLong()*5+64L*1024*1024)
  val id=UUID.randomUUID().toString();val base=File(master.folder,"edits").apply { mkdirs() };val temporary=File(base,"$id.partial").apply { check(mkdir()) }
  try {
   val values=NativeWavelet.render(source.pixels,source.width,source.height,recipe.gains.toFloatArray(),recipe.thresholds.toFloatArray(),cancelled)
   scope.ensureActive();if(cancelled.get()) throw CancellationException()
   val clipped=values.count { it<0 || it>255 }.toDouble()/values.size
   File(temporary,"result.fits").outputStream().buffered(65536).use { FitsImage.write(it,source.width,source.height,values,source.used,source.rotation,source.sourceSha256,"WAVELET",recipe.gains,recipe.thresholds) }
   val bitmap=displayBitmap(source.copy(pixels=values))
   try { File(temporary,"preview.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) } } finally { bitmap.recycle() }
   val recipeJson=JSONObject().put("version",1).put("sourceMaster",master.runId).put("algorithm","six-scale-b3-atrous-reflect101-soft-threshold-mean-preserved-v1")
    .put("gains",JSONArray(recipe.gains)).put("thresholds",JSONArray(recipe.thresholds)).put("previewClippedFraction",clipped).put("createdUtcMillis",System.currentTimeMillis())
   File(temporary,"recipe.json").writeText(recipeJson.toString())
   scope.ensureActive();if(cancelled.get()) throw CancellationException()
   val final=File(base,id);check(temporary.renameTo(final));val atomic=AtomicFile(File(base,"latest"));val out=atomic.startWrite()
   try { out.write(id.toByteArray());atomic.finishWrite(out) } catch(e:Exception) { atomic.failWrite(out);throw e }
   return WaveletEdit(id,final,recipe,clipped)
  } finally { if(temporary.exists()) temporary.deleteRecursively() }
 }
}
