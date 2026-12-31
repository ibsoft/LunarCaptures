package io.lunarcaptures

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

data class AnalysisProgress(val frames:Int=0,val fraction:Float=0f)
class ProcessingModel(app:Application):AndroidViewModel(app) {
 val library=CaptureLibrary(app)
 val store=AnalysisStore(File(app.filesDir,"analysis"))
 val stackStore=StackStore(app,store)
 val master=MutableStateFlow<StackResult?>(null)
 val exported=MutableStateFlow(false)
 fun stack(radius:Int) {
  if(busy.value) return
  val clip=selected.value ?: return;val analysis=report.value ?: return;val choice=selection.value
  job?.cancel();busy.value=true;error.value=false;operation.value=3;progress.value=AnalysisProgress()
  job=viewModelScope.launch {
   try { master.value=withContext(Dispatchers.Default) { stackStore.stack(clip,library.resolve(clip),analysis,choice,radius) { count,fraction -> progress.value=AnalysisProgress(count,fraction) } } }
   catch(e:CancellationException) { throw e } catch(_:OutOfMemoryError) { error.value=true } catch(_:Exception) { error.value=true }
   finally { busy.value=false }
  }
 }
 fun exportMaster(uri:android.net.Uri) {
  if(busy.value) return
  val result=master.value ?: return
  busy.value=true;error.value=false;exported.value=false;operation.value=4
  job=viewModelScope.launch {
   try {
    withContext(Dispatchers.IO) {
     getApplication<Application>().contentResolver.openOutputStream(uri,"w")?.use { out -> File(result.folder,"master.fits").inputStream().use { input -> copyBounded(input,out,1_073_741_824L) {} } } ?: error("export_destination")
    }
    exported.value=true
   } catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true }
   finally { busy.value=false }
  }
 }
 val clips=library.clips.catch { error.value=true;emit(emptyList()) }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val selection=MutableStateFlow(FrameSelection())
 private val selectionMutex=Mutex()
 fun changeSelection(value:FrameSelection,persist:Boolean=true) {
  val current=report.value ?: return
  value.indices(current);selection.value=value
  if(persist) viewModelScope.launch {
   try { withContext(Dispatchers.IO) { selectionMutex.withLock { if(report.value?.runId==current.runId) store.writeSelection(current,value) } } }
   catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true }
  }
 }
 val selected=MutableStateFlow<Clip?>(null)
 val report=MutableStateFlow<AnalysisReport?>(null)
 val busy=MutableStateFlow(false)
 val progress=MutableStateFlow(AnalysisProgress())
 val error=MutableStateFlow(false)
 val operation=MutableStateFlow(0)
 fun importVideo(uri:android.net.Uri) {
  if(busy.value) return
  job?.cancel();busy.value=true;error.value=false;operation.value=1;progress.value=AnalysisProgress()
  job=viewModelScope.launch {
   try {
    val clip=withContext(Dispatchers.IO) { library.importVideo(getApplication<Application>().contentResolver,uri) { bytes -> progress.value=AnalysisProgress((bytes/1048576).toInt(),0f) } }
    selected.value=clip;report.value=null;master.value=null;exported.value=false;inspected.value=null;inspectedIndex.value=null
   } catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true }
   finally { busy.value=false }
  }
 }
 val inspected=MutableStateFlow<android.graphics.Bitmap?>(null)
 val inspectedIndex=MutableStateFlow<Int?>(null)
 fun inspect(index:Int) {
  if(busy.value) return
  val clip=selected.value ?: return
  job?.cancel();busy.value=true;error.value=false;operation.value=2
  job=viewModelScope.launch {
   val preview=File(getApplication<Application>().cacheDir,"inspect-${java.util.UUID.randomUUID()}.png")
   try {
    val bitmap=withContext(Dispatchers.Default) {
     val frame=FrameDecoder().extract(library.resolve(clip),index)
     store.writePreview(preview,frame.pixels,frame.width,frame.height,clip.rotation)
     android.graphics.BitmapFactory.decodeFile(preview.absolutePath)
    }
    inspected.value=bitmap;inspectedIndex.value=index
   } catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true }
   finally { preview.delete();busy.value=false }
  }
 }

 private var job:Job?=null
 fun select(clip:Clip) {
  if(busy.value) return
  job?.cancel();operation.value=0;selected.value=clip;report.value=null;master.value=null;exported.value=false;error.value=false;inspected.value=null;inspectedIndex.value=null
  job=viewModelScope.launch {
   try {
    val (value,choice,stack)=withContext(Dispatchers.IO) { val saved=store.load(clip.id);Triple(saved,saved?.let(store::readSelection) ?: FrameSelection(),saved?.let(stackStore::load)) }
    if(selected.value?.id==clip.id) { report.value=value;selection.value=choice;master.value=stack }
   }
   catch(e:CancellationException) { throw e } catch(_:Exception) { error.value=true }
  }
 }
 fun analyze() {
  if(busy.value) return
  val clip=selected.value ?: return
  job?.cancel();busy.value=true;error.value=false;operation.value=0;progress.value=AnalysisProgress()
  job=viewModelScope.launch {
   try { report.value=withContext(Dispatchers.Default) { store.analyze(clip,library.resolve(clip)) { count,fraction -> progress.value=AnalysisProgress(count,fraction) } };selection.value=FrameSelection();master.value=null }
   catch(e:CancellationException) { throw e }
   catch(_:OutOfMemoryError) { error.value=true }
   catch(_:Exception) { error.value=true }
   finally { busy.value=false }
  }
 }
 suspend fun forgetClip(id:String) {
  if(selected.value?.id!=id) return
  selected.value=null;report.value=null;master.value=null;inspected.value=null;inspectedIndex.value=null;exported.value=false
  job?.cancelAndJoin()
  selectionMutex.withLock { selection.value=FrameSelection() }
 }
 fun cancel() { job?.cancel() }
}
