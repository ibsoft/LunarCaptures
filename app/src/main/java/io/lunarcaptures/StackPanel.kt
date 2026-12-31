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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal val stackWords=listOf(
 listOf("Global alignment & stacking","Search radius (pixels)","Stack selected frames","Select at least two frames.","Saved unsharpened master","Used","Rejected","Export 32-bit FITS","Master exported","Global translation + bilinear resampling + mean. Common-overlap crop; no drizzle or local atmospheric correction. Low-correlation, ambiguous and search-boundary matches are rejected. The master preserves decoded video Y values; it is not calibrated sensor RAW."),
 listOf("Συνολική ευθυγράμμιση & στοίβαξη","Ακτίνα αναζήτησης (εικονοστοιχεία)","Στοίβαξη επιλεγμένων καρέ","Επίλεξε τουλάχιστον δύο καρέ.","Αποθηκευμένη αρχική στοίβα χωρίς όξυνση","Χρησιμοποιήθηκαν","Απορρίφθηκαν","Εξαγωγή FITS 32 bit","Η αρχική στοίβα εξήχθη","Συνολική μετατόπιση, διγραμμική παρεμβολή και μέσος όρος. Περικοπή κοινής επικάλυψης· χωρίς drizzle ή τοπική ατμοσφαιρική διόρθωση. Αμφίβολες αντιστοιχίσεις, χαμηλή συσχέτιση και όρια αναζήτησης απορρίπτονται. Η στοίβα διατηρεί τις τιμές Y του βίντεο· δεν είναι βαθμονομημένο RAW αισθητήρα."),
 listOf("Alineación global y apilado","Radio de búsqueda (píxeles)","Apilar fotogramas seleccionados","Selecciona al menos dos fotogramas.","Imagen maestra guardada sin enfoque","Usados","Rechazados","Exportar FITS de 32 bits","Imagen maestra exportada","Traslación global, interpolación bilineal y promedio. Recorte de solapamiento común; sin drizzle ni corrección atmosférica local. Se rechazan coincidencias ambiguas, de baja correlación o en el límite de búsqueda. La imagen conserva valores Y del vídeo; no es RAW calibrado del sensor.")
)
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun StackPanel(language:Int,model:ProcessingModel,count:Int,busy:Boolean) {
 val s=stackWords[language];var radius by rememberSaveable { mutableIntStateOf(32) }
 var showWavelets by rememberSaveable { mutableStateOf(false) }
 var showRestoration by rememberSaveable { mutableStateOf(false) }
 val master by model.master.collectAsState();val exported by model.exported.collectAsState()
 val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/fits")) { uri -> uri?.let(model::exportMaster) }
 Surface(shape=RoundedCornerShape(16.dp),color=MaterialTheme.colorScheme.surface,border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)) {
  Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text(s[0],style=MaterialTheme.typography.titleMedium)
   Text(s[1],style=MaterialTheme.typography.labelMedium)
   FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) { listOf(8,16,32,64).forEach { n -> FilterChip(radius==n,{radius=n},enabled=!busy,label={Text("$n")}) } }
   Button({model.stack(radius)},enabled=!busy && count>=2,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) { Text(s[2]) }
   if(count<2) Text(s[3],style=MaterialTheme.typography.bodySmall)
   Text(s[9],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   master?.let { result ->
    Text(s[4],style=MaterialTheme.typography.titleSmall)
    Text("${result.width}×${result.height} · ${s[5]} ${result.used}/${result.selected} · ${s[6]} ${result.rejected}",style=MaterialTheme.typography.bodySmall)
    val bitmap by produceState<ImageBitmap?>(null,result.runId) { value=withContext(Dispatchers.IO) { BitmapFactory.decodeFile(File(result.folder,"preview.png").absolutePath)?.asImageBitmap() } }
    bitmap?.let { InspectableImage(it,s[4],language,Modifier.fillMaxWidth().height(220.dp).testTag("stack-master")) }
    Button({showWavelets=true},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(waveletWords[language][0]) }
    Button({showRestoration=true},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(restorationWords[language][0]) }
    Text("${s[1]}: ${result.radius}",style=MaterialTheme.typography.labelSmall)
    OutlinedButton({export.launch("LunarCaptures-${result.runId.take(8)}-master.fits")},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(s[7]) }
   }
   if(showWavelets && master!=null) WaveletPanel(master!!,language,{showWavelets=false})
   if(showRestoration && master!=null) RestorationPanel(master!!,language,{showRestoration=false})
   if(exported) Text(s[8],style=MaterialTheme.typography.labelMedium)
  }
 }
}
