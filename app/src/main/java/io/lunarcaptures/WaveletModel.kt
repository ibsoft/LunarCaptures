package io.lunarcaptures
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

class WaveletModel(app:Application):AndroidViewModel(app) {
 val store=WaveletStore(app)
 val recipe=MutableStateFlow(WaveletRecipe())
 val preview=MutableStateFlow<Bitmap?>(null)
 val original=MutableStateFlow<Bitmap?>(null)
 val saved=MutableStateFlow<WaveletEdit?>(null)
 val busy=MutableStateFlow(false)
 val previewing=MutableStateFlow(false)
 val error=MutableStateFlow(false)
 val exported=MutableStateFlow(false)
 private var master:StackResult?=null
 private var source:FloatImage?=null
 private var work:Job?=null
 private var previewJob:Job?=null
 private var workFlag=AtomicBoolean(false)
 private var previewFlag=AtomicBoolean(false)
 fun load(value:StackResult) {
  if(master?.runId==value.runId && source!=null) { if(preview.value==null) schedulePreview();return }
  cancel();master=value;source=null;preview.value=null;original.value=null;saved.value=null;error.value=false;busy.value=true;exported.value=false
  val flag=AtomicBoolean(false);workFlag=flag
  work=viewModelScope.launch {
   try {
    val (image,edit)=withContext(Dispatchers.IO) { FitsImage.readOwnImage(File(value.folder,"master.fits")) to store.load(value) }
    require(image.width>=3 && image.height>=3 && image.width==value.width && image.height==value.height)
    source=image;saved.value=edit;recipe.value=edit?.recipe ?: WaveletRecipe()
    original.value=withContext(Dispatchers.Default) { displayBitmap(reducedImage(image,256)) }
    schedulePreview()
   } catch(e:CancellationException) { throw e } catch(_:OutOfMemoryError) { error.value=true } catch(_:Exception) { error.value=true }
   finally { if(workFlag===flag) busy.value=false }
  }
 }
 fun change(value:WaveletRecipe) { if(busy.value) return;value.validate();recipe.value=value;schedulePreview() }
 private fun schedulePreview() {
  val image=source ?: return;val chosen=recipe.value
  previewFlag.set(true);previewJob?.cancel();val flag=AtomicBoolean(false);previewFlag=flag;previewing.value=true
  previewJob=viewModelScope.launch {
   try {
    delay(180)
    preview.value=withContext(Dispatchers.Default) {
     val small=reducedImage(image,256)
     val output=NativeWavelet.render(small.pixels,small.width,small.height,chosen.gains.toFloatArray(),chosen.thresholds.toFloatArray(),flag)
     displayBitmap(small.copy(pixels=output))
    }
   } catch(e:CancellationException) { throw e } catch(_:OutOfMemoryError) { error.value=true } catch(_:Exception) { error.value=true }
   finally { if(previewFlag===flag) previewing.value=false }
  }
 }
 fun apply() {
  if(busy.value) return
  val value=master ?: return;val image=source ?: return;val chosen=recipe.value
  previewFlag.set(true);previewJob?.cancel();workFlag.set(true);work?.cancel();val flag=AtomicBoolean(false);workFlag=flag
  busy.value=true;error.value=false;exported.value=false
  work=viewModelScope.launch {
   try { saved.value=withContext(Dispatchers.Default) { store.save(value,image,chosen,flag) } }
   catch(e:CancellationException) { throw e } catch(_:OutOfMemoryError) { error.value=true } catch(_:Exception) { error.value=true }
   finally { if(workFlag===flag) busy.value=false }
  }
 }
 fun export(uri:android.net.Uri) {
  if(busy.value) return
  val edit=saved.value ?: return
  busy.value=true;error.value=false;exported.value=false;val flag=AtomicBoolean(false);workFlag=flag
  work=viewModelScope.launch {
   try {
    withContext(Dispatchers.IO) { getApplication<Application>().contentResolver.openOutputStream(uri,"w")?.use { out -> File(edit.folder,"result.fits").inputStream().use { input -> copyBounded(input,out,40_000_000L) {} } } ?: error("export_destination") }
    exported.value=true
   } catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true }
   finally { if(workFlag===flag) busy.value=false }
  }
 }
 fun cancel() { workFlag.set(true);previewFlag.set(true);work?.cancel();previewJob?.cancel() }
 override fun onCleared() { cancel() }
}
