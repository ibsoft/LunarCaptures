package io.lunarcaptures

import android.graphics.Bitmap
import android.media.MediaFormat
import android.util.AtomicFile
import kotlinx.coroutines.*
import org.json.*
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import kotlin.math.*

data class FrameScore(val index:Int,val timestampUs:Long,val laplacian:Double,val tenengrad:Double,val mean:Double,val deviation:Double,val brightFraction:Double)
data class AnalysisReport(val clipId:String,val runId:String,val width:Int,val height:Int,val rotation:Int,val colorRange:Int,
 val sourceSha256:String,val created:Long,val scores:List<FrameScore>,val bestIndex:Int,val histogram:List<Long>) {
 fun selected(percent:Int):List<FrameScore> {
  require(percent in 1..100)
  return scores.sortedWith(compareByDescending<FrameScore> { it.laplacian }.thenBy { it.index }).take(ceil(scores.size*percent/100.0).toInt().coerceAtLeast(1))
 }
}
class AnalysisStore(private val directory:File) {
 init { directory.mkdirs() }
 private fun parent(id:String):File { require(UUID.fromString(id).toString()==id);return File(directory,id).apply { mkdirs() } }
 fun runDirectory(report:AnalysisReport)=File(parent(report.clipId),report.runId).also { require(UUID.fromString(report.runId).toString()==report.runId) }
 fun load(id:String):AnalysisReport? {
  val p=parent(id);val pointer=File(p,"latest")
  val run=readAtomicText(pointer,40)?.trim() ?: return null
  require(UUID.fromString(run).toString()==run)
  val file=File(File(p,run),"report.json");require(file.length() in 1..8_388_608)
  val json=JSONObject(file.readText());require(json.getInt("version")==1 && json.getString("clipId")==id)
  val rows=json.getJSONArray("frames");require(rows.length() in 1..20000)
  val scores=(0 until rows.length()).map { i ->
   val a=rows.getJSONArray(i);require(a.length()==7 && a.getInt(0)==i)
   FrameScore(i,a.getLong(1),a.getDouble(2),a.getDouble(3),a.getDouble(4),a.getDouble(5),a.getDouble(6)).also {
    require(it.timestampUs in 0..3_600_000_000L && listOf(it.laplacian,it.tenengrad,it.mean,it.deviation,it.brightFraction).all { v -> v.isFinite() && v>=0 })
   }
  }
  val width=json.getInt("width");val height=json.getInt("height");require(width in 3..3840 && height in 3..2160)
  val histogram=json.getJSONArray("histogram");require(histogram.length()==256)
  return AnalysisReport(id,run,width,height,json.getInt("rotation"),json.getInt("colorRange"),json.getString("sourceSha256"),json.getLong("created"),scores,json.getInt("bestIndex"),(0 until 256).map { histogram.getLong(it) }).also {
   require(it.bestIndex in scores.indices && File(runDirectory(it),"reference.y8").length()==width.toLong()*height)
  }
 }
 suspend fun analyze(clip:Clip,source:File,progress:(Int,Float)->Unit):AnalysisReport {
  val context=currentCoroutineContext()
  val run=UUID.randomUUID().toString();val folder=File(parent(clip.id),"$run.partial").apply { check(mkdir()) }
  try {
   val digest=MessageDigest.getInstance("SHA-256")
   source.inputStream().use { stream ->
    val chunk=ByteArray(65536)
    while(true) { context.ensureActive();val size=stream.read(chunk);if(size<0) break;digest.update(chunk,0,size) }
   }
   val hash=digest.digest().joinToString("") { "%02x".format(it) }
   val rows=ArrayList<FrameScore>();var best:ByteArray?=null;var bestQ=-1.0;var bestIndex=0
   var w=0;var h=0;var range=0;var histogram=emptyList<Long>();var lastProgress=0L
   FrameDecoder().decode(source) { frame ->
    context.ensureActive()
    if(rows.isNotEmpty()) require(range==frame.colorRange) { "changing_color_range" }
    w=frame.width;h=frame.height;range=frame.colorRange
    val q=NativeQuality.measure(frame.pixels,w,h,if(range==MediaFormat.COLOR_RANGE_LIMITED) 235 else 255)
    require(q.size==261 && q.all { it.isFinite() && it>=0 })
    rows.add(FrameScore(frame.index,frame.timestampUs,q[0],q[1],q[2],q[3],q[4]))
    if(q[0]>bestQ) { best=frame.pixels.copyOf();bestQ=q[0];bestIndex=frame.index;histogram=q.drop(5).map { it.toLong() } }
    val now=android.os.SystemClock.elapsedRealtime()
    if(now-lastProgress>100) { progress(rows.size,(frame.timestampUs.toDouble()/clip.durationUs.coerceAtLeast(1)).toFloat().coerceIn(0f,1f));lastProgress=now }
   }
   context.ensureActive()
   val report=AnalysisReport(clip.id,run,w,h,clip.rotation,range,hash,System.currentTimeMillis(),rows,bestIndex,histogram)
   File(folder,"reference.y8").writeBytes(requireNotNull(best))
   writePreview(File(folder,"preview.png"),best!!,w,h,clip.rotation)
   val frames=JSONArray();rows.forEach { frames.put(JSONArray(listOf(it.index,it.timestampUs,it.laplacian,it.tenengrad,it.mean,it.deviation,it.brightFraction))) }
   val json=JSONObject().put("version",1).put("clipId",clip.id).put("created",report.created).put("sourceSha256",hash)
    .put("width",w).put("height",h).put("rotation",clip.rotation).put("colorRange",range).put("bestIndex",bestIndex)
    .put("algorithm","luma8-four-neighbor-laplacian-population-variance-sobel3-unscaled-v1")
    .put("dataKind","decoded_compressed_video_luma_not_sensor_raw").put("frames",frames).put("histogram",JSONArray(histogram))
   File(folder,"report.json").writeText(json.toString())
   context.ensureActive()
   val final=File(parent(clip.id),run);check(folder.renameTo(final))
   val atomic=AtomicFile(File(parent(clip.id),"latest"));val out=atomic.startWrite()
   try { out.write(run.toByteArray());atomic.finishWrite(out) } catch(e:Exception) { atomic.failWrite(out);throw e }
   progress(rows.size,1f);return report
  } finally { if(folder.exists()) folder.deleteRecursively() }
 }
 internal fun writePreview(file:File,pixels:ByteArray,w:Int,h:Int,rotation:Int) {
  val scale=min(1.0,512.0/max(w,h));val tw=max(1,(w*scale).toInt());val th=max(1,(h*scale).toInt())
  val rgb=IntArray(tw*th) { i -> val v=pixels[(i/tw*h/th)*w+(i%tw*w/tw)].toInt() and 255;0xff000000.toInt() or (v shl 16) or (v shl 8) or v }
  val bitmap=Bitmap.createBitmap(rgb,tw,th,Bitmap.Config.ARGB_8888)
  val rotated=Bitmap.createBitmap(bitmap,0,0,tw,th,android.graphics.Matrix().apply { postRotate(rotation.toFloat()) },true)
  try { file.outputStream().use { check(rotated.compress(Bitmap.CompressFormat.PNG,100,it)) } }
  finally { if(rotated!==bitmap) rotated.recycle();bitmap.recycle() }
 }
}
