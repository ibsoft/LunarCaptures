package io.lunarcaptures

import android.app.Application
import androidx.datastore.preferences.core.edit
import android.database.sqlite.*
import android.hardware.camera2.CameraCharacteristics as C
import android.hardware.camera2.CameraManager
import android.media.MediaRecorder
import androidx.lifecycle.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class Lens(val id:String,val manual:Boolean,val iso:String?,val exposure:String?,
                val sizes:List<String>,val buffers:Long?)

class Studio(app:Application): AndroidViewModel(app) {
    var launchBrandingShown=false
    private val db=ProjectDatabase.get(app)
    private val preferences=app.studioPreferences
    val display=MutableStateFlow<DisplaySettings?>(null)
    val saving=MutableStateFlow(false)
    val projects=MutableStateFlow(emptyList<Project>())
    val cameras=MutableStateFlow<List<Lens>?>(null)
    val failure=MutableStateFlow(false)
    private val native=runCatching { System.loadLibrary("lunar") }.isSuccess
    private external fun bufferCount(bytes:Long,width:Int,height:Int):Long

    init {
        viewModelScope.launch {
            try { db.projects().observe().collect { rows -> projects.value=rows } }
            catch(e:CancellationException) { throw e }
            catch(e:Exception) { failure.value=true }
        }
        viewModelScope.launch {
            try { preferences.data.collect { display.value=DisplayPreferenceKeys.read(it) } }
            catch(e:CancellationException) { throw e }
            catch(e:Exception) { failure.value=true; display.value=DisplaySettings() }
        }
    }
    fun saveDisplay(language:Int?=null,palette:Int?=null)=viewModelScope.launch {
        require(language==null || language in 0..3)
        require(palette==null || palette in 0..6)
        try {
            preferences.edit {
                language?.let { value -> it[DisplayPreferenceKeys.language]=value }
                palette?.let { value -> it[DisplayPreferenceKeys.palette]=value }
            }
        } catch(e:CancellationException) { throw e }
          catch(e:Exception) { failure.value=true }
    }
    fun refresh(name:String,onSaved:()->Unit) {
        val clean=name.trim()
        if(clean.isEmpty() || clean.length>100 || saving.value) return
        saving.value=true
        viewModelScope.launch {
            try {
                db.projects().insert(Project(name=clean,created=System.currentTimeMillis()))
                failure.value=false
                onSaved()
            } catch(e:CancellationException) { throw e }
              catch(e:Exception) { failure.value=true }
            finally { saving.value=false }
        }
    }
    fun deleteSession(id:Long) {
        if(saving.value) return
        saving.value=true
        viewModelScope.launch {
            try { db.deleteSession(id);failure.value=false }
            catch(e:CancellationException) { throw e }
            catch(_:Exception) { failure.value=true }
            finally { saving.value=false }
        }
    }
    fun inspect() = viewModelScope.launch(Dispatchers.IO) {
        val manager=getApplication<Application>().getSystemService(CameraManager::class.java)
        cameras.value=runCatching {
            manager.cameraIdList.mapNotNull { id ->
                runCatching {
                    val c=manager.getCameraCharacteristics(id)
                    val sizes=c.get(C.SCALER_STREAM_CONFIGURATION_MAP)?.getOutputSizes(MediaRecorder::class.java)
                        ?.sortedByDescending { it.width.toLong()*it.height }.orEmpty()
                    Lens(id,c.get(C.REQUEST_AVAILABLE_CAPABILITIES)?.contains(C.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR)==true,
                        c.get(C.SENSOR_INFO_SENSITIVITY_RANGE)?.toString(),
                        c.get(C.SENSOR_INFO_EXPOSURE_TIME_RANGE)?.toString(),
                        sizes.map { it.toString() },sizes.firstOrNull()?.takeIf { native }?.let {
                            bufferCount(268435456L,it.width,it.height)
                        })
                }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }
}
