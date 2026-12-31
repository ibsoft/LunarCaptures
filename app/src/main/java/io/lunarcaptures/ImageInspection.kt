package io.lunarcaptures

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import androidx.compose.ui.window.*
import androidx.core.view.*

@Composable internal fun ImmersiveDialog() {
 val view=LocalView.current
 DisposableEffect(view) {
  val window=(view.parent as? DialogWindowProvider)?.window
  window?.let { target ->
   WindowCompat.setDecorFitsSystemWindows(target,false)
   target.attributes=target.attributes.apply {
    layoutInDisplayCutoutMode=if(android.os.Build.VERSION.SDK_INT>=30) android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS else android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    if(android.os.Build.VERSION.SDK_INT>=30) setFitInsetsTypes(0)
   }
   target.setLayout(android.view.WindowManager.LayoutParams.MATCH_PARENT,android.view.WindowManager.LayoutParams.MATCH_PARENT)
   target.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
   target.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.BLACK))
  }
  val controller=window?.let { WindowCompat.getInsetsController(it,view) }
  controller?.systemBarsBehavior=WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
  controller?.hide(WindowInsetsCompat.Type.systemBars())
  onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
 }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun InspectableImage(bitmap:ImageBitmap,title:String,language:Int,modifier:Modifier=Modifier) {
 var open by rememberSaveable { mutableStateOf(false) }
 val words=listOf(listOf("Full screen","Close","Fit","Pinch to zoom · drag to inspect"),listOf("Πλήρης οθόνη","Κλείσιμο","Προσαρμογή","Μεγέθυνση με δύο δάχτυλα · σύρε για επιθεώρηση"),listOf("Pantalla completa","Cerrar","Ajustar","Pellizca para ampliar · arrastra para explorar"))[language]
 Box(modifier) {
  Image(bitmap,title,Modifier.fillMaxSize().clickable { open=true },colorFilter=if(LocalNightView.current) moonColorFilter(5) else null)
  Surface(Modifier.align(Alignment.BottomEnd).padding(4.dp),color=MaterialTheme.colorScheme.surface.copy(alpha=.85f),shape=androidx.compose.foundation.shape.CircleShape) { CompactTool(4,words[0],{open=true}) }
 }
 if(open) Dialog(onDismissRequest={open=false},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
  ImmersiveDialog()
  var scale by remember { mutableFloatStateOf(1f) };var pan by remember { mutableStateOf(Offset.Zero) }
  BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).testTag("image-fullscreen")) {
   val width=constraints.maxWidth.toFloat();val height=constraints.maxHeight.toFloat()
   val fit=minOf(width/bitmap.width,height/bitmap.height)
   fun bounded(value:Offset,zoom:Float):Offset {
    val x=((bitmap.width*fit*zoom-width)/2).coerceAtLeast(0f);val y=((bitmap.height*fit*zoom-height)/2).coerceAtLeast(0f)
    return Offset(value.x.coerceIn(-x,x),value.y.coerceIn(-y,y))
   }
   Image(bitmap,title,Modifier.fillMaxSize().pointerInput(bitmap,width,height) {
    detectTransformGestures { _,delta,zoom,_ ->
     val next=(scale*zoom).coerceIn(1f,8f);pan=bounded(pan*(next/scale)+delta,next);scale=next
    }
   }.graphicsLayer { scaleX=scale;scaleY=scale;translationX=pan.x;translationY=pan.y },colorFilter=if(LocalNightView.current) moonColorFilter(5) else null)
   Column(Modifier.fillMaxSize().safeDrawingPadding().windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility.only(WindowInsetsSides.Top)).padding(8.dp)) {
    Surface(color=MaterialTheme.colorScheme.surface.copy(alpha=.9f),shape=androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
      Text(title,Modifier.weight(1f).padding(12.dp),style=MaterialTheme.typography.labelLarge,maxLines=2)
      TextButton({scale=1f;pan=Offset.Zero}) { Text(words[2]) }
      TextButton({open=false},modifier=Modifier.testTag("inspection-close")) { Text(words[1]) }
     }
    }
    Spacer(Modifier.weight(1f))
    Surface(color=MaterialTheme.colorScheme.surface.copy(alpha=.9f),shape=androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
     Text("${words[3]} · ${bitmap.width}×${bitmap.height}",Modifier.padding(10.dp),style=MaterialTheme.typography.labelSmall)
    }
   }
  }
 }
}

@Composable internal fun CompactTool(kind:Int,label:String,onClick:()->Unit,modifier:Modifier=Modifier,selected:Boolean=false) {
 val color=if(selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
 IconButton(onClick,modifier=modifier.size(48.dp).semantics { contentDescription=label }) {
  Canvas(Modifier.size(20.dp)) {
   val w=size.width;val h=size.height;val stroke=1.6.dp.toPx()
   when(kind) {
    0 -> { drawLine(color,Offset(w*.2f,h*.2f),Offset(w*.8f,h*.8f),stroke);drawLine(color,Offset(w*.8f,h*.2f),Offset(w*.2f,h*.8f),stroke) }
    1 -> { for(f in listOf(.33f,.67f)) { drawLine(color,Offset(w*f,0f),Offset(w*f,h),stroke);drawLine(color,Offset(0f,h*f),Offset(w,h*f),stroke) } }
    2 -> { for(i in 0..2) { val y=h*(.2f+.3f*i);drawLine(color,Offset(0f,y),Offset(w,y),stroke);drawCircle(color,w*.1f,Offset(w*(if(i==1) .65f else .3f),y)) } }
    3 -> { drawCircle(color,w*.34f,style=androidx.compose.ui.graphics.drawscope.Stroke(stroke));drawLine(color,Offset(0f,h*.5f),Offset(w*.25f,h*.5f),stroke);drawLine(color,Offset(w*.75f,h*.5f),Offset(w,h*.5f),stroke);drawLine(color,Offset(w*.5f,0f),Offset(w*.5f,h*.25f),stroke);drawLine(color,Offset(w*.5f,h*.75f),Offset(w*.5f,h),stroke) }
    else -> { for(x in listOf(0f,1f)) for(y in listOf(0f,1f)) { drawLine(color,Offset(w*x,h*y),Offset(w*(if(x==0f) .3f else .7f),h*y),stroke);drawLine(color,Offset(w*x,h*y),Offset(w*x,h*(if(y==0f) .3f else .7f)),stroke) } }
   }
  }
 }
}
