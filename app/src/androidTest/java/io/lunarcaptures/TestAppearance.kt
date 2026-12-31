package io.lunarcaptures

import androidx.datastore.preferences.core.edit
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking

// Emulator UI fixtures deliberately use English/Silver; no session data is cleared.
internal fun prepareTestAppearance() { runBlocking {
 InstrumentationRegistry.getInstrumentation().targetContext.studioPreferences.edit {
  it[DisplayPreferenceKeys.language]=1
  it[DisplayPreferenceKeys.palette]=0
 }
} }
