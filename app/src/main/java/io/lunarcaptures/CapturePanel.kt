package io.lunarcaptures

import android.Manifest
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.view.Surface
import android.view.TextureView
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale
import kotlin.math.*

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun CapturePanel(language:Int,model:CaptureModel=viewModel()) {
 val processing:ProcessingModel=viewModel()
 val wavelets:WaveletModel=viewModel()
 val restoration:RestorationModel=viewModel()
 val deleting by model.deleting.collectAsState()
 val processingBusy by processing.busy.collectAsState()
 val waveletsBusy by wavelets.busy.collectAsState()
 val restorationBusy by restoration.busy.collectAsState()
 val words=captureWords[language]
 val status by model.engine.status.collectAsState()
 val modes by model.modes.collectAsState()
 val limits by model.limits.collectAsState()
 val clips by model.clips.collectAsState()
 val projects by model.projects.collectAsState()
 var requested by rememberSaveable { mutableStateOf(false) }
 var denied by remember { mutableStateOf(false) }
 var selected by rememberSaveable { mutableIntStateOf(0) }
 var duration by rememberSaveable { mutableIntStateOf(5) }
 var project by rememberSaveable { mutableStateOf<Long?>(null) }
 var grid by rememberSaveable { mutableStateOf(true) }
 var play by remember { mutableStateOf<Clip?>(null) }
 var displayDegrees by remember { mutableIntStateOf(0) }
 val mode=modes.getOrNull(selected) ?: modes.firstOrNull()
 val busy=status.phase in listOf(CapturePhase.STARTING,CapturePhase.RECORDING,CapturePhase.STOPPING,CapturePhase.OPENING)
 val activity=LocalContext.current as? android.app.Activity
 val lifecycle=LocalLifecycleOwner.current.lifecycle
 DisposableEffect(lifecycle) {
  val observer=LifecycleEventObserver { _,event -> if(event==Lifecycle.Event.ON_STOP && activity?.isChangingConfigurations!=true) requested=false }
  lifecycle.addObserver(observer)
  onDispose { lifecycle.removeObserver(observer) }
 }
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
  denied=!allowed
  if(allowed) { model.loadModes();requested=true } else requested=false
 }
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Button({ if(requested) requested=false else permission.launch(Manifest.permission.CAMERA) },enabled=!busy || status.phase==CapturePhase.RECORDING,
   modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) { Text(if(requested) words.close else words.start) }
  if(model.deleteFailed.collectAsState().value) Text(deleteWords[language][8],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.error)
  if(model.loading.collectAsState().value) Text(words.loading,style=MaterialTheme.typography.bodySmall)
  if(model.error.collectAsState().value) Text(words.unavailable,color=MaterialTheme.colorScheme.error)
  if(mode!=null) {
   Picker(words.format,mode.label,modes.map { it.label },!busy) { selected=it }
   Picker(words.project,projects.firstOrNull { it.id==project }?.name ?: words.none,listOf(words.none)+projects.map { it.name },!busy) { project=if(it==0) null else projects[it-1].id }
  }
  if(requested && mode!=null) {
   FullscreenCapture(language,mode,model,duration,{duration=it},project,grid,{grid=it},{requested=false})
  }
  if(status.error!=null || denied || model.unrecovered.collectAsState().value>0) Text(words.failure,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.error)
  Text(words.compressed,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
  if(clips.isNotEmpty()) {
   Text(words.recordings,style=MaterialTheme.typography.titleMedium)
   Text(deleteWords[language][0],style=MaterialTheme.typography.labelSmall)
   clips.forEach { clip -> key(clip.id) {
    SwipeDelete("video-${clip.id}",formatClipDate(clip.created,language),language,false,!deleting && !busy && !processingBusy && !waveletsBusy && !restorationBusy,{model.deleteClip(clip) { processing.forgetClip(clip.id) }}) {
    Surface(shape=RoundedCornerShape(14.dp),color=MaterialTheme.colorScheme.surface) {
     Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
      Text(projects.firstOrNull { it.id==clip.projectId }?.name ?: formatClipDate(clip.created,language),style=MaterialTheme.typography.titleSmall)
      Text("${clip.width}×${clip.height} · ${String.format(Locale.ROOT,"%.1f",clip.durationUs/1e6)} s · ${clip.codec.removePrefix("video/")}",style=MaterialTheme.typography.bodySmall)
      OutlinedButton({play=clip}) { Text(words.play) }
     }
    }
    }
   } }
  }
 }
 play?.let { clip ->
  Dialog(onDismissRequest={play=null},properties=DialogProperties(usePlatformDefaultWidth=false)) {
   val context=LocalContext.current
   val video=remember(clip.id) { VideoView(context) }
   var playbackError by remember(clip.id) { mutableStateOf(false) }
   DisposableEffect(video) { onDispose { video.stopPlayback() } }
   Surface(Modifier.fillMaxWidth().padding(12.dp),shape=RoundedCornerShape(18.dp)) {
    Column {
     AndroidView(factory={video.apply {
      setMediaController(MediaController(context).apply { setAnchorView(video) })
      setOnErrorListener { _,_,_ -> playbackError=true;true }
      setVideoPath(model.library.resolve(clip).absolutePath)
      setOnPreparedListener { it.isLooping=false;start() }
     }},modifier=Modifier.fillMaxWidth().height(320.dp))
     if(playbackError) Text(words.failure,Modifier.padding(12.dp),color=MaterialTheme.colorScheme.error)
     TextButton({play=null},Modifier.align(Alignment.End)) { Text(words.close) }
    }
   }
  }
 }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable private fun FullscreenCapture(language:Int,mode:CaptureMode,model:CaptureModel,duration:Int,onDuration:(Int)->Unit,project:Long?,grid:Boolean,onGrid:(Boolean)->Unit,onClose:()->Unit) {
 val words=captureWords[language]
 val status by model.engine.status.collectAsState()
 val limits by model.limits.collectAsState()
 val sensor=limits[mode.cameraId]
 val ready=status.phase==CapturePhase.PREVIEW
 val busy=status.phase in listOf(CapturePhase.STARTING,CapturePhase.RECORDING,CapturePhase.STOPPING,CapturePhase.OPENING)
 var displayDegrees by remember { mutableIntStateOf(0) }
 var settings by rememberSaveable { mutableStateOf(false) }
 var focusing by rememberSaveable { mutableStateOf(false) }
 var controls by remember(mode) { mutableStateOf(SensorControls(iso=sensor?.isoMin ?: 100,exposureNs=min(10_000_000L,min(sensor?.exposureMax ?: 10_000_000L,1_000_000_000L/mode.fps)).coerceAtLeast(sensor?.exposureMin ?: 1L))) }
 val labels=listOf(listOf("Controls","Hide controls","Focus","Full-screen camera"),listOf("Ρυθμίσεις","Απόκρυψη ρυθμίσεων","Εστίαση","Κάμερα πλήρους οθόνης"),listOf("Controles","Ocultar controles","Enfoque","Cámara a pantalla completa"))[language]
 Dialog(onDismissRequest=onClose,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
  ImmersiveDialog()
  BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).testTag("capture-fullscreen")) {
   val landscape=maxWidth>maxHeight
   Box(Modifier.fillMaxSize().testTag("camera-preview")) {
    CameraTexture(mode,model.engine,Modifier.fillMaxSize()) { displayDegrees=it }
    if(grid) Canvas(Modifier.fillMaxSize()) {
     for(f in listOf(1f/3,2f/3)) {
      drawLine(Color.White.copy(alpha=.35f),Offset(size.width*f,0f),Offset(size.width*f,size.height),1.dp.toPx())
      drawLine(Color.White.copy(alpha=.35f),Offset(0f,size.height*f),Offset(size.width,size.height*f),1.dp.toPx())
     }
    }
   }
   Column(Modifier.fillMaxSize().safeDrawingPadding().windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility.only(WindowInsetsSides.Top)).padding(8.dp)) {
    Surface(color=MaterialTheme.colorScheme.surface.copy(alpha=.88f),shape=RoundedCornerShape(14.dp)) {
     Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal=4.dp).testTag("capture-topbar"),verticalAlignment=Alignment.CenterVertically) {
      CompactTool(0,words.close,onClose,Modifier.testTag("capture-close"))
      Column(Modifier.weight(1f).padding(horizontal=6.dp)) {
       Text(words.phase[status.phase.ordinal],style=MaterialTheme.typography.labelMedium)
       Text("${mode.width}×${mode.height} · ${mode.fps} fps",style=MaterialTheme.typography.labelSmall)
      }
      CompactTool(1,words.grid,{onGrid(!grid)},selected=grid)
     }
    }
    Spacer(Modifier.weight(1f))
    if(settings) Surface(color=MaterialTheme.colorScheme.surface.copy(alpha=.96f),shape=RoundedCornerShape(16.dp),modifier=Modifier.align(Alignment.End).widthIn(max=320.dp).fillMaxWidth().heightIn(max=if(landscape) 136.dp else 210.dp)) {
     Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
      Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
       listOf(5,10,15,20,30,45,60).forEach { seconds -> FilterChip(duration==seconds,{onDuration(seconds)},enabled=!busy,label={Text("$seconds s")}) }
      }
   if(sensor!=null) {
    val ready=status.phase==CapturePhase.PREVIEW
    val maxExposure=min(sensor.exposureMax,1_000_000_000L/mode.fps)
    if(sensor.manual && maxExposure>=sensor.exposureMin) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Text(if(controls.manual) words.manual else words.automatic,Modifier.weight(1f),style=MaterialTheme.typography.labelMedium)
      Switch(controls.manual,{controls=controls.copy(manual=it);model.engine.updateControls(controls)},enabled=ready)
     }
     if(controls.manual) {
      Text("ISO ${controls.iso}",style=MaterialTheme.typography.labelMedium)
      if(sensor.isoMax>sensor.isoMin) Slider(controls.iso.toFloat(),{controls=controls.copy(iso=it.roundToInt())},enabled=ready,
       valueRange=sensor.isoMin.toFloat()..sensor.isoMax.toFloat(),onValueChangeFinished={model.engine.updateControls(controls)})
      Text("${words.exposure} · ${String.format(Locale.ROOT,"%.3f",controls.exposureNs/1e6)}",style=MaterialTheme.typography.labelMedium)
      if(maxExposure>sensor.exposureMin) Slider(ln(controls.exposureNs.toDouble()).toFloat(),{controls=controls.copy(exposureNs=exp(it.toDouble()).toLong().coerceIn(sensor.exposureMin,maxExposure))},enabled=ready,
       valueRange=ln(sensor.exposureMin.toDouble()).toFloat()..ln(maxExposure.toDouble()).toFloat(),onValueChangeFinished={model.engine.updateControls(controls)})
     }
    }
   }
     }
    }
    Surface(color=MaterialTheme.colorScheme.surface.copy(alpha=.9f),shape=RoundedCornerShape(16.dp)) {
     Column(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=4.dp)) {
      if(focusing && sensor!=null && sensor.focusMax>0) {
       Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        TextButton({controls=controls.copy(focus=if(controls.focus==null) 0f else null);model.engine.updateControls(controls)},enabled=ready,contentPadding=PaddingValues(4.dp),modifier=Modifier.width(48.dp).testTag("capture-autofocus")) { Text(if(controls.focus==null) "AF" else "MF",style=MaterialTheme.typography.labelSmall) }
        controls.focus?.let { value ->
         Slider(value,{controls=controls.copy(focus=it)},enabled=ready,valueRange=0f..sensor.focusMax,onValueChangeFinished={model.engine.updateControls(controls)},modifier=Modifier.weight(1f).testTag("capture-focus"))
         Text(String.format(Locale.ROOT,"%.2f D",value),style=MaterialTheme.typography.labelSmall)
        } ?: Text(words.autoFocus,Modifier.weight(1f),style=MaterialTheme.typography.labelSmall)
       }
      }
      Row(Modifier.fillMaxWidth().height(56.dp).testTag("capture-toolbar"),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
       CompactTool(2,if(settings) labels[1] else labels[0],{settings=!settings;if(settings) focusing=false},Modifier.testTag("capture-controls"),selected=settings)
       if(sensor!=null && sensor.focusMax>0) CompactTool(3,labels[2],{focusing=!focusing;if(focusing) settings=false},Modifier.testTag("capture-focus-toggle"),selected=focusing)
       IconButton({if(status.phase==CapturePhase.RECORDING) model.engine.stop() else {settings=false;focusing=false;model.engine.record(duration,displayDegrees,project)}},enabled=status.phase in listOf(CapturePhase.PREVIEW,CapturePhase.RECORDING),modifier=Modifier.size(56.dp).testTag("capture-record").semantics { contentDescription=if(status.phase==CapturePhase.RECORDING) words.stop else words.record }) {
        val color=MaterialTheme.colorScheme.primary
        Canvas(Modifier.size(42.dp)) {
         drawCircle(color,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
         if(status.phase==CapturePhase.RECORDING) drawRoundRect(color,Offset(size.width*.27f,size.height*.27f),androidx.compose.ui.geometry.Size(size.width*.46f,size.height*.46f),androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
         else drawCircle(color,radius=size.minDimension*.38f)
        }
       }
       TextButton({settings=!settings;focusing=false},enabled=!busy,contentPadding=PaddingValues(4.dp)) { Text("$duration s",style=MaterialTheme.typography.labelMedium) }
       Text("${status.elapsedMs/1000}.${(status.elapsedMs%1000)/100} s",style=MaterialTheme.typography.labelSmall)
      }
      if(status.error!=null) Text(words.failure,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.error)
     }
    }
   }
  }
 }
}
@Composable private fun Picker(label:String,value:String,items:List<String>,enabled:Boolean,onPick:(Int)->Unit) {
 var expanded by remember { mutableStateOf(false) }
 Box {
  OutlinedButton({expanded=true},enabled=enabled,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()) { Text("$label: $value",style=MaterialTheme.typography.labelLarge) }
  DropdownMenu(expanded,{expanded=false},modifier=Modifier.heightIn(max=320.dp)) {
   items.forEachIndexed { index,item -> DropdownMenuItem(text={Text(item)},onClick={onPick(index);expanded=false}) }
  }
 }
}
@Composable private fun CameraTexture(mode:CaptureMode,engine:CameraCapture,modifier:Modifier,onRotation:(Int)->Unit) {
 val context=LocalContext.current
 val view=remember(mode) { TextureView(context) }
 var owned by remember(mode) { mutableStateOf<Surface?>(null) }
 fun transform(width:Int,height:Int) {
  if(width==0 || height==0) return
  val display=when(view.display?.rotation) { Surface.ROTATION_90->90;Surface.ROTATION_180->180;Surface.ROTATION_270->270;else->0 }
  onRotation(display)
  val matrix=cameraPreviewMatrix(width,height,mode.previewWidth,mode.previewHeight,mode.sensorOrientation,display)
  view.setTransform(matrix)
 }
 DisposableEffect(view) {
  val manager=context.getSystemService(android.hardware.display.DisplayManager::class.java)
  val listener=object:android.hardware.display.DisplayManager.DisplayListener {
   override fun onDisplayAdded(id:Int)=Unit
   override fun onDisplayRemoved(id:Int)=Unit
   override fun onDisplayChanged(id:Int) { if(view.display?.displayId==id) transform(view.width,view.height) }
  }
  manager.registerDisplayListener(listener,android.os.Handler(android.os.Looper.getMainLooper()))
  onDispose { manager.unregisterDisplayListener(listener);owned?.let(engine::detach) }
 }
 AndroidView(factory={view.apply {
  surfaceTextureListener=object:TextureView.SurfaceTextureListener {
   override fun onSurfaceTextureAvailable(texture:SurfaceTexture,width:Int,height:Int) {
    texture.setDefaultBufferSize(mode.previewWidth,mode.previewHeight)
    transform(width,height)
    owned=Surface(texture).also { engine.attach(it,mode) }
   }
   override fun onSurfaceTextureSizeChanged(texture:SurfaceTexture,width:Int,height:Int) { transform(width,height) }
   override fun onSurfaceTextureDestroyed(texture:SurfaceTexture):Boolean { owned?.let(engine::detach);owned=null;return true }
   override fun onSurfaceTextureUpdated(texture:SurfaceTexture)=Unit
  }
 }},modifier=modifier)
}

internal fun cameraPreviewMatrix(width:Int,height:Int,bufferWidth:Int,bufferHeight:Int,sensor:Int,display:Int):Matrix {
 require(width>0 && height>0 && bufferWidth>0 && bufferHeight>0)
 val naturalW=(if(sensor%180==0) bufferWidth else bufferHeight).toFloat()
 val naturalH=(if(sensor%180==0) bufferHeight else bufferWidth).toFloat()
 val rotatedW=if(display%180==0) naturalW else naturalH
 val rotatedH=if(display%180==0) naturalH else naturalW
 val fit=min(width/rotatedW,height/rotatedH)
 return Matrix().apply {
  setScale(naturalW/width,naturalH/height)
  postTranslate(-naturalW/2,-naturalH/2)
  postRotate(-display.toFloat())
  postScale(fit,fit)
  postTranslate(width/2f,height/2f)
 }
}
