package io.lunarcaptures
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

internal val waveletWords=listOf(
 listOf("Wavelet Studio","Layer","Gain","Soft threshold · Y units","Reset","Apply at full resolution","Cancel","Close","Before","After","Approximate reduced preview · pixel scales differ at full resolution. The six B3-spline layers enhance or suppress existing detail; strong settings can amplify noise and ringing.","New edit saved; master preserved","Export edited FITS","Exported","Processing could not finish. Check available memory, storage and the source master.","Preview clips values outside 0–255. Floating FITS retains them.","Saved preview clipping","Original","Gentle detail","Noise reduction"),
 listOf("Εργαστήριο κυματιδίων","Επίπεδο","Ενίσχυση","Ήπιο κατώφλι · μονάδες Y","Επαναφορά","Εφαρμογή στην πλήρη ανάλυση","Ακύρωση","Κλείσιμο","Πριν","Μετά","Προσεγγιστική προεπισκόπηση μειωμένης ανάλυσης· οι κλίμακες αλλάζουν στην πλήρη ανάλυση. Τα έξι επίπεδα B3-spline ενισχύουν ή μειώνουν υπάρχουσες λεπτομέρειες· έντονες ρυθμίσεις ενισχύουν θόρυβο και τεχνουργήματα.","Αποθηκεύτηκε νέα έκδοση· η αρχική στοίβα διατηρήθηκε","Εξαγωγή επεξεργασμένου FITS","Εξήχθη","Η επεξεργασία δεν ολοκληρώθηκε. Ελέγξτε τη μνήμη, τον διαθέσιμο χώρο και την αρχική στοίβα.","Η προεπισκόπηση περιορίζει τιμές εκτός 0–255. Το FITS κινητής υποδιαστολής τις διατηρεί.","Περιορισμένες τιμές προεπισκόπησης","Αρχική","Ήπια λεπτομέρεια","Μείωση θορύβου"),
 listOf("Estudio de ondículas","Capa","Ganancia","Umbral suave · unidades Y","Restablecer","Aplicar a resolución completa","Cancelar","Cerrar","Antes","Después","Vista reducida aproximada; las escalas cambian a resolución completa. Las seis capas B3-spline realzan o atenúan detalles existentes; los ajustes intensos amplifican ruido y halos.","Nueva edición guardada; original conservado","Exportar FITS editado","Exportado","El proceso no terminó. Comprueba memoria, almacenamiento y la imagen maestra.","La vista limita valores fuera de 0–255. El FITS flotante los conserva.","Recorte de valores en la vista guardada","Original","Detalle suave","Reducción de ruido")
)
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun WaveletPanel(master:StackResult,language:Int,onClose:()->Unit,model:WaveletModel=viewModel()) {
 val s=waveletWords[language];val recipe by model.recipe.collectAsState();val busy by model.busy.collectAsState()
 val previewing by model.previewing.collectAsState();val preview by model.preview.collectAsState();val original by model.original.collectAsState()
 val saved by model.saved.collectAsState();val error by model.error.collectAsState();val exported by model.exported.collectAsState()
 var layer by rememberSaveable { mutableIntStateOf(0) };var before by rememberSaveable { mutableStateOf(false) }
 val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/fits")) { uri -> uri?.let(model::export) }
 LaunchedEffect(master.runId) { model.load(master) }
 Dialog(onDismissRequest={model.cancel();onClose()},properties=DialogProperties(usePlatformDefaultWidth=false)) {
  Surface(Modifier.fillMaxSize().padding(8.dp),shape=androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
   Column(Modifier.fillMaxSize().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
     Text(s[0],modifier=Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
     TextButton({model.cancel();onClose()}) { Text(s[7]) }
    }
    val visible=if(before) original else preview
    visible?.let { InspectableImage(it.asImageBitmap(),if(before) s[8] else s[9],language,Modifier.fillMaxWidth().height(220.dp).testTag("wavelet-preview")) }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     FilterChip(before,{before=true},label={Text(s[8])});FilterChip(!before,{before=false},label={Text(s[9])})
    }
    if(busy || previewing) LinearProgressIndicator(Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) { (0..5).forEach { n -> FilterChip(layer==n,{layer=n},label={Text("${s[1]} ${n+1}")}) } }
    Text("${s[2]} ${String.format(Locale.ROOT,"%.2f",recipe.gains[layer])}",style=MaterialTheme.typography.labelLarge)
    Slider(recipe.gains[layer],{ value -> model.change(recipe.copy(gains=recipe.gains.mapIndexed { i,g -> if(i==layer) value else g })) },enabled=!busy,valueRange=0f..3f,modifier=Modifier.testTag("wavelet-gain").semantics { contentDescription=s[2]+" ${layer+1}" })
    Text("${s[3]} ${String.format(Locale.ROOT,"%.2f",recipe.thresholds[layer])}",style=MaterialTheme.typography.labelLarge)
    Slider(recipe.thresholds[layer],{ value -> model.change(recipe.copy(thresholds=recipe.thresholds.mapIndexed { i,t -> if(i==layer) value else t })) },enabled=!busy,valueRange=0f..12f,modifier=Modifier.semantics { contentDescription=s[3]+" ${layer+1}" })
    FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
     TextButton({model.change(WaveletRecipe())},enabled=!busy) { Text(s[4]) }
     TextButton({model.change(WaveletRecipe(listOf(1.15f,1.1f,1.05f,1f,1f,1f)))},enabled=!busy) { Text(s[18]) }
     TextButton({model.change(WaveletRecipe(thresholds=listOf(2f,1f,.5f,0f,0f,0f)))},enabled=!busy) { Text(s[19]) }
    }
    Button({if(busy) model.cancel() else model.apply()},enabled=busy || original!=null,modifier=Modifier.fillMaxWidth()) { Text(if(busy) s[6] else s[5]) }
    if(error) Text(s[14],color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
    saved?.let { edit ->
     if(edit.recipe!=recipe) Text(listOf("Unsaved changes · export uses the saved edit","Μη αποθηκευμένες αλλαγές · εξάγεται η αποθηκευμένη έκδοση","Cambios sin guardar · se exporta la edición guardada")[language],style=MaterialTheme.typography.labelMedium)
     Text(s[11],style=MaterialTheme.typography.labelLarge)
     Text("${s[16]} ${String.format(Locale.ROOT,"%.3f",edit.clippedFraction*100)}%",style=MaterialTheme.typography.bodySmall)
     OutlinedButton({export.launch("LunarCaptures-${edit.id.take(8)}-wavelets.fits")},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(s[12]) }
    }
    if(exported) Text(s[13],style=MaterialTheme.typography.labelMedium)
    Text(s[10],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    Text(s[15],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
 }
}
