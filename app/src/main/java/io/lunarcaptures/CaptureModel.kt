package io.lunarcaptures

import android.app.Application
import android.hardware.camera2.CameraCharacteristics as C
import android.hardware.camera2.CameraManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class SensorLimits(val isoMin:Int,val isoMax:Int,val exposureMin:Long,val exposureMax:Long,val manual:Boolean,val focusMax:Float)
class CaptureModel(app:Application):AndroidViewModel(app) {
 val library=CaptureLibrary(app)
 val engine=CameraCapture(app,library)
 val deleting=MutableStateFlow(false)
 val deleteFailed=MutableStateFlow(false)
 val unrecovered=MutableStateFlow(0)
 init {
  val previousFiles=library.directory.listFiles()?.filter { it.extension=="mp4" }.orEmpty()
  viewModelScope.launch { try { unrecovered.value=withContext(Dispatchers.IO) { library.recover(previousFiles) } } catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true } }
 }
 val clips=library.clips.catch { error.value=true;emit(emptyList()) }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val projects=ProjectDatabase.get(app).projects().observe().catch { error.value=true;emit(emptyList()) }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val modes=MutableStateFlow<List<CaptureMode>>(emptyList())
 val limits=MutableStateFlow<Map<String,SensorLimits>>(emptyMap())
 val loading=MutableStateFlow(false)
 val error=MutableStateFlow(false)
 fun loadModes()=viewModelScope.launch {
  loading.value=true;error.value=false
  try {
   val result=withContext(Dispatchers.IO) {
    val modes=CaptureCapabilities.enumerate(getApplication())
    val manager=getApplication<Application>().getSystemService(CameraManager::class.java)
    modes.map { it.cameraId }.distinct().associateWith { id ->
     val c=manager.getCameraCharacteristics(id)
     val iso=c.get(C.SENSOR_INFO_SENSITIVITY_RANGE)
     val exp=c.get(C.SENSOR_INFO_EXPOSURE_TIME_RANGE)
     val manual=c.get(C.REQUEST_AVAILABLE_CAPABILITIES)?.contains(C.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR)==true && iso!=null && exp!=null
     val focus=if(c.get(C.CONTROL_AF_AVAILABLE_MODES)?.contains(C.CONTROL_AF_MODE_OFF)==true) c.get(C.LENS_INFO_MINIMUM_FOCUS_DISTANCE) ?: 0f else 0f
     SensorLimits(iso?.lower ?: 100,iso?.upper ?: 100,exp?.lower ?: 1,exp?.upper ?: 1,manual,focus)
    } to modes
   }
   limits.value=result.first;modes.value=result.second
   if(result.second.isEmpty()) error.value=true
  } catch(e:CancellationException) { throw e }
    catch(e:Exception) { error.value=true }
  finally { loading.value=false }
 }
 fun deleteClip(clip:Clip,beforeDelete:suspend ()->Unit) {
  if(deleting.value) return
  deleting.value=true;deleteFailed.value=false
  viewModelScope.launch {
   try { beforeDelete();withContext(Dispatchers.IO) { library.delete(clip) } }
   catch(e:CancellationException) { throw e }
   catch(_:Exception) { deleteFailed.value=true }
   finally { deleting.value=false }
  }
 }
 override fun onCleared() { engine.release() }
}
