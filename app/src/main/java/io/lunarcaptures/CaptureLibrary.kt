package io.lunarcaptures

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import androidx.room.*
import java.io.File
import java.util.UUID
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

@Entity(tableName="clip",indices=[Index("projectId")],foreignKeys=[ForeignKey(entity=Project::class,parentColumns=["id"],childColumns=["projectId"],onDelete=ForeignKey.RESTRICT)])
data class Clip(@PrimaryKey val id:String,val fileName:String,val created:Long,val durationUs:Long,
 val width:Int,val height:Int,val rotation:Int,val codec:String,val requestedFps:Int,val frames:Long,
 val bytes:Long,val cameraId:String,val projectId:Long?)
@Dao interface ClipDao {
 @Query("SELECT * FROM clip ORDER BY created DESC") fun observe():Flow<List<Clip>>
 @Query("SELECT * FROM clip WHERE id=:id") suspend fun find(id:String):Clip?
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(clip:Clip)
 @Query("DELETE FROM clip WHERE id=:id") suspend fun delete(id:String)
 @Query("UPDATE clip SET projectId=NULL WHERE projectId=:id") suspend fun detachSession(id:Long)
}
data class VideoInspection(val width:Int,val height:Int,val durationUs:Long,val rotation:Int,val codec:String,val frames:Long)
object VideoInspector {
 fun inspect(file:File):VideoInspection {
  require(file.length() in 1..1_073_741_824L) { "invalid_file_size" }
  val extractor=MediaExtractor()
  try {
   extractor.setDataSource(file.absolutePath)
   val track=(0 until extractor.trackCount).firstOrNull { extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/")==true } ?: error("missing_video")
   val format=extractor.getTrackFormat(track)
   val width=format.getInteger(MediaFormat.KEY_WIDTH);val height=format.getInteger(MediaFormat.KEY_HEIGHT)
   val duration=format.getLong(MediaFormat.KEY_DURATION)
   require(width in 1..8192 && height in 1..8192 && duration in 1..3_600_000_000L)
   extractor.selectTrack(track)
   var count=0L;var previous=-1L
   while(extractor.sampleTime>=0) {
    // Presentation timestamps need not be monotonic when the codec uses B frames.
    require(extractor.sampleTime<=3_600_000_000L)
    previous=maxOf(previous,extractor.sampleTime);count++
    require(count<=500_000)
    if(!extractor.advance()) break
   }
   require(count>0 && previous>=0)
   val retriever=MediaMetadataRetriever()
   val rotation=try { retriever.setDataSource(file.absolutePath);retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0 } finally { retriever.release() }
   return VideoInspection(width,height,duration,rotation,format.getString(MediaFormat.KEY_MIME)!!,count)
  } finally { extractor.release() }
 }
}
class CaptureLibrary(context:Context) {
 companion object { private val pending=java.util.concurrent.ConcurrentHashMap.newKeySet<String>() }
 internal fun releasePending(file:File) { pending.remove(file.absolutePath) }

 private val db=ProjectDatabase.get(context)
 private val analysis=File(context.filesDir,"analysis")
 val directory=File(context.filesDir,"captures").apply { mkdirs() }
 val clips=db.clips().observe()
 fun newFile():File=File(directory,"${UUID.randomUUID()}.mp4").also { pending.add(it.absolutePath) }
 fun resolve(clip:Clip):File {
  require(clip.fileName=="${clip.id}.mp4" && runCatching { UUID.fromString(clip.id) }.isSuccess)
  return File(directory,clip.fileName).also { require(it.canonicalFile.parentFile==directory.canonicalFile) }
 }
 suspend fun recover(files:List<File>):Int {
  cleanupDeleted()
  var unresolved=0
  for(file in files) {
   if(pending.contains(file.absolutePath)) continue
   if(!file.name.matches(Regex("[0-9a-f-]{36}\\.mp4"))) continue
   if(db.deletions().contains(file.nameWithoutExtension)>0 || db.clips().find(file.nameWithoutExtension)!=null) continue
   try {
    val info=VideoInspector.inspect(file)
    val recipe=File(file.absolutePath+".json").takeIf { it.length() in 1..65536 }?.let { runCatching { JSONObject(it.readText()) }.getOrNull() }
    val project=recipe?.optLong("projectId",-1)?.takeIf { it>0 && db.projects().find(it)!=null }
    db.withTransaction { if(db.deletions().contains(file.nameWithoutExtension)==0) db.clips().insert(Clip(file.nameWithoutExtension,file.name,recipe?.optLong("createdUtcMillis",file.lastModified()) ?: file.lastModified(),
     info.durationUs,info.width,info.height,info.rotation,info.codec,recipe?.optInt("requestedFps",0) ?: 0,info.frames,file.length(),recipe?.optString("cameraId","") ?: "",project?.takeIf { db.projects().find(it)!=null })) }
   } catch(e:CancellationException) { throw e }
     catch(_:Exception) { unresolved++ }
  }
  return unresolved
 }
 suspend fun save(file:File,mode:CaptureMode,projectId:Long?):Clip {
  try {
  require(file.canonicalFile.parentFile==directory.canonicalFile)
  val info=VideoInspector.inspect(file)
  val clip=Clip(file.nameWithoutExtension,file.name,System.currentTimeMillis(),info.durationUs,info.width,info.height,
    info.rotation,info.codec,mode.fps,info.frames,file.length(),mode.cameraId,projectId)
  return db.withTransaction { clip.copy(projectId=projectId?.takeIf { db.projects().find(it)!=null }).also { db.clips().insert(it) } }
  } finally { releasePending(file) }
 }
 /** Commit a durable tombstone before removing files, so recovery cannot resurrect deletions. */
 suspend fun delete(clip:Clip) {
  val file=resolve(clip);require(!pending.contains(file.absolutePath))
  db.withTransaction {
   db.deletions().insert(DeletedClip(clip.id,System.currentTimeMillis()))
   db.clips().delete(clip.id)
  }
  cleanupDeleted()
 }
 suspend fun cleanupDeleted() {
  for(row in db.deletions().all()) {
   require(UUID.fromString(row.id).toString()==row.id)
   val video=File(directory,"${row.id}.mp4")
   val recipe=File(directory,"${row.id}.mp4.json")
   val results=File(analysis,row.id)
   require(video.canonicalFile.parentFile==directory.canonicalFile && results.canonicalFile.parentFile==analysis.canonicalFile)
   if(video.exists()) check(video.delete()) { "delete_video" }
   if(recipe.exists()) check(recipe.delete()) { "delete_recipe" }
   if(results.exists()) check(results.deleteRecursively()) { "delete_results" }
  }
 }

}
