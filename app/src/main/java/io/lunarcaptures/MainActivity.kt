package io.lunarcaptures

import android.os.Bundle
import android.os.Build
import androidx.activity.*
import androidx.activity.compose.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import java.util.Locale

class MainActivity:ComponentActivity() {
 private val studio by viewModels<Studio>()
 private fun updateSystemBars(palette:Int) {
  WindowCompat.getInsetsController(window,window.decorView).apply {
   isAppearanceLightStatusBars=palette==6
   isAppearanceLightNavigationBars=palette==6
  }
 }

 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  if(Build.VERSION.SDK_INT>=31) {
   splashScreen.setOnExitAnimationListener { splash ->
    splash.iconView?.let { it.animate().scaleX(1.05f).scaleY(1.05f).setDuration(350).start() }
    splash.animate().alpha(0f).setDuration(350).withEndAction {
     splash.remove()
     window.decorView.post { updateSystemBars(studio.display.value?.palette ?: 0) }
    }.start()
   }
  }
  enableEdgeToEdge(
   statusBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
   navigationBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
  )
  setContent {
   val display by studio.display.collectAsState()
   val settings=display
   if(settings==null) {
    MaterialTheme(colorScheme=darkColorScheme()) {
     Surface(Modifier.fillMaxSize(),color=Color(0xff090e16)) {
      Box(contentAlignment=Alignment.Center) { CircularProgressIndicator() }
     }
    }
    return@setContent
   }
   var intro by rememberSaveable { mutableStateOf(savedInstanceState==null && !studio.launchBrandingShown) }
   LaunchedEffect(intro) {
    if(intro) { studio.launchBrandingShown=true;kotlinx.coroutines.delay(2400);intro=false }
   }
   if(intro) {
    SideEffect { updateSystemBars(0) }
    MaterialTheme(colorScheme=darkColorScheme()) {
     LaunchIntro(languageIndex(settings.language,Locale.getDefault().language),settings.palette==5,{intro=false})
    }
    return@setContent
   }
   var page by rememberSaveable { mutableIntStateOf(0) }
   BackHandler(page!=0) { page=0 }
   val palette=settings.palette
   SideEffect { updateSystemBars(palette) }
   val accent by animateColorAsState(Color(accents[palette]),label="accent")
   val bg by animateColorAsState(Color(backgrounds[palette]),label="background")
   val surface=if(palette==6) Color.White else if(palette==5) Color(0xff120403) else Color(backgrounds[palette]).let {
    Color(it.red+.025f,it.green+.025f,it.blue+.03f)
   }
   val scheme=when(palette) {
    6 -> lightColorScheme(primary=accent,background=bg,surface=surface,onSurfaceVariant=Color(0xff526075),outlineVariant=Color(0xffd5deea))
    5 -> darkColorScheme(primary=accent,background=bg,surface=surface,onBackground=accent,onSurface=accent,
      onSurfaceVariant=Color(0xffd67a6e),onPrimary=bg,outlineVariant=Color(0xff56201b),error=accent)
    else -> darkColorScheme(primary=accent,background=bg,surface=surface,onBackground=Color(0xffe6edf7),
      onSurface=Color(0xffe6edf7),onSurfaceVariant=Color(0xff9aaac0),outlineVariant=Color(0xff364356),onPrimary=Color(0xff101722))
   }
   MaterialTheme(colorScheme=scheme.copy(
     secondary=accent,tertiary=accent,surfaceTint=accent,
     primaryContainer=accent.copy(alpha=.14f),onPrimaryContainer=accent,
     secondaryContainer=accent.copy(alpha=.14f),onSecondaryContainer=accent,
     tertiaryContainer=accent.copy(alpha=.14f),onTertiaryContainer=accent
   )) {
    CompositionLocalProvider(LocalNightView provides (palette==5)) {
     StudioScreen(studio,settings,page,{page=it},languageIndex(settings.language,Locale.getDefault().language))
    }
   }
  }
 }
}
