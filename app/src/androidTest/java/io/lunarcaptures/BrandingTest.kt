package io.lunarcaptures

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class BrandingTest {
 @Test fun realMoonFitsTheLauncherMask() {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val icon=context.packageManager.getApplicationIcon(context.packageName)
  assertTrue(icon is AdaptiveIconDrawable)
  val bitmap=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888)
  try {
   icon.setBounds(0,0,256,256);icon.draw(Canvas(bitmap))
   var left=256;var right=0;var top=256;var bottom=0
   for(y in 0..255) for(x in 0..255) {
    val pixel=bitmap.getPixel(x,y)
    if(Color.alpha(pixel)>128 && Color.red(pixel)>28) {
     left=minOf(left,x);right=maxOf(right,x);top=minOf(top,y);bottom=maxOf(bottom,y)
    }
   }
   val width=right-left+1;val height=bottom-top+1
   assertTrue("Moon must fill most of the icon: $width × $height",width in 210..250 && height in 210..250)
   assertTrue("Moon must stay round",kotlin.math.abs(width-height)<=3)
   assertTrue("Full limb must fit",left>0 && top>0 && right<255 && bottom<255)
   val file=File(context.getExternalFilesDir(null),"review-screens/real-moon-icon.png")
   file.parentFile!!.mkdirs()
   file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
  } finally { bitmap.recycle() }
 }
}
