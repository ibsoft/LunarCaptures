package io.lunarcaptures

import android.graphics.ImageFormat
import android.graphics.Rect
import android.media.*
import android.os.SystemClock
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.nio.ByteBuffer

internal object LumaCopy {
 fun copy(buffer:ByteBuffer,rowStride:Int,pixelStride:Int,crop:Rect,out:ByteArray) {
  require(crop.left>=0 && crop.top>=0 && crop.width()>=3 && crop.height()>=3 && crop.width().toLong()*crop.height()==out.size.toLong())
  require(rowStride>0 && pixelStride>0 && (crop.right-1L)*pixelStride<rowStride)
  val base=buffer.position()
  val last=base+(crop.bottom-1L)*rowStride+(crop.right-1L)*pixelStride
  require(last<buffer.limit())
  var to=0
  for(y in crop.top until crop.bottom) {
   val offset=base+y*rowStride+crop.left*pixelStride
   if(pixelStride==1) buffer.duplicate().apply { position(offset);get(out,to,crop.width()) }
   else for(x in 0 until crop.width()) out[to+x]=buffer.get(offset+x*pixelStride)
   to+=crop.width()
  }
 }
}
data class DecodeFrame(val index:Int,val timestampUs:Long,val width:Int,val height:Int,val colorRange:Int,val pixels:ByteArray)
/** pixels is a reused scratch buffer: callbacks must consume it synchronously. */
class FrameDecoder {
 private class ReachedFrame:RuntimeException()
 suspend fun extract(file:File,index:Int):DecodeFrame {
  require(index in 0 until 20000)
  var result:DecodeFrame?=null
  try { decode(file) { frame -> if(frame.index==index) { result=frame.copy(pixels=frame.pixels.copyOf());throw ReachedFrame() } } }
  catch(_:ReachedFrame) { }
  return result ?: error("frame_not_found")
 }

 suspend fun decode(file:File,onFrame:suspend (DecodeFrame)->Unit):Int {
  require(file.length() in 1..1_073_741_824L)
  val context=currentCoroutineContext()
  val extractor=MediaExtractor();var codec:MediaCodec?=null;var started=false
  try {
   extractor.setDataSource(file.absolutePath)
   val track=(0 until extractor.trackCount).firstOrNull { extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/")==true } ?: error("missing_video")
   val format=extractor.getTrackFormat(track)
   validate(format)
   extractor.selectTrack(track)
   format.setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
   val decoder=MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!);codec=decoder
   decoder.configure(format,null,null,0);decoder.start();started=true
   var inputDone=false;var outputDone=false;var count=0;var lastProgress=SystemClock.elapsedRealtime()
   var pixels=ByteArray(0);var lastWidth=0;var lastHeight=0;var lastPts=-1L
   val info=MediaCodec.BufferInfo()
   while(!outputDone) {
    context.ensureActive()
    require(SystemClock.elapsedRealtime()-lastProgress<15000) { "decoder_timeout" }
    if(!inputDone) {
     val input=decoder.dequeueInputBuffer(10000)
     if(input>=0) {
      val buffer=decoder.getInputBuffer(input) ?: error("missing_input_buffer")
      val size=extractor.readSampleData(buffer,0)
      if(size<0) { decoder.queueInputBuffer(input,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputDone=true }
      else {
       require(extractor.sampleTime in 0..3_600_000_000L)
       decoder.queueInputBuffer(input,0,size,extractor.sampleTime,0);extractor.advance()
      }
     }
    }
    val output=decoder.dequeueOutputBuffer(info,10000)
    if(output>=0) {
     try {
      if(info.size>0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG==0) {
       val image=decoder.getOutputImage(output) ?: error("decoder_has_no_luminance_image")
       try {
        require(image.format==ImageFormat.YUV_420_888) { "unsupported_bit_depth" }
        val crop=image.cropRect
        require(crop.width() in 3..3840 && crop.height() in 3..2160)
        require(count==0 || (lastWidth==crop.width() && lastHeight==crop.height())) { "changing_dimensions" }
        require(info.presentationTimeUs>=lastPts && info.presentationTimeUs in 0..3_600_000_000L)
        lastPts=info.presentationTimeUs;lastWidth=crop.width();lastHeight=crop.height()
        require(count<20000) { "frame_limit" }
        if(pixels.size!=crop.width()*crop.height()) pixels=ByteArray(crop.width()*crop.height())
        val plane=image.planes[0];LumaCopy.copy(plane.buffer,plane.rowStride,plane.pixelStride,crop,pixels)
        val outputFormat=decoder.getOutputFormat(output)
        val range=if(outputFormat.containsKey(MediaFormat.KEY_COLOR_RANGE)) outputFormat.getInteger(MediaFormat.KEY_COLOR_RANGE) else 0
        onFrame(DecodeFrame(count,info.presentationTimeUs,crop.width(),crop.height(),range,pixels));count++
       } finally { image.close() }
       lastProgress=SystemClock.elapsedRealtime()
      }
      if(info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM!=0) outputDone=true
     } finally { decoder.releaseOutputBuffer(output,false) }
    } else if(output==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) validate(decoder.outputFormat)
   }
   require(count>0) { "no_decoded_frames" }
   return count
  } finally {
   if(started) runCatching { codec?.stop() }
   codec?.release();extractor.release()
  }
 }
 private fun validate(f:MediaFormat) {
  val w=f.getInteger(MediaFormat.KEY_WIDTH);val h=f.getInteger(MediaFormat.KEY_HEIGHT)
  require(w in 3..3840 && h in 3..2160) { "unsupported_dimensions" }
  require(w.toLong()*h*20+32*1024*1024<Runtime.getRuntime().maxMemory()/2) { "memory_budget" }
  if(f.containsKey(MediaFormat.KEY_COLOR_TRANSFER)) require(f.getInteger(MediaFormat.KEY_COLOR_TRANSFER) !in listOf(MediaFormat.COLOR_TRANSFER_ST2084,MediaFormat.COLOR_TRANSFER_HLG)) { "hdr_not_supported" }
  if(f.containsKey("bit-depth")) require(f.getInteger("bit-depth")<=8) { "unsupported_bit_depth" }
  if(f.containsKey(MediaFormat.KEY_PROFILE)) {
   val profile=f.getInteger(MediaFormat.KEY_PROFILE)
   when(f.getString(MediaFormat.KEY_MIME)) {
    "video/hevc" -> require(profile==MediaCodecInfo.CodecProfileLevel.HEVCProfileMain) { "unsupported_profile" }
    "video/avc" -> require(profile in listOf(1,2,4,8,65536,524288)) { "unsupported_profile" }
   }
  }
 }
}
