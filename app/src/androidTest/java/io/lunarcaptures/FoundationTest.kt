package io.lunarcaptures

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoundationTest {
 @get:Rule val ui = createAndroidComposeRule<MainActivity>()
 @Before fun awaitSettings() {
  prepareTestAppearance()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Projects").fetchSemanticsNodes().isNotEmpty() }
 }
 @After fun resetAppearance() { prepareTestAppearance();ui.waitForIdle() }
 @Test fun sessionSurvivesRecreation() {
  val title="Σελήνη · emulator "+System.nanoTime()
  ui.onNodeWithText("Create session").assertIsNotEnabled()
  ui.onNodeWithText("Session name").performScrollTo().performTextInput(title)
  ui.onNodeWithText("Create session").performScrollTo().performClick()
  ui.waitUntil(10000) { ui.onAllNodes(hasText(title) and !hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
  ui.activityRule.scenario.recreate()
  ui.waitUntil(10000) { ui.onAllNodes(hasText(title) and !hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
  ui.onNode(hasText(title) and !hasSetTextAction()).performScrollTo().assertIsDisplayed()
 }
 @Test fun languagesAndThemeSurviveRecreation() {
  ui.onNodeWithText("Settings").performClick()
  ui.onNodeWithText("Ελληνικά").performClick()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Ρυθμίσεις").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Ρυθμίσεις").assertIsDisplayed()
  ui.onNodeWithText("Español").performClick()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Ajustes").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Ajustes").assertIsDisplayed()
  ui.onNodeWithText("Rojo observatorio").performScrollTo().performClick()
  ui.waitUntil(10000) { ui.onAllNodes(hasText("Rojo observatorio") and isSelected()).fetchSemanticsNodes().isNotEmpty() }
  ui.activityRule.scenario.recreate()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Ajustes").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Ajustes").assertIsDisplayed()
  ui.waitUntil(10000) { ui.onAllNodes(hasText("Rojo observatorio") and isSelected()).fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Rojo observatorio").performScrollTo().assertIsSelected()
  ui.onNodeWithText("English").performScrollTo().performClick()
  ui.waitUntil(10000) { ui.onAllNodesWithText("Lunar Silver").fetchSemanticsNodes().isNotEmpty() }
  ui.onNodeWithText("Lunar Silver").performScrollTo().performClick()
 }
}
