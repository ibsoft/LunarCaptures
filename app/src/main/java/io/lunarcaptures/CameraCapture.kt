package io.lunarcaptures

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.camera2.*
import android.hardware.camera2.params.OutputConfiguration
import android.hardware.camera2.params.SessionConfiguration
import android.media.MediaRecorder
import android.os.*
import android.util.Range
import android.view.Surface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executor

enum class CapturePhase { IDLE,OPENING,PREVIEW,STARTING,RECORDING,STOPPING,ERROR }
data class CaptureStatus(val phase:CapturePhase=CapturePhase.IDLE,val elapsedMs:Long=0,val error:String?=null,val lastClipId:String?=null)
data class SensorControls(val manual:Boolean=false,val iso:Int=100,val exposureNs:Long=10_000_000,val focus:Float?=null)

/** All device/recorder ownership and state transitions occur on a single application handler. */
class CameraCapture(private val context:Context,private val library:CaptureLibrary) {
 companion object {
  private val thread=HandlerThread("LunarCapture").apply { start() }
  private val handler=Handler(thread.looper)
 }
 private val mutable=MutableStateFlow(CaptureStatus())
 val status=mutable.asStateFlow()
 private var camera:CameraDevice?=null
 private var session:CameraCaptureSession?=null
 private var recorder:MediaRecorder?=null
 private var preview:Surface?=null
 private var recordSurface:Surface?=null
 private var mode:CaptureMode?=null
 private var file:File?=null
 private var projectId:Long?=null
 private var controls=SensorControls()
 private var generation=0L
 private var sessionGeneration=0L
 private var started=0L
 private var disposed=false
 private var duration=5
 private val manager=context.getSystemService(CameraManager::class.java)
 private fun publish(phase:CapturePhase,error:String?=null) { mutable.value=mutable.value.copy(phase=phase,error=error,elapsedMs=if(phase==CapturePhase.RECORDING) SystemClock.elapsedRealtime()-started else 0) }

 @SuppressLint("MissingPermission")
 fun attach(surface:Surface,selected:CaptureMode) { handler.post {
  if(disposed) { surface.release();return@post }
  closeOwned()
  preview=surface;mode=selected;controls=SensorControls();generation++
  val token=generation
  publish(CapturePhase.OPENING)
  try {
   manager.openCamera(selected.cameraId,object:CameraDevice.StateCallback() {
    override fun onOpened(device:CameraDevice) {
     if(token!=generation || disposed) { device.close();return }
     camera=device;configure(false,token)
    }
    override fun onDisconnected(device:CameraDevice) { device.close();if(token==generation) fail("camera_disconnected") }
    override fun onError(device:CameraDevice,error:Int) { device.close();if(token==generation) fail("camera_error") }
   },handler)
   handler.postDelayed({ if(token==generation && mutable.value.phase==CapturePhase.OPENING) fail("camera_timeout") },10000)
  } catch(e:Exception) { fail(if(e is SecurityException) "permission" else "camera_error") }
 } }
 fun detach(surface:Surface) { handler.post { if(preview===surface) closeOwned() else surface.release() } }
 fun release() { handler.post { disposed=true;closeOwned() } }
 fun updateControls(value:SensorControls) { handler.post {
  if(mutable.value.phase!=CapturePhase.PREVIEW) return@post
  controls=value
  try { repeatRequest(false) } catch(e:Exception) { fail("controls_rejected") }
 } }
 fun record(seconds:Int,displayDegrees:Int,selectedProject:Long?) { handler.post {
  if(mutable.value.phase!=CapturePhase.PREVIEW || seconds !in listOf(5,10,15,20,30,45,60)) return@post
  val current=mode ?: return@post
  val estimated=current.bitrate.toLong()*seconds/8+64L*1024*1024
  if(library.directory.usableSpace<estimated) { mutable.value=mutable.value.copy(error="storage");return@post }
  publish(CapturePhase.STARTING)
  duration=seconds;projectId=selectedProject
  file=library.newFile()
  try {
   @Suppress("DEPRECATION") val r=if(Build.VERSION.SDK_INT>=31) MediaRecorder(context) else MediaRecorder()
   recorder=r
   r.setVideoSource(MediaRecorder.VideoSource.SURFACE)
   r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
   r.setVideoEncoder(if(current.mime=="video/hevc") MediaRecorder.VideoEncoder.HEVC else MediaRecorder.VideoEncoder.H264)
   r.setVideoSize(current.width,current.height)
   r.setVideoFrameRate(current.fps)
   r.setVideoEncodingBitRate(current.bitrate)
   r.setOrientationHint(current.rotation(displayDegrees))
   r.setOutputFile(file!!.absolutePath)
   r.setMaxDuration(seconds*1000)
   r.setMaxFileSize(1_073_741_824L)
   r.setOnInfoListener { _,what,_ -> if(recorder===r && (what==MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED || what==MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED)) stop() }
   r.setOnErrorListener { _,_,_ -> handler.post { if(recorder===r) fail("recorder_error") } }
   writeRecipe(file!!,current,displayDegrees,selectedProject)
   r.prepare();recordSurface=r.surface
   configure(true,generation)
  } catch(e:Exception) { fail("recording_rejected") }
 } }
 fun stop() { handler.post {
  if(mutable.value.phase==CapturePhase.RECORDING) {
   finishRecording()
   if(camera!=null && preview?.isValid==true) configure(false,generation)
  }
 } }
 private fun configure(recording:Boolean,token:Long) {
  val sessionToken=++sessionGeneration
  val device=camera ?: return
  val previewSurface=preview ?: return
  try {
   session?.close();session=null
   val outputs=mutableListOf(OutputConfiguration(previewSurface))
   if(recording) outputs.add(OutputConfiguration(requireNotNull(recordSurface)))
   val config=SessionConfiguration(SessionConfiguration.SESSION_REGULAR,outputs,Executor { handler.post(it) },object:CameraCaptureSession.StateCallback() {
    override fun onConfigured(value:CameraCaptureSession) {
     if(token!=generation || sessionToken!=sessionGeneration || device!==camera || disposed) { value.close();return }
     session=value
     try {
      repeatRequest(recording)
      if(recording) {
       recorder!!.start();started=SystemClock.elapsedRealtime();publish(CapturePhase.RECORDING)
       tick(token,started)
      } else publish(CapturePhase.PREVIEW,mutable.value.error)
     } catch(e:Exception) { fail("stream_rejected") }
    }
    override fun onConfigureFailed(value:CameraCaptureSession) { value.close();if(token==generation && sessionToken==sessionGeneration) fail("stream_rejected") }
   })
   // This query is optional on some implementations; actual session creation remains decisive.
   val supported=try { device.isSessionConfigurationSupported(config) } catch(_:UnsupportedOperationException) { true }
   if(!supported) { fail("stream_rejected");return }
   device.createCaptureSession(config)
   handler.postDelayed({ if(token==generation && sessionToken==sessionGeneration && mutable.value.phase in listOf(CapturePhase.OPENING,CapturePhase.STARTING)) fail("camera_timeout") },10000)
  } catch(e:Exception) { fail("stream_rejected") }
 }
 private fun repeatRequest(recording:Boolean) {
  val current=mode ?: return
  val device=camera ?: return
  val request=device.createCaptureRequest(if(recording) CameraDevice.TEMPLATE_RECORD else CameraDevice.TEMPLATE_PREVIEW)
  request.addTarget(requireNotNull(preview))
  if(recording) request.addTarget(requireNotNull(recordSurface))
  request.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,Range(current.fpsLower,current.fpsUpper))
  val c=manager.getCameraCharacteristics(current.cameraId)
  val caps=(c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf())
  if(controls.manual) {
   require(caps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR))
   val iso=c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE) ?: error("missing_iso")
   val exposure=c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE) ?: error("missing_exposure")
   val frame=1_000_000_000L/current.fps
   require(iso.contains(controls.iso) && exposure.contains(controls.exposureNs) && controls.exposureNs<=frame)
   request.set(CaptureRequest.CONTROL_AE_MODE,CaptureRequest.CONTROL_AE_MODE_OFF)
   request.set(CaptureRequest.SENSOR_SENSITIVITY,controls.iso)
   request.set(CaptureRequest.SENSOR_EXPOSURE_TIME,controls.exposureNs)
   request.set(CaptureRequest.SENSOR_FRAME_DURATION,frame)
  }
  val focusModes=(c.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES) ?: intArrayOf())
  if(controls.focus!=null) {
   val max=c.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE) ?: 0f
   require(max>0 && controls.focus!!.isFinite() && controls.focus!! in 0f..max && focusModes.contains(CaptureRequest.CONTROL_AF_MODE_OFF))
   request.set(CaptureRequest.CONTROL_AF_MODE,CaptureRequest.CONTROL_AF_MODE_OFF)
   request.set(CaptureRequest.LENS_FOCUS_DISTANCE,controls.focus)
  } else if(focusModes.contains(CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO)) request.set(CaptureRequest.CONTROL_AF_MODE,CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO)
  session?.setRepeatingRequest(request.build(),null,handler)
 }
 private fun tick(token:Long,recordingStart:Long) {
  handler.postDelayed({
   if(token==generation && started==recordingStart && mutable.value.phase==CapturePhase.RECORDING) {
    val elapsed=SystemClock.elapsedRealtime()-started
    mutable.value=mutable.value.copy(elapsedMs=elapsed)
    if(elapsed>=duration*1000L) stop() else tick(token,recordingStart)
   }
  },200)
 }
 private fun finishRecording() {
  val wasRecording=mutable.value.phase==CapturePhase.RECORDING
  publish(CapturePhase.STOPPING)
  var validStop=wasRecording
  try { session?.stopRepeating() } catch(_:Exception) { }
  if(wasRecording) try { recorder?.stop() } catch(_:RuntimeException) { validStop=false }
  try { recorder?.reset() } catch(_:Exception) { }
  try { recorder?.release() } catch(_:Exception) { }
  recorder=null;recordSurface?.release();recordSurface=null
  val saved=file;file=null
  if(saved!=null) {
   try {
    // Validate even when stop reports an error; never discard a playable recording.
    val clip=runBlocking { library.save(saved,requireNotNull(mode),projectId) }
    mutable.value=mutable.value.copy(lastClipId=clip.id,error=if(validStop) null else "interrupted_saved")
   } catch(_:Exception) {
    // Retain nonempty recordings for recovery instead of deleting possible user data.
    if(saved.length()==0L) { saved.delete();File(saved.absolutePath+".json").delete() }
    mutable.value=mutable.value.copy(error="incomplete_recording")
   } finally { library.releasePending(saved) }
  }
 }
 private fun closeOwned() {
  generation++;sessionGeneration++
  if(recorder!=null) finishRecording()
  try { session?.close() } catch(_:Exception) { };session=null
  try { camera?.close() } catch(_:Exception) { };camera=null
  preview?.release();preview=null
  publish(CapturePhase.IDLE,mutable.value.error)
 }
 private fun fail(code:String) { closeOwned();publish(CapturePhase.ERROR,code) }
 private fun writeRecipe(file:File,m:CaptureMode,display:Int,project:Long?) {
  val json=JSONObject().put("format","lunarcaptures.acquisition.v1").put("createdUtcMillis",System.currentTimeMillis())
   .put("cameraId",m.cameraId).put("width",m.width).put("height",m.height).put("requestedFps",m.fps)
   .put("codec",m.mime).put("bitrate",m.bitrate).put("rotation",m.rotation(display)).put("projectId",project ?: JSONObject.NULL)
   .put("manualExposure",controls.manual).put("requestedIso",if(controls.manual) controls.iso else JSONObject.NULL)
   .put("requestedExposureNs",if(controls.manual) controls.exposureNs else JSONObject.NULL).put("focusDiopters",controls.focus ?: JSONObject.NULL)
   .put("dataKind","compressed_video_not_sensor_raw")
  File(file.absolutePath+".json").writeText(json.toString(2))
 }
}
