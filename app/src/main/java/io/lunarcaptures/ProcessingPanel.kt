package io.lunarcaptures

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.*

internal val processingWords=listOf(
 listOf("Processing","Frame analysis","Choose a recording","Record a video in Camera to begin.","Analyze frames","Cancel","Decoding frames","Analysis could not finish. The source recording is unchanged. This path requires supported 8-bit SDR video, enough memory and a readable video track.","Relative sharpness","Best frames","Selected","Frame","Best-frame preview · decoded luminance","Luminance histogram","Noise and compression can raise sharpness scores. Compare frames from this recording only; these scores do not measure atmospheric seeing.","Mean Y","Bright pixels","Unknown Y range","Limited Y range (16–235)","Full Y range (0–255)","Saved locally · originals preserved","8-bit decoded Y · not sensor RAW","Reference frame","All frames have zero Laplacian variance; this recording has no measured edge contrast for ranking.","Use an existing saved analysis or analyze again. Processing is cancellable; keep the app open.","Laplacian variance","Sobel energy"),
 listOf("Επεξεργασία","Ανάλυση καρέ","Επιλογή εγγραφής","Γράψε ένα βίντεο στην Κάμερα για να ξεκινήσεις.","Ανάλυση καρέ","Ακύρωση","Αποκωδικοποίηση καρέ","Η ανάλυση δεν ολοκληρώθηκε. Το αρχικό βίντεο δεν άλλαξε. Απαιτείται υποστηριζόμενο βίντεο SDR 8 bit, επαρκής μνήμη και αναγνώσιμο ίχνος βίντεο.","Σχετική οξύτητα","Καλύτερα καρέ","Επιλεγμένα","Καρέ","Προεπισκόπηση καλύτερου καρέ · αποκωδικοποιημένη φωτεινότητα","Ιστόγραμμα φωτεινότητας","Ο θόρυβος και η συμπίεση μπορούν να αυξήσουν τη βαθμολογία. Σύγκρινε καρέ μόνο από αυτή την εγγραφή· οι τιμές δεν μετρούν το ατμοσφαιρικό seeing.","Μέση τιμή Y","Φωτεινά εικονοστοιχεία","Άγνωστο εύρος Y","Περιορισμένο εύρος Y (16–235)","Πλήρες εύρος Y (0–255)","Τοπική αποθήκευση · τα πρωτότυπα διατηρούνται","Αποκωδικοποιημένο Y 8 bit · όχι RAW αισθητήρα","Καρέ αναφοράς","Όλα τα καρέ έχουν μηδενική διακύμανση Laplacian· δεν υπάρχει μετρημένη αντίθεση ακμών για κατάταξη.","Άνοιξε αποθηκευμένη ανάλυση ή επανάλαβέ την. Η επεξεργασία ακυρώνεται· κράτησε την εφαρμογή ανοιχτή.","Διακύμανση Laplacian","Ενέργεια Sobel"),
 listOf("Procesado","Análisis de fotogramas","Elegir grabación","Graba un vídeo en Cámara para empezar.","Analizar fotogramas","Cancelar","Decodificando fotogramas","El análisis no terminó. El vídeo original no cambió. Se necesita vídeo SDR de 8 bits compatible, memoria suficiente y una pista legible.","Nitidez relativa","Mejores fotogramas","Seleccionados","Fotograma","Vista del mejor fotograma · luminancia decodificada","Histograma de luminancia","El ruido y la compresión pueden elevar las puntuaciones. Compara solo fotogramas de esta grabación; las puntuaciones no miden el seeing atmosférico.","Media Y","Píxeles brillantes","Rango Y desconocido","Rango Y limitado (16–235)","Rango Y completo (0–255)","Guardado local · originales conservados","Y decodificado de 8 bits · no es RAW del sensor","Fotograma de referencia","Todos los fotogramas tienen varianza laplaciana nula; no hay contraste de bordes medido para clasificarlos.","Abre un análisis guardado o repítelo. Puedes cancelar el proceso; mantén abierta la aplicación.","Varianza laplaciana","Energía Sobel")
)
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun ProcessingPanel(language:Int,model:ProcessingModel=viewModel()) {
 val s=processingWords[language]
 val clips by model.clips.collectAsState();val selected by model.selected.collectAsState();val report by model.report.collectAsState()
 val busy by model.busy.collectAsState();val progress by model.progress.collectAsState();val error by model.error.collectAsState()
 var expanded by remember { mutableStateOf(false) }
 val importPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(model::importVideo) }
 Text(s[1],style=MaterialTheme.typography.titleLarge)
 OutlinedButton({importPicker.launch(arrayOf("video/*"))},enabled=!busy,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) {
  Text(listOf("Import video · local copy","Εισαγωγή βίντεο · τοπικό αντίγραφο","Importar vídeo · copia local")[language])
 }

 if(clips.isEmpty()) { Text(s[3],style=MaterialTheme.typography.bodyMedium);if(busy) TextButton({model.cancel()}) { Text(s[5]) } }
 else {
  Box {
   OutlinedButton({expanded=true},enabled=!busy,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) {
    Text(selected?.let { formatClipDate(it.created,language)+" · ${it.width}×${it.height}" } ?: s[2])
   }
   DropdownMenu(expanded,{expanded=false},modifier=Modifier.heightIn(max=320.dp)) {
    clips.forEach { clip -> DropdownMenuItem(text={Text(formatClipDate(clip.created,language)+" · ${clip.width}×${clip.height}")},onClick={model.select(clip);expanded=false}) }
   }
  }
  Text(s[24],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
  Button({if(busy) model.cancel() else model.analyze()},enabled=busy || selected!=null,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) { Text(if(busy) s[5] else s[4]) }
 }
 if(busy) {
  LinearProgressIndicator(progress={progress.fraction},modifier=Modifier.fillMaxWidth())
  val operation by model.operation.collectAsState()
  val stateText=when(operation) {
   1 -> listOf("Importing","Εισαγωγή","Importando")[language]+" · ${progress.frames} MiB"
   2 -> listOf("Reading selected frame","Ανάγνωση επιλεγμένου καρέ","Leyendo fotograma seleccionado")[language]
   3 -> listOf("Registering and stacking","Ευθυγράμμιση και στοίβαξη","Alineando y apilando")[language]+" · ${progress.frames}"
   4 -> listOf("Exporting master","Εξαγωγή αρχικής στοίβας","Exportando imagen maestra")[language]
   else -> "${s[6]} · ${progress.frames}"
  }
  Text(stateText,style=MaterialTheme.typography.labelMedium)
 }
 if(error) {
  val operation by model.operation.collectAsState()
  val failure=when(operation) {
   1 -> listOf("Import failed. Choose a readable video up to 1 GiB, 4K UHD and 20,000 frames; check available storage. The source file is unchanged.","Η εισαγωγή απέτυχε. Επίλεξε αναγνώσιμο βίντεο έως 1 GiB, 4K UHD και 20.000 καρέ· έλεγξε τον χώρο. Το πρωτότυπο δεν άλλαξε.","La importación falló. Elige vídeo legible de hasta 1 GiB, 4K UHD y 20.000 fotogramas; comprueba el espacio. El original no cambió.")[language]
   3 -> listOf("Stacking failed. At least two selected frames must align reliably within the search radius. Check memory, storage and whether the source changed; the original is preserved.","Η στοίβαξη απέτυχε. Χρειάζονται τουλάχιστον δύο καρέ με αξιόπιστη ευθυγράμμιση εντός της ακτίνας αναζήτησης. Έλεγξε μνήμη, χώρο και τυχόν αλλαγή της πηγής· το πρωτότυπο διατηρείται.","El apilado falló. Deben alinearse al menos dos fotogramas dentro del radio. Comprueba memoria, espacio y cambios en la fuente; el original se conserva.")[language]
   4 -> listOf("Export failed. Check the destination and free space. The local master is unchanged; the destination may contain an incomplete copy.","Η εξαγωγή απέτυχε. Έλεγξε τον προορισμό και τον χώρο. Η τοπική στοίβα δεν άλλαξε· ενδέχεται να υπάρχει ατελές αντίγραφο στον προορισμό.","La exportación falló. Comprueba el destino y el espacio. El original local no cambió; el destino puede contener una copia incompleta.")[language]
   else -> s[7]
  }
  Text(failure,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
 }
 report?.let { result ->
  key(result.runId) {
   val choice by model.selection.collectAsState()
   val percent=choice.percent
   var cursor by rememberSaveable { mutableIntStateOf(result.bestIndex) }
   val keep=remember(percent,result) { result.selected(percent) }
   val kept=remember(choice,result) { choice.indices(result) }
   val maximum=result.scores.maxOf { it.laplacian }
   Text(s[8],style=MaterialTheme.typography.titleMedium)
   QualityGraph(result,keep.last().laplacian,cursor,maximum,s[8],kept)
   Text("0 — ${result.scores.lastIndex} · ${s[11]}",style=MaterialTheme.typography.labelSmall)
   FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
    listOf(1,5,10,25,50,75,100).forEach { n -> FilterChip(percent==n,{model.changeSelection(choice.copy(percent=n))},label={Text("$n%")}) }
   }
   Text("${s[9]} $percent% · ${s[10]} ${kept.size}/${result.scores.size}",style=MaterialTheme.typography.labelLarge)
   Slider(percent.toFloat(),{model.changeSelection(choice.copy(percent=it.roundToInt()),persist=false)},onValueChangeFinished={model.changeSelection(model.selection.value)},valueRange=1f..100f,steps=98,modifier=Modifier.semantics { contentDescription=s[9] })
   StackPanel(language,model,kept.size,busy)
   if(maximum==0.0) Text(s[23],style=MaterialTheme.typography.bodySmall)
   val frame=result.scores[cursor.coerceIn(result.scores.indices)]
   Text("${s[11]} ${frame.index} · ${String.format(Locale.ROOT,"%.3f",frame.timestampUs/1e6)} s",style=MaterialTheme.typography.titleSmall)
   if(result.scores.size>1) Slider(cursor.toFloat(),{cursor=it.roundToInt()},valueRange=0f..result.scores.lastIndex.toFloat(),modifier=Modifier.semantics { contentDescription=s[11] })
   Text("${s[25]} ${String.format(Locale.ROOT,"%.2f",frame.laplacian)} · ${s[26]} ${String.format(Locale.ROOT,"%.2f",frame.tenengrad)}",style=MaterialTheme.typography.bodySmall)
   Text("${s[15]} ${String.format(Locale.ROOT,"%.1f",frame.mean)} · ${s[16]} ${String.format(Locale.ROOT,"%.2f",frame.brightFraction*100)}%",style=MaterialTheme.typography.bodySmall)
   Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
    Checkbox(cursor in kept,{model.changeSelection(choice.override(cursor,it))})
    Text(listOf("Include this frame","Συμπερίληψη αυτού του καρέ","Incluir este fotograma")[language],style=MaterialTheme.typography.bodyMedium)
   }
   if(choice.included.isNotEmpty() || choice.excluded.isNotEmpty()) TextButton({model.changeSelection(choice.copy(included=emptySet(),excluded=emptySet()))}) {
    Text(listOf("Reset manual choices","Επαναφορά χειροκίνητων επιλογών","Restablecer selección manual")[language])
   }
   OutlinedButton({model.inspect(cursor)},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(listOf("Inspect this frame","Προβολή αυτού του καρέ","Ver este fotograma")[language]) }
   val inspected by model.inspected.collectAsState();val inspectedIndex by model.inspectedIndex.collectAsState()
   inspected?.let {
    Text("${s[11]} $inspectedIndex · ${s[21]}",style=MaterialTheme.typography.labelMedium)
    InspectableImage(it.asImageBitmap(),"${s[11]} $inspectedIndex",language,Modifier.fillMaxWidth().height(220.dp).testTag("inspected-frame"))
   }
   Text(s[12]+" · ${s[11]} ${result.bestIndex}",style=MaterialTheme.typography.titleSmall)
   val bitmap by produceState<ImageBitmap?>(null,result.runId) {
    value=withContext(Dispatchers.IO) { BitmapFactory.decodeFile(File(model.store.runDirectory(result),"preview.png").absolutePath)?.asImageBitmap() }
   }
   bitmap?.let { InspectableImage(it,s[12],language,Modifier.fillMaxWidth().height(220.dp).testTag("analysis-reference")) }
   Text(s[13]+" · ${s[11]} ${result.bestIndex}",style=MaterialTheme.typography.titleSmall)
   val color=MaterialTheme.colorScheme.primary
   Canvas(Modifier.fillMaxWidth().height(80.dp).semantics { contentDescription=s[13] }) {
    val max=result.histogram.maxOrNull()?.coerceAtLeast(1) ?: 1
    result.histogram.forEachIndexed { i,n -> drawLine(color,Offset(size.width*i/256,size.height),Offset(size.width*i/256,size.height*(1-n.toFloat()/max)),max(1f,size.width/256)) }
   }
   Text(s[when(result.colorRange) { android.media.MediaFormat.COLOR_RANGE_LIMITED->18;android.media.MediaFormat.COLOR_RANGE_FULL->19;else->17 }],style=MaterialTheme.typography.labelSmall)
   Text(s[14],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   Text(s[21]+" · "+s[20],style=MaterialTheme.typography.labelSmall)
  }
 }
}
@Composable private fun QualityGraph(report:AnalysisReport,threshold:Double,cursor:Int,maximum:Double,label:String,kept:Set<Int>) {
 val color=MaterialTheme.colorScheme.primary;val secondary=MaterialTheme.colorScheme.onSurfaceVariant
 Canvas(Modifier.fillMaxWidth().height(160.dp).background(MaterialTheme.colorScheme.surface,RoundedCornerShape(12.dp)).padding(8.dp).testTag("quality-graph").semantics { contentDescription=label }) {
  val denominator=maximum.takeIf { it>0 } ?: 1.0
  val path=Path()
  report.scores.forEachIndexed { i,q ->
   val x=size.width*i/(report.scores.size-1).coerceAtLeast(1);val y=size.height*(1-q.laplacian/denominator).toFloat()
   if(i==0) path.moveTo(x,y) else path.lineTo(x,y)
  }
  drawPath(path,color,style=androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
  report.scores.forEach { q -> val x=size.width*q.index/(report.scores.size-1).coerceAtLeast(1);drawLine(if(q.index in kept) color else secondary.copy(alpha=.35f),Offset(x,size.height-4.dp.toPx()),Offset(x,size.height),1.dp.toPx()) }
  val thresholdY=size.height*(1-threshold/denominator).toFloat()
  drawLine(secondary.copy(alpha=.6f),Offset(0f,thresholdY),Offset(size.width,thresholdY),1.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(6f,6f)))
  val x=size.width*cursor/(report.scores.size-1).coerceAtLeast(1)
  drawLine(color.copy(alpha=.6f),Offset(x,0f),Offset(x,size.height),1.dp.toPx())
 }
}

internal fun formatClipDate(time:Long,language:Int)=java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT,java.util.Locale(listOf("en","el","es")[language])).format(java.util.Date(time))
