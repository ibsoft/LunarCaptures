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

internal val restorationWords=listOf(
 listOf("Restoration Studio","PSF width σ · original pixels","Iterations","Reset","Apply at full resolution","Cancel","Close","Before","After","Central crop at original pixel scale; crop-edge results are approximate. Gaussian Richardson–Lucy assumes a known blur and Poisson noise. Compressed video luminance only approximates that model. More iterations can amplify noise and ringing; this does not verify newly resolved lunar features.","New restoration saved; master preserved","Export restored FITS","Exported","Restoration could not finish. Check memory, storage and the source master.","The preview clips values outside 0–255; floating FITS retains them.","Saved preview clipping","Unsaved changes · export uses the saved result"),
 listOf("Εργαστήριο αποκατάστασης","Πλάτος PSF σ · αρχικά εικονοστοιχεία","Επαναλήψεις","Επαναφορά","Εφαρμογή στην πλήρη ανάλυση","Ακύρωση","Κλείσιμο","Πριν","Μετά","Κεντρικό τμήμα στην αρχική κλίμακα· τα άκρα της προεπισκόπησης είναι προσεγγιστικά. Η μέθοδος Richardson–Lucy με Gaussian PSF υποθέτει γνωστή θόλωση και θόρυβο Poisson. Η φωτεινότητα συμπιεσμένου βίντεο προσεγγίζει μόνο αυτό το μοντέλο. Περισσότερες επαναλήψεις ενισχύουν θόρυβο και τεχνουργήματα· δεν πιστοποιούν νέες σεληνιακές λεπτομέρειες.","Αποθηκεύτηκε νέα αποκατάσταση· η αρχική στοίβα διατηρήθηκε","Εξαγωγή αποκατεστημένου FITS","Εξήχθη","Η αποκατάσταση δεν ολοκληρώθηκε. Ελέγξτε μνήμη, χώρο και αρχική στοίβα.","Η προεπισκόπηση περιορίζει τιμές εκτός 0–255· το FITS τις διατηρεί.","Περιορισμένες τιμές προεπισκόπησης","Μη αποθηκευμένες αλλαγές · εξάγεται το αποθηκευμένο αποτέλεσμα"),
 listOf("Estudio de restauración","Anchura PSF σ · píxeles originales","Iteraciones","Restablecer","Aplicar a resolución completa","Cancelar","Cerrar","Antes","Después","Recorte central a escala original; los bordes de la vista son aproximados. Richardson–Lucy con PSF gaussiana supone desenfoque conocido y ruido Poisson. La luminancia del vídeo comprimido solo aproxima ese modelo. Más iteraciones amplifican ruido y halos; no verifican nuevos detalles lunares.","Nueva restauración guardada; original conservado","Exportar FITS restaurado","Exportado","La restauración no terminó. Comprueba memoria, almacenamiento y la imagen maestra.","La vista limita valores fuera de 0–255; el FITS flotante los conserva.","Recorte de valores en la vista guardada","Cambios sin guardar · se exporta el resultado guardado")
)
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun RestorationPanel(master:StackResult,language:Int,onClose:()->Unit,model:RestorationModel=viewModel()) {
 val s=restorationWords[language];val recipe by model.recipe.collectAsState();val busy by model.busy.collectAsState()
 val previewing by model.previewing.collectAsState();val preview by model.preview.collectAsState();val original by model.original.collectAsState()
 val saved by model.saved.collectAsState();val error by model.error.collectAsState();val exported by model.exported.collectAsState()
 var before by rememberSaveable { mutableStateOf(false) }
 val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/fits")) { uri -> uri?.let(model::export) }
 LaunchedEffect(master.runId) { model.load(master) }
 Dialog(onDismissRequest={model.cancel();onClose()},properties=DialogProperties(usePlatformDefaultWidth=false)) {
  Surface(Modifier.fillMaxSize().padding(8.dp),shape=androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
   Column(Modifier.fillMaxSize().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
     Text(s[0],modifier=Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
     TextButton({model.cancel();onClose()}) { Text(s[6]) }
    }
    val visible=if(before) original else preview
    visible?.let { InspectableImage(it.asImageBitmap(),if(before) s[7] else s[8],language,Modifier.fillMaxWidth().height(220.dp).testTag("restoration-preview")) }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     FilterChip(before,{before=true},label={Text(s[7])});FilterChip(!before,{before=false},label={Text(s[8])})
    }
    if(busy || previewing) LinearProgressIndicator(Modifier.fillMaxWidth())
    Text("${s[1]} ${String.format(Locale.ROOT,"%.2f",recipe.sigma)}",style=MaterialTheme.typography.labelLarge)
    Slider(recipe.sigma.toFloat(),{model.change(recipe.copy(sigma=it.toDouble()))},enabled=!busy,valueRange=.4f..4f,modifier=Modifier.testTag("restoration-sigma").semantics { contentDescription=s[1] })
    Text("${s[2]} ${recipe.iterations}",style=MaterialTheme.typography.labelLarge)
    Slider(recipe.iterations.toFloat(),{model.change(recipe.copy(iterations=it.toInt().coerceIn(1,30)))},enabled=!busy,valueRange=1f..30f,steps=28,modifier=Modifier.testTag("restoration-iterations").semantics { contentDescription=s[2] })
    TextButton({model.change(RestorationRecipe())},enabled=!busy) { Text(s[3]) }
    Button({if(busy) model.cancel() else model.apply()},enabled=busy || original!=null,modifier=Modifier.fillMaxWidth()) { Text(if(busy) s[5] else s[4]) }
    if(error) Text(s[13],color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
    saved?.let { edit ->
     if(edit.recipe!=recipe) Text(s[16],style=MaterialTheme.typography.labelMedium)
     Text(s[10],style=MaterialTheme.typography.labelLarge)
     Text("${s[15]} ${String.format(Locale.ROOT,"%.3f",edit.clippedFraction*100)}%",style=MaterialTheme.typography.bodySmall)
     OutlinedButton({export.launch("LunarCaptures-${edit.id.take(8)}-restoration.fits")},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(s[11]) }
    }
    if(exported) Text(s[12],style=MaterialTheme.typography.labelMedium)
    Text(s[9],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    Text(s[14],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
 }
}
