package io.lunarcaptures

import android.app.ActivityManager
import android.content.Context
import android.util.AtomicFile
import kotlinx.coroutines.*
import org.json.*
import java.io.File
import java.security.MessageDigest
import java.util.UUID

data class StackResult(val runId:String,val width:Int,val height:Int,val used:Int,val rejected:Int,val selected:Int,val referenceIndex:Int,val radius:Int,val folder:File)
class StackStore(private val context:Context,private val analysisStore:AnalysisStore) {
 fun load(report:AnalysisReport):StackResult? {
  val base=File(analysisStore.runDirectory(report),"stacks");val pointer=File(base,"latest")
  val id=readAtomicText(pointer,40)?.trim() ?: return null
  require(UUID.fromString(id).toString()==id)
  val folder=File(base,id);val metadata=File(folder,"stack.json");require(metadata.length() in 1..8_388_608)
  val json=JSONObject(metadata.readText())
  require(json.getInt("version")==1 && json.getString("analysisRun")==report.runId)
  val w=json.getInt("width");val h=json.getInt("height");val used=json.getInt("used");require(w in 1..3840 && h in 1..2160 && used in 2..20000)
  require(File(folder,"master.fits").length()==2880L+((w.toLong()*h*4+2879)/2880)*2880)
  return StackResult(id,w,h,used,json.getInt("rejected"),json.getInt("selected"),json.getInt("referenceIndex"),json.getInt("radius"),folder)
 }
 suspend fun stack(clip:Clip,source:File,report:AnalysisReport,selection:FrameSelection,requestedRadius:Int,progress:(Int,Float)->Unit):StackResult {
  val current=currentCoroutineContext();val selected=selection.indices(report);require(selected.size>=2) { "select_two_frames" }
  require(report.clipId==clip.id && requestedRadius in listOf(8,16,32,64))
  val memory=ActivityManager.MemoryInfo();context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
  val estimate=report.width.toLong()*report.height*32+128L*1024*1024
  require(!memory.lowMemory && memory.availMem>estimate*2) { "native_memory_budget" }
  val base=File(analysisStore.runDirectory(report),"stacks").apply { mkdirs() }
  require(base.usableSpace>report.width.toLong()*report.height*5+64L*1024*1024) { "storage_budget" }
  val run=UUID.randomUUID().toString();val folder=File(base,"$run.partial").apply { check(mkdir()) }
  var handle=0L
  try {
   val digest=MessageDigest.getInstance("SHA-256")
   source.inputStream().use { input -> val buffer=ByteArray(65536);while(true) { current.ensureActive();val n=input.read(buffer);if(n<0) break;digest.update(buffer,0,n) } }
   require(digest.digest().joinToString("") { "%02x".format(it) }==report.sourceSha256) { "source_changed" }
   val reference=report.scores.filter { it.index in selected }.maxWith(compareBy<FrameScore> { it.laplacian }.thenBy { -it.index })
   val frame=FrameDecoder().extract(source,reference.index)
   require(frame.width==report.width && frame.height==report.height && frame.colorRange==report.colorRange)
   val radius=minOf(requestedRadius,(minOf(frame.width,frame.height)-8)/4)
   require(radius>=1)
   handle=NativeStack.create(frame.pixels,frame.width,frame.height,radius)
   val alignments=JSONArray().put(JSONArray(listOf(reference.index,reference.timestampUs,0.0,0.0,1.0,0)))
   var visited=1
   val decoded=FrameDecoder().decode(source) { value ->
    current.ensureActive()
    require(value.width==report.width && value.height==report.height && value.colorRange==report.colorRange)
    if(value.index in selected && value.index!=reference.index) {
     val a=NativeStack.add(handle,value.pixels)
     require(a.size==4 && a.all(Double::isFinite))
     alignments.put(JSONArray(listOf(value.index,value.timestampUs,a[0],a[1],a[2],a[3].toInt())));visited++
     progress(visited,visited.toFloat()/selected.size)
    }
   }
   require(decoded==report.scores.size && visited==selected.size) { "source_frame_count_changed" }
   current.ensureActive()
   val info=NativeStack.info(handle);val master=NativeStack.master(handle)
   val w=info[2];val h=info[3]
   File(folder,"master.fits").outputStream().buffered(65536).use { FitsImage.write(it,w,h,master,info[4],clip.rotation,report.sourceSha256) }
   val display=ByteArray(master.size) { master[it].toInt().coerceIn(0,255).toByte() }
   analysisStore.writePreview(File(folder,"preview.png"),display,w,h,clip.rotation)
   val json=JSONObject().put("version",1).put("analysisRun",report.runId).put("sourceSha256",report.sourceSha256)
    .put("method","global-ncc-quadratic-translation-bilinear-double-mean-v1").put("width",w).put("height",h)
    .put("cropLeft",info[0]).put("cropTop",info[1]).put("rotation",clip.rotation).put("used",info[4]).put("rejected",info[5])
    .put("selected",selected.size).put("selectedIndices",JSONArray(selected.sorted())).put("referenceIndex",reference.index).put("radius",radius)
    .put("createdUtcMillis",System.currentTimeMillis()).put("alignments",alignments).put("dataKind","derived_unsharpened_video_luminance_not_sensor_raw")
   File(folder,"stack.json").writeText(json.toString())
   current.ensureActive()
   val final=File(base,run);check(folder.renameTo(final))
   val atomic=AtomicFile(File(base,"latest"));val out=atomic.startWrite()
   try { out.write(run.toByteArray());atomic.finishWrite(out) } catch(e:Exception) { atomic.failWrite(out);throw e }
   return StackResult(run,w,h,info[4],info[5],selected.size,reference.index,radius,final)
  } finally { if(handle!=0L) NativeStack.close(handle);if(folder.exists()) folder.deleteRecursively() }
 }
}
