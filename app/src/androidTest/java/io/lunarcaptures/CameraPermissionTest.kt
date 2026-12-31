package io.lunarcaptures

import android.Manifest
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.Rule
import org.junit.Test

class CameraPermissionTest {
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 private fun find(node:AccessibilityNodeInfo?,id:String):AccessibilityNodeInfo? {
  if(node==null) return null
  if(node.viewIdResourceName==id) return node
  for(i in 0 until node.childCount) find(node.getChild(i),id)?.let { return it }
  return null
 }
 @Before fun awaitSettings() {
  prepareTestAppearance()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Projects").fetchSemanticsNodes().isNotEmpty() }
 }
 @After fun resetAppearance() { prepareTestAppearance();ui.waitForIdle() }
 @Test fun denialRetryAndReportedCapabilities() {
  val instrumentation=InstrumentationRegistry.getInstrumentation()
  val automation=instrumentation.uiAutomation
  ui.onNodeWithText("Camera",useUnmergedTree=true).performClick()
  ui.onNodeWithText("Read camera capabilities").performScrollTo().performClick()
  var deny:AccessibilityNodeInfo?=null
  val end=SystemClock.elapsedRealtime()+10000
  while(deny==null && SystemClock.elapsedRealtime()<end) {
   deny=find(automation.rootInActiveWindow,"com.android.permissioncontroller:id/permission_deny_button")
   if(deny==null) SystemClock.sleep(100)
  }
  assertNotNull("Camera permission dialog must appear",deny)
  assertTrue(deny!!.performAction(AccessibilityNodeInfo.ACTION_CLICK))
  ui.onNodeWithText("Allow camera access to inspect sensors").performScrollTo().assertIsDisplayed()
  automation.grantRuntimePermission("io.lunarcaptures",Manifest.permission.CAMERA)
  ui.onNodeWithText("Read camera capabilities").performScrollTo().performClick()
  val manager=instrumentation.targetContext.getSystemService(CameraManager::class.java)
  assertTrue(manager.cameraIdList.isNotEmpty())
  val first=manager.cameraIdList.first()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Camera $first").fetchSemanticsNodes().isNotEmpty() }
  val c=manager.getCameraCharacteristics(first)
  val manual=c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR)==true
  ui.onAllNodesWithText("Manual exposure · "+if(manual) "Yes" else "No").onFirst().assertExists()
  c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)?.let { ui.onAllNodesWithText("ISO $it").onFirst().assertExists() }
  ui.activityRule.scenario.recreate()
  ui.onNodeWithText("Camera $first").assertExists()
 }
}
