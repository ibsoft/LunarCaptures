package io.lunarcaptures

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.*

@Entity(tableName="project")
data class Project(@PrimaryKey(autoGenerate=true) val id:Long=0, val name:String, val created:Long)

@Dao
interface ProjectDao {
 @Query("SELECT * FROM project ORDER BY id DESC") fun observe(): Flow<List<Project>>
 @Insert suspend fun insert(project:Project):Long
 @Query("SELECT * FROM project WHERE id=:id") suspend fun find(id:Long):Project?
 @Query("DELETE FROM project WHERE id=:id") suspend fun delete(id:Long)
}

@Entity(tableName="deleted_clip")
data class DeletedClip(@PrimaryKey val id:String,val created:Long)
@Dao interface DeletionDao {
 @Query("SELECT * FROM deleted_clip") suspend fun all():List<DeletedClip>
 @Query("SELECT COUNT(*) FROM deleted_clip WHERE id=:id") suspend fun contains(id:String):Int
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insert(value:DeletedClip)
}

@Database(entities=[Project::class,Clip::class,DeletedClip::class],version=4,exportSchema=true)
abstract class ProjectDatabase:RoomDatabase() {
 abstract fun projects():ProjectDao
 abstract fun clips():ClipDao
 abstract fun deletions():DeletionDao
 suspend fun deleteSession(id:Long)=withTransaction { clips().detachSession(id);projects().delete(id) }
 companion object {
  val MIGRATION_1_2=object:Migration(1,2) {
   override fun migrate(db:SupportSQLiteDatabase) {
    db.execSQL("CREATE TABLE project_new (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, created INTEGER NOT NULL)")
    db.execSQL("INSERT INTO project_new (id,name,created) SELECT id,name,created FROM project")
    db.execSQL("DROP TABLE project")
    db.execSQL("ALTER TABLE project_new RENAME TO project")
   }
  }
  val MIGRATION_2_3=object:Migration(2,3) {
   override fun migrate(db:SupportSQLiteDatabase) {
    db.execSQL("CREATE TABLE clip (id TEXT NOT NULL PRIMARY KEY, fileName TEXT NOT NULL, created INTEGER NOT NULL, durationUs INTEGER NOT NULL, width INTEGER NOT NULL, height INTEGER NOT NULL, rotation INTEGER NOT NULL, codec TEXT NOT NULL, requestedFps INTEGER NOT NULL, frames INTEGER NOT NULL, bytes INTEGER NOT NULL, cameraId TEXT NOT NULL, projectId INTEGER, FOREIGN KEY(projectId) REFERENCES project(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
    db.execSQL("CREATE INDEX index_clip_projectId ON clip(projectId)")
   }
  }
  val MIGRATION_3_4=object:Migration(3,4) { override fun migrate(db:SupportSQLiteDatabase) { db.execSQL("CREATE TABLE deleted_clip (id TEXT NOT NULL PRIMARY KEY, created INTEGER NOT NULL)") } }
  @Volatile private var instance:ProjectDatabase?=null
  fun get(context:Context):ProjectDatabase=instance ?: synchronized(this) {
   instance ?: open(context,"projects.db").also { instance=it }
  }
  fun open(context:Context,name:String)=Room.databaseBuilder(context.applicationContext,ProjectDatabase::class.java,name)
   .addMigrations(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4).build()
 }
}

val Context.studioPreferences by preferencesDataStore(
 name="studio_settings",produceMigrations={ context -> listOf(SharedPreferencesMigration(context,"MainActivity")) }
)
data class DisplaySettings(val language:Int=0,val palette:Int=0)
object DisplayPreferenceKeys {
 val language=intPreferencesKey("language")
 val palette=intPreferencesKey("palette")
 fun read(p:Preferences)=DisplaySettings(
  (p.asMap()[language] as? Int)?.takeIf { it in 0..3 } ?: 0,
  (p.asMap()[palette] as? Int)?.takeIf { it in 0..6 } ?: 0
 )
}
