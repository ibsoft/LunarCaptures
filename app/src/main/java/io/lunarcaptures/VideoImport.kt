package io.lunarcaptures

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.InputStream
import java.io.OutputStream

internal suspend fun copyBounded(input:InputStream,output:OutputStream,limit:Long,progress:(Long)->Unit):Long {
 require(limit>0)
 val context=currentCoroutineContext();val buffer=ByteArray(65536);var total=0L
 while(true) {
  context.ensureActive()
  val n=input.read(buffer);if(n<0) break;if(n==0) continue
  require(total<=limit-n) { "import_size_limit" }
  output.write(buffer,0,n);total+=n;progress(total)
 }
 require(total>0) { "empty_import" };return total
}
suspend fun CaptureLibrary.importVideo(resolver:ContentResolver,uri:Uri,progress:(Long)->Unit):Clip {
 require(uri.scheme=="content") { "unsupported_uri" }
 val file=newFile();var complete=false
 try {
  resolver.openInputStream(uri)?.use { input -> file.outputStream().use { out ->
   copyBounded(input,out,minOf(1_073_741_824L,(directory.usableSpace-64L*1024*1024).coerceAtLeast(0)),progress)
  } } ?: error("unreadable_import")
  val info=VideoInspector.inspect(file)
  require(info.width in 3..3840 && info.height in 3..2160 && info.frames<=20000) { "unsupported_video_size" }
  val clip=save(file,CaptureMode("imported",info.width,info.height,0,info.codec,0,0,0,0,false),null)
  complete=true;return clip
 } finally {
  // Only this operation's disposable copy may be removed; the SAF source is never altered.
  if(!complete) file.delete()
  releasePending(file)
 }
}
