package io.lunarcaptures

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlin.math.*

internal val launchWords=listOf(
 listOf("LUNAR IMAGING STUDIO","Capture the Moon. Reveal the details.","Capture","Focus","Stack","Reveal","Open studio"),
 listOf("ΣΕΛΗΝΙΑΚΗ ΦΩΤΟΓΡΑΦΙΑ","Φωτογράφισε τη Σελήνη. Ανάδειξε τις λεπτομέρειες.","Λήψη","Εστίαση","Στοίβαξη","Ανάδειξη","Άνοιγμα εφαρμογής"),
 listOf("ESTUDIO DE IMAGEN LUNAR","Captura la Luna. Revela los detalles.","Captura","Enfoque","Apilado","Detalle","Abrir estudio")
)
@Composable internal fun LaunchIntro(language:Int,night:Boolean,onOpen:()->Unit) {
 val words=launchWords[language]
 val reveal=remember { Animatable(0f) }
 LaunchedEffect(Unit) { reveal.animateTo(1f,tween(950,easing=FastOutSlowInEasing)) }
 val accent=if(night) Color(0xffff594c) else Color(0xffb7d8ff)
 BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding().testTag("launch-intro")) {
  val wide=maxWidth>maxHeight
  val short=maxHeight<450.dp
  Canvas(Modifier.fillMaxSize()) {
   drawRect(Brush.radialGradient(listOf(accent.copy(alpha=.12f),Color.Transparent),center=Offset(size.width*.45f,size.height*.38f),radius=size.maxDimension*.65f))
   repeat(46) { i ->
    val x=((i*73+19)%997)/997f*size.width;val y=((i*149+31)%991)/991f*size.height
    drawCircle(accent.copy(alpha=.12f+(i%4)*.045f),if(i%5==0) 1.2.dp.toPx() else .65.dp.toPx(),Offset(x,y))
   }
  }
  val moonSize=if(wide) minOf(maxHeight*.72f,260.dp) else minOf(maxHeight*.34f,270.dp)
  val titleSize=if(maxWidth<360.dp || short) 28.sp else 36.sp
  val cardHeight=if(short) 84.dp else 104.dp
  val hero:@Composable ()->Unit={
   Box(Modifier.size(moonSize).graphicsLayer { scaleX=.94f+.06f*reveal.value;scaleY=scaleX;alpha=reveal.value },contentAlignment=Alignment.Center) {
    Canvas(Modifier.fillMaxSize()) {
     drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.13f),Color.Transparent)),radius=size.minDimension*.5f)
     drawCircle(accent.copy(alpha=.18f),radius=size.minDimension*.47f,style=Stroke(.7.dp.toPx()))
     drawArc(accent.copy(alpha=.65f),-130f+reveal.value*25,48f,false,Offset(size.width*.03f,size.height*.03f),Size(size.width*.94f,size.height*.94f),style=Stroke(1.5.dp.toPx()))
    }
    Image(painterResource(R.drawable.moon_photo),null,Modifier.fillMaxSize(.85f).clip(CircleShape),contentScale=ContentScale.Crop,colorFilter=if(night) moonColorFilter(5) else null)
   }
  }
  val details:@Composable ColumnScope.()->Unit={
   Text(words[0],color=accent,style=MaterialTheme.typography.labelSmall,letterSpacing=1.5.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
   Spacer(Modifier.height(if(short) 4.dp else 10.dp))
   Text("LunarCaptures",color=if(night) accent else Color.White,fontWeight=FontWeight.SemiBold,fontSize=titleSize,letterSpacing=(-1).sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().testTag("launch-name"))
   Text(words[1],color=accent.copy(alpha=.75f),style=MaterialTheme.typography.bodySmall,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(top=6.dp,bottom=if(short) 12.dp else 24.dp))
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
    repeat(4) { i ->
     val fraction=((reveal.value-i*.12f)/.64f).coerceIn(0f,1f)
     Surface(Modifier.weight(1f).height(cardHeight).graphicsLayer { alpha=fraction;translationY=(1-fraction)*12.dp.toPx() }.testTag("launch-card-$i"),shape=RoundedCornerShape(14.dp),color=accent.copy(alpha=.045f),border=BorderStroke(.7.dp,accent.copy(alpha=.25f))) {
      Column(Modifier.fillMaxSize().padding(horizontal=3.dp,vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
       CameraArtwork(i,accent,Modifier.fillMaxWidth().weight(1f))
       Text(words[i+2],color=accent,style=MaterialTheme.typography.labelSmall,textAlign=TextAlign.Center,maxLines=2,modifier=Modifier.padding(top=6.dp))
      }
     }
    }
   }
   Spacer(Modifier.height(if(short) 8.dp else 18.dp))
   TextButton(onOpen,modifier=Modifier.align(Alignment.CenterHorizontally).testTag("launch-open"),colors=ButtonDefaults.textButtonColors(contentColor=accent)) { Text(words[6]+"  →",style=MaterialTheme.typography.labelLarge) }
  }
  if(wide) Row(Modifier.fillMaxSize().padding(horizontal=28.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(26.dp)) {
   hero()
   Column(Modifier.weight(1f).alpha(reveal.value),verticalArrangement=Arrangement.Center,content=details)
  } else Column(Modifier.fillMaxSize().padding(horizontal=22.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
   hero();Spacer(Modifier.height(18.dp))
   Column(Modifier.fillMaxWidth().alpha(reveal.value),content=details)
  }
 }
}

/** Original vector camera illustrations, not photographs or device compatibility claims. */
@Composable private fun CameraArtwork(stage:Int,color:Color,modifier:Modifier) {
 Canvas(modifier) {
  val unit=min(size.width/100f,size.height/70f);val left=(size.width-100*unit)/2;val top=(size.height-70*unit)/2
  fun point(x:Float,y:Float)=Offset(left+x*unit,top+y*unit)
  val stroke=Stroke(1.2f*unit)
  if(stage==2) for(n in 1..2) drawRoundRect(color.copy(alpha=.12f+n*.08f),point(13f-n*3,17f-n*4),Size(74*unit,43*unit),CornerRadius(7*unit),style=stroke)
  drawRoundRect(Brush.linearGradient(listOf(color.copy(alpha=.32f),color.copy(alpha=.06f))),point(13f,20f),Size(74*unit,43*unit),CornerRadius(7*unit))
  drawRoundRect(color.copy(alpha=.7f),point(13f,20f),Size(74*unit,43*unit),CornerRadius(7*unit),style=stroke)
  drawRoundRect(color.copy(alpha=.45f),point(30f,13f),Size(27*unit,9*unit),CornerRadius(3*unit))
  drawRoundRect(color.copy(alpha=.8f),point(70f,15f),Size(9*unit,4*unit),CornerRadius(unit))
  drawCircle(Color.Black,17*unit,point(52f,41f));drawCircle(color.copy(alpha=.8f),17*unit,point(52f,41f),style=stroke)
  drawCircle(Brush.radialGradient(listOf(color.copy(alpha=.5f),Color.Black),point(49f,38f),14*unit),13*unit,point(52f,41f))
  drawCircle(color.copy(alpha=.5f),9*unit,point(52f,41f),style=stroke)
  drawCircle(color.copy(alpha=.7f),2*unit,point(24f,29f))
  drawArc(color.copy(alpha=.9f),210f,75f,false,point(44f,33f),Size(16*unit,16*unit),style=stroke)
  if(stage==1) {
   for(x in listOf(5f,95f)) for(y in listOf(7f,68f)) {
    drawLine(color,point(x,y),point(x+(if(x<50) 10 else -10),y),unit)
    drawLine(color,point(x,y),point(x,y+(if(y<35) 8 else -8)),unit)
   }
  }
  if(stage==3) {
   drawLine(color,point(86f,3f),point(86f,17f),unit)
   drawLine(color,point(79f,10f),point(93f,10f),unit)
   drawCircle(color.copy(alpha=.35f),4*unit,point(86f,10f))
  }
 }
}
