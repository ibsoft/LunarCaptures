package io.lunarcaptures

import android.Manifest
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date

internal val LocalNightView=staticCompositionLocalOf { false }
internal val accents=listOf(0xffcbd6e5,0xffbbafff,0xffffffff,0xffffb571,0xff80caff,0xffff594c,0xff24456a)
internal val backgrounds=listOf(0xff090e16,0xff09091c,0xff000000,0xff190f08,0xff031121,0xff000000,0xfff4f6fa)

internal data class StudioWords(
 val subtitle:String,val tagline:String,val local:String,val workspace:String,
 val sessionHint:String,val cameraIntro:String,val capabilityNote:String,
 val settingsIntro:String,val noSessionsBody:String,val storedLocally:String
)
internal val studioWords=listOf(
 StudioWords("LUNAR IMAGING STUDIO","Capture the Moon.\nReveal the details.","ON DEVICE","Your workspace",
 "Give your observing session a name.","Know your camera before your next lunar session.",
 "Reported capabilities only. Recording combinations still need capture validation.",
 "A workspace that feels like yours.","Create a session to organize your lunar observations.","Sessions stay on this device."),
 StudioWords("ΕΡΓΑΣΤΗΡΙΟ ΣΕΛΗΝΙΑΚΗΣ ΦΩΤΟΓΡΑΦΙΑΣ","Φωτογράφισε τη Σελήνη.\nΑνάδειξε τις λεπτομέρειες.","ΣΤΗ ΣΥΣΚΕΥΗ","Ο χώρος εργασίας σου",
 "Δώσε ένα όνομα στη συνεδρία παρατήρησης.","Γνώρισε την κάμερά σου πριν από την επόμενη σεληνιακή παρατήρηση.",
 "Δηλωμένες δυνατότητες της κάμερας. Οι συνδυασμοί εγγραφής χρειάζονται δοκιμή λήψης.",
 "Ένας χώρος εργασίας στα μέτρα σου.","Δημιούργησε μια συνεδρία για τις σεληνιακές παρατηρήσεις σου.","Οι συνεδρίες αποθηκεύονται σε αυτή τη συσκευή."),
 StudioWords("ESTUDIO DE IMAGEN LUNAR","Captura la Luna.\nRevela los detalles.","EN EL DISPOSITIVO","Tu espacio de trabajo",
 "Dale un nombre a tu sesión de observación.","Conoce tu cámara antes de tu próxima sesión lunar.",
 "Solo capacidades declaradas. Las combinaciones de grabación requieren pruebas de captura.",
 "Un espacio de trabajo a tu medida.","Crea una sesión para organizar tus observaciones lunares.","Las sesiones se guardan en este dispositivo.")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudioScreen(studio:Studio,display:DisplaySettings,page:Int,onPage:(Int)->Unit,languageIndex:Int) {
 val s=copy[languageIndex]
 val words=studioWords[languageIndex]
 val wide=LocalConfiguration.current.orientation==Configuration.ORIENTATION_LANDSCAPE
 val colors=MaterialTheme.colorScheme
 val keyboard=LocalSoftwareKeyboardController.current
 val focus=LocalFocusManager.current
 Scaffold(containerColor=colors.background,
  bottomBar={
   if(!wide) NavigationBar(containerColor=colors.surface,tonalElevation=0.dp) {
    listOf(0,1,3,2).forEach { i -> NavigationBarItem(selected=page==i,onClick={onPage(i)},
      icon={StudioSymbol(i)},label={Text(if(i==3) processingWords[languageIndex][0] else s[i],maxLines=2)},
      colors=NavigationBarItemDefaults.colors(indicatorColor=colors.primary.copy(alpha=.14f))) }
   }
  }) { padding ->
  Row(Modifier.fillMaxSize().padding(padding)) {
   if(wide) {
    NavigationRail(Modifier.fillMaxHeight(),containerColor=colors.surface,windowInsets=WindowInsets(0,0,0,0)) {
     listOf(0,1,3,2).forEach { i -> NavigationRailItem(selected=page==i,onClick={onPage(i)},
      icon={StudioSymbol(i)},label={Text(if(i==3) processingWords[languageIndex][0] else s[i],maxLines=2)},
      colors=NavigationRailItemDefaults.colors(indicatorColor=colors.primary.copy(alpha=.14f))) }
    }
   }
   Column(Modifier.weight(1f).fillMaxHeight()) {
   Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
    Image(painterResource(R.drawable.moon_photo),null,Modifier.size(38.dp).clip(CircleShape),
      contentScale=ContentScale.Crop, colorFilter=moonColorFilter(display.palette))
    Spacer(Modifier.width(10.dp))
    Column(Modifier.weight(1f)) {
     Text("LunarCaptures",fontSize=22.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-.6).sp)
     Text(words.subtitle,style=MaterialTheme.typography.labelSmall,color=colors.onSurfaceVariant,letterSpacing=.9.sp)
    }
   }
   HorizontalDivider(color=colors.outlineVariant.copy(alpha=.45f))
   key(page) {
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement=Arrangement.spacedBy(14.dp)) {
     if(studio.failure.collectAsState().value) Text(s[16],color=colors.error)
     when(page) {
      0 -> {
       LunarBanner(words,display.palette)
       val rows by studio.projects.collectAsState()
       SectionHeading(words.workspace,"${rows.size}")
       StudioPanel {
        var name by rememberSaveable { mutableStateOf("") }
        Text(words.sessionHint,style=MaterialTheme.typography.bodyMedium,color=colors.onSurfaceVariant)
        OutlinedTextField(name,{name=it.take(100)},Modifier.fillMaxWidth(),singleLine=true,
          label={Text(s[3])},shape=RoundedCornerShape(14.dp))
        Button({studio.refresh(name){name="";keyboard?.hide();focus.clearFocus()}},enabled=name.isNotBlank() && !studio.saving.collectAsState().value,
          modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) {
         Text("+",fontSize=20.sp);Spacer(Modifier.width(8.dp));Text(s[4])
        }
       }
       if(rows.isEmpty()) {
        StudioPanel {
         Text(s[18],style=MaterialTheme.typography.titleMedium)
         Text(words.noSessionsBody,style=MaterialTheme.typography.bodyMedium,color=colors.onSurfaceVariant)
        }
       } else {
        Text(deleteWords[languageIndex][0],style=MaterialTheme.typography.labelSmall,color=colors.onSurfaceVariant)
        rows.forEach { row -> key(row.id) {
        SwipeDelete("session-${row.id}",row.name,languageIndex,true,!studio.saving.collectAsState().value,{studio.deleteSession(row.id)}) {
        StudioPanel {
         Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
          Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(colors.primary.copy(alpha=.1f)),contentAlignment=Alignment.Center) { StudioSymbol(0) }
          Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
           Text(row.name,style=MaterialTheme.typography.titleSmall)
           Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT,
             java.util.Locale(listOf("en","el","es")[languageIndex])).format(Date(row.created)),
             style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
          }
         }
        }
        } }
       }
       }
       Text(words.storedLocally,style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
      }
      1 -> {
       CapturePanel(languageIndex)
       Text(words.cameraIntro,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Medium)
       var denied by rememberSaveable { mutableStateOf(false) }
       val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        denied=!allowed;if(allowed) studio.inspect()
       }
       Button({permission.launch(Manifest.permission.CAMERA)},Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) {
        StudioSymbol(1);Spacer(Modifier.width(10.dp));Text(s[5])
       }
       if(denied) Text(s[17],color=colors.error)
       Text(words.capabilityNote,style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
       studio.cameras.collectAsState().value?.let { lenses ->
        if(lenses.isEmpty()) Text(s[6])
        lenses.forEach { lens ->
         StudioPanel {
          SectionHeading(s[1]+" "+lens.id,"Camera2")
          Text(s[7]+" · "+s[if(lens.manual) 8 else 9],style=MaterialTheme.typography.bodyMedium)
          lens.iso?.let { Text("ISO $it",style=MaterialTheme.typography.bodyMedium) }
          lens.exposure?.let { Text(s[15]+" "+it,style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant) }
          HorizontalDivider(color=colors.outlineVariant.copy(alpha=.45f))
          Text(s[10],style=MaterialTheme.typography.labelLarge,color=colors.primary)
          FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
           lens.sizes.forEach { size ->
            Surface(color=colors.primary.copy(alpha=.07f),shape=RoundedCornerShape(7.dp)) {
             Text(size,Modifier.padding(horizontal=8.dp,vertical=5.dp),style=MaterialTheme.typography.labelMedium)
            }
           }
          }
          lens.buffers?.let { Text(s[11]+" · "+it,style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant) }
         }
        }
       }
      }
      3 -> ProcessingPanel(languageIndex)
      2 -> {
       Text(words.settingsIntro,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Medium)
       StudioPanel {
        SectionHeading(s[12])
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
         listOf(s[13],"English","Ελληνικά","Español").forEachIndexed { i,label ->
          FilterChip(display.language==i,{studio.saveDisplay(language=i)},label={Text(label)},shape=RoundedCornerShape(10.dp))
         }
        }
       }
       StudioPanel {
        SectionHeading(s[14])
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
         repeat(7) { i ->
          FilterChip(display.palette==i,{studio.saveDisplay(palette=i)},label={Text(s[19+i])},
           leadingIcon={ Box(Modifier.size(12.dp).clip(CircleShape).background(if(display.palette==5) colors.primary else Color(accents[i]))) },
           shape=RoundedCornerShape(10.dp))
         }
        }
       }
       StudioPanel {
        Text("LunarCaptures",style=MaterialTheme.typography.titleSmall)
        Text(listOf(
          "Moon image: NASA · Clementine (1994). Composite of spacecraft images.",
          "Εικόνα Σελήνης: NASA · Clementine (1994). Σύνθεση εικόνων του διαστημοπλοίου.",
          "Imagen lunar: NASA · Clementine (1994). Composición de imágenes de la sonda."
        )[languageIndex],style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
        Text(words.storedLocally,style=MaterialTheme.typography.bodyMedium,color=colors.onSurfaceVariant)
       }
      }
     }
    }
   }
  }
  }
 }
}

@Composable private fun SectionHeading(title:String,detail:String?=null) {
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
  Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
  detail?.let { Text(it,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary) }
 }
}
@Composable private fun StudioPanel(content:@Composable ColumnScope.()->Unit) {
 val c=MaterialTheme.colorScheme
 Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),color=c.surface,
   border=BorderStroke(1.dp,c.outlineVariant.copy(alpha=.45f))) {
  Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
 }
}
@Composable private fun LunarBanner(words:StudioWords,palette:Int) {
 val c=MaterialTheme.colorScheme
 Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(
   Brush.linearGradient(listOf(c.primary.copy(alpha=.16f),c.surface,c.primary.copy(alpha=.04f))))
   .border(1.dp,c.primary.copy(alpha=.2f),RoundedCornerShape(20.dp)).padding(18.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
   Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(12.dp)) {
    Text(words.local,color=c.primary,style=MaterialTheme.typography.labelSmall,letterSpacing=1.4.sp)
    Text(words.tagline,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Medium)
   }
   Image(painterResource(R.drawable.moon_photo),null,Modifier.size(82.dp).clip(CircleShape),
     contentScale=ContentScale.Crop, colorFilter=moonColorFilter(palette))
  }
 }
}
@Composable private fun StudioSymbol(kind:Int) {
 val color=LocalContentColor.current
 Canvas(Modifier.size(23.dp)) {
  val w=size.width;val h=size.height;val stroke=Stroke(width=1.7.dp.toPx())
  when(kind) {
   0 -> {
    drawRoundRect(color,Offset(w*.12f,h*.12f),androidx.compose.ui.geometry.Size(w*.76f,h*.76f),androidx.compose.ui.geometry.CornerRadius(w*.12f),style=stroke)
    drawLine(color,Offset(w*.3f,h*.37f),Offset(w*.7f,h*.37f),stroke.width)
    drawLine(color,Offset(w*.3f,h*.58f),Offset(w*.61f,h*.58f),stroke.width)
   }
   1 -> {
    drawRoundRect(color,Offset(w*.08f,h*.25f),androidx.compose.ui.geometry.Size(w*.84f,h*.61f),androidx.compose.ui.geometry.CornerRadius(w*.12f),style=stroke)
    drawCircle(color,w*.18f,Offset(w*.5f,h*.55f),style=stroke)
    drawLine(color,Offset(w*.32f,h*.15f),Offset(w*.68f,h*.15f),stroke.width)
   }
   3 -> {
    drawLine(color,Offset(w*.1f,h*.8f),Offset(w*.9f,h*.8f),stroke.width)
    val path=Path().apply { moveTo(w*.15f,h*.65f);lineTo(w*.35f,h*.35f);lineTo(w*.55f,h*.55f);lineTo(w*.85f,h*.15f) };drawPath(path,color,style=stroke)
   }
   else -> {
    for(i in 0..2) {
     val y=h*(.25f+i*.25f)
     drawLine(color,Offset(w*.12f,y),Offset(w*.88f,y),stroke.width)
     drawCircle(color,w*.08f,Offset(w*(if(i==1) .65f else .35f),y))
    }
   }
  }
 }
}

internal fun moonColorFilter(palette:Int):ColorFilter? = if(palette!=5) null else ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
 .2126f,.7152f,.0722f,0f,0f,
 0f,0f,0f,0f,0f,
 0f,0f,0f,0f,0f,
 0f,0f,0f,1f,0f
)))
