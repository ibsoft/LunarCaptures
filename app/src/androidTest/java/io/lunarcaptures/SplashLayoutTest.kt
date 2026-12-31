package io.lunarcaptures
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.material3.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import org.junit.Assert.*
import java.io.File

class SplashLayoutTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 @After fun reset() { ui.runOnUiThread { ui.activity.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED } }
 private fun check(language:Int,landscape:Boolean,font:Float,name:String) {
  ui.runOnUiThread { ui.activity.requestedOrientation=if(landscape) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
  ui.waitUntil(10000) { ui.activity.resources.configuration.orientation==if(landscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT }
  var opened=false
  ui.setContent { val density=LocalDensity.current.density;CompositionLocalProvider(LocalDensity provides Density(density,font)) { MaterialTheme(colorScheme=darkColorScheme()) { LaunchIntro(language,false,{opened=true}) } } }
  ui.waitForIdle()
  ui.onNodeWithTag("launch-name").assertIsDisplayed()
  val root=ui.onNodeWithTag("launch-intro").fetchSemanticsNode().boundsInRoot
  val cards=(0..3).map { ui.onNodeWithTag("launch-card-$it").assertIsDisplayed().fetchSemanticsNode().boundsInRoot }
  for(card in cards) {
   assertTrue(card.left>=root.left && card.right<=root.right && card.top>=root.top && card.bottom<=root.bottom)
   assertEquals(cards.first().width,card.width,1f);assertEquals(cards.first().height,card.height,1f)
  }
  ui.onNodeWithTag("launch-open").assertIsDisplayed()
  val i=InstrumentationRegistry.getInstrumentation()
  var shot=i.uiAutomation.takeScreenshot();repeat(3) { if(shot==null) { android.os.SystemClock.sleep(250);shot=i.uiAutomation.takeScreenshot() } }
  val bitmap=checkNotNull(shot)
  val file=File(i.targetContext.getExternalFilesDir(null),"review-screens/$name.png");file.parentFile!!.mkdirs()
  try { file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) } } finally { bitmap.recycle() }
  ui.onNodeWithTag("launch-open").performClick();assertTrue(opened)
 }
 @Test fun portraitGreekLargeTextFourEqualCards()=check(1,false,1.3f,"splash-four-cards-el")
 @Test fun landscapeEnglishFourEqualCards()=check(0,true,1f,"splash-four-cards-landscape")
}
