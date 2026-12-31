package io.lunarcaptures

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.*
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class StorageMigrationTest {
 private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
 @Test fun legacyDatabasePreservesUnicodeAndIdentity()=runBlocking {
  val name="migration-"+UUID.randomUUID()+".db"
  val file=context.getDatabasePath(name)
  file.parentFile!!.mkdirs()
  SQLiteDatabase.openOrCreateDatabase(file,null).use {
   it.execSQL("CREATE TABLE project(id INTEGER PRIMARY KEY, name TEXT NOT NULL, created INTEGER NOT NULL)")
   it.execSQL("INSERT INTO project VALUES(41,?,123456)",arrayOf("Σελήνη — Clavius 🌙"))
   it.version=1
  }
  try {
   ProjectDatabase.open(context,name).useDatabase { db ->
    assertEquals(Project(41,"Σελήνη — Clavius 🌙",123456),db.projects().find(41))
    val next=db.projects().insert(Project(name="Copernicus",created=234567))
    assertTrue(next>41)
   }
   ProjectDatabase.open(context,name).useDatabase { db ->
    assertEquals("Σελήνη — Clavius 🌙",db.projects().find(41)!!.name)
    assertEquals(2,db.projects().observe().first().size)
   }
  } finally { context.deleteDatabase(name) }
 }
 @Test fun preferencesMigrateOnceAndPersistEdits()=runBlocking {
  val name="preferences-"+UUID.randomUUID()
  val legacy=context.getSharedPreferences(name,Context.MODE_PRIVATE)
  assertTrue(legacy.edit().putInt("language",2).putInt("palette",5).commit())
  val file=File(context.cacheDir,"$name.preferences_pb")
  suspend fun openAndRead(edit:Boolean):DisplaySettings {
   val scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
   try {
    val store=PreferenceDataStoreFactory.create(
      migrations=listOf(SharedPreferencesMigration(context,name)),scope=scope,produceFile={file})
    val initial=DisplayPreferenceKeys.read(store.data.first())
    if(edit) store.edit { it[DisplayPreferenceKeys.language]=3 }
    return initial
   } finally { scope.coroutineContext[Job]!!.cancelAndJoin() }
  }
  try {
   assertEquals(DisplaySettings(2,5),openAndRead(true))
   assertEquals(DisplaySettings(3,5),openAndRead(false))
   assertFalse(legacy.contains("language"))
  } finally { file.delete();context.deleteSharedPreferences(name) }
 }
 @Test fun malformedDisplayValuesUseSafeDefaults() {
  val p=mutablePreferencesOf()
  p[DisplayPreferenceKeys.language]=999
  p[DisplayPreferenceKeys.palette]=-4
  assertEquals(DisplaySettings(),DisplayPreferenceKeys.read(p))
 }
}

private inline fun <T> ProjectDatabase.useDatabase(block:(ProjectDatabase)->T):T = try { block(this) } finally { close() }
