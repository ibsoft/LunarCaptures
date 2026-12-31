package io.lunarcaptures

import android.content.Context
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCharacteristics as C
import android.hardware.camera2.CameraManager
import android.media.MediaCodecList
import android.media.MediaRecorder
import android.util.Range

/** A capability candidate, not proof of a working simultaneous stream combination. */
data class CaptureMode(val cameraId:String,val width:Int,val height:Int,val fps:Int,val mime:String,
 val bitrate:Int,val fpsLower:Int,val fpsUpper:Int,val sensorOrientation:Int,val front:Boolean,val previewWidth:Int=width,val previewHeight:Int=height) {
 val orientation:Int get()=sensorOrientation
 fun rotation(displayDegrees:Int)=if(front) (sensorOrientation+displayDegrees)%360 else (sensorOrientation-displayDegrees+360)%360
 val label:String get()="$cameraId · ${width}×$height · $fps fps · ${if(mime=="video/hevc") "HEVC" else "H.264"}"
}
object CaptureCapabilities {
 fun enumerate(context:Context):List<CaptureMode> {
  val manager=context.getSystemService(CameraManager::class.java)
  val encoders=MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder }
  return manager.cameraIdList.flatMap { id ->
   runCatching {
    val c=manager.getCameraCharacteristics(id)
    val map=c.get(C.SCALER_STREAM_CONFIGURATION_MAP) ?: return@runCatching emptyList()
    val ranges=c.get(C.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES).orEmpty()
    map.getOutputSizes(MediaRecorder::class.java).orEmpty().filter { it.width<=3840 && it.height<=2160 && it.width>=320 && it.height>=240 }.flatMap { size ->
     listOf(15,24,25,30,50,60).flatMap { fps ->
      val range=ranges.filter { it.contains(fps) && it.upper==fps }.minByOrNull { it.upper-it.lower } ?: return@flatMap emptyList()
      val minDuration=map.getOutputMinFrameDuration(MediaRecorder::class.java,size)
      if(minDuration>0 && minDuration>1_000_000_000L/fps+1000) return@flatMap emptyList()
      listOf("video/avc","video/hevc").mapNotNull { mime ->
       val caps=encoders.asSequence().filter { it.supportedTypes.contains(mime) }.mapNotNull { runCatching { it.getCapabilitiesForType(mime).videoCapabilities }.getOrNull() }
        .firstOrNull { it.areSizeAndRateSupported(size.width,size.height,fps.toDouble()) } ?: return@mapNotNull null
       val bitrate=caps.bitrateRange.clamp((size.width.toLong()*size.height*fps/5).coerceIn(1_000_000,100_000_000).toInt())
       val preview=map.getOutputSizes(SurfaceTexture::class.java).orEmpty().filter { it.width<=1920 && it.height<=1080 }
        .minByOrNull { kotlin.math.abs(it.width.toDouble()/it.height-size.width.toDouble()/size.height)*10000+kotlin.math.abs(it.width-1280) } ?: return@mapNotNull null
       CaptureMode(id,size.width,size.height,fps,mime,bitrate,range.lower,range.upper,c.get(C.SENSOR_ORIENTATION) ?: 0,c.get(C.LENS_FACING)==C.LENS_FACING_FRONT,preview.width,preview.height)
      }
     }
    }
   }.getOrDefault(emptyList())
  }.distinct().sortedWith(compareBy<CaptureMode> { it.front }.thenBy { kotlin.math.abs(it.width-1280)+kotlin.math.abs(it.height-720) }.thenBy { kotlin.math.abs(it.fps-30) }.thenBy { it.mime })
 }
}
