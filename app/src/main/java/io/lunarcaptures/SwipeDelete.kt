package io.lunarcaptures
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

internal val deleteWords=listOf(
 listOf("Swipe right to delete","Delete","Cancel","Delete session?","Videos remain in the library.","Delete video?","This removes the app’s video copy and its analysis, stacks and edits. Files you imported from elsewhere are unchanged.","Delete this item","Deletion could not finish. Reopen the app, then try again."),
 listOf("Σύρε δεξιά για διαγραφή","Διαγραφή","Ακύρωση","Διαγραφή συνεδρίας;","Τα βίντεο παραμένουν στη βιβλιοθήκη.","Διαγραφή βίντεο;","Διαγράφονται το αντίγραφο βίντεο της εφαρμογής και η ανάλυση, οι στοίβες και οι επεξεργασίες του. Τα αρχικά αρχεία που εισήχθησαν από αλλού διατηρούνται.","Διαγραφή στοιχείου","Η διαγραφή δεν ολοκληρώθηκε. Ανοίξτε ξανά την εφαρμογή και δοκιμάστε πάλι."),
 listOf("Desliza a la derecha para eliminar","Eliminar","Cancelar","¿Eliminar sesión?","Los vídeos permanecen en la biblioteca.","¿Eliminar vídeo?","Se elimina la copia de vídeo de la app y sus análisis, apilados y ediciones. Los archivos originales importados de otros lugares no cambian.","Eliminar este elemento","No se pudo completar la eliminación. Abre de nuevo la app e inténtalo otra vez.")
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun SwipeDelete(id:String,label:String,language:Int,session:Boolean,enabled:Boolean,onDelete:()->Unit,content:@Composable ()->Unit) {
 val words=deleteWords[language]
 var confirm by rememberSaveable(id) { mutableStateOf(false) }
 val latestEnabled by rememberUpdatedState(enabled)
 val state=rememberSwipeToDismissBoxState(confirmValueChange={ value ->
  if(value==SwipeToDismissBoxValue.StartToEnd && latestEnabled) confirm=true
  false
 })
 SwipeToDismissBox(state,modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).testTag("swipe-$id").semantics {
  customActions=listOf(CustomAccessibilityAction(words[7]) { if(enabled) confirm=true;enabled })
 },enableDismissFromStartToEnd=enabled,enableDismissFromEndToStart=false,backgroundContent={
  Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer).padding(horizontal=20.dp),contentAlignment=Alignment.CenterStart) { Text(words[1],color=MaterialTheme.colorScheme.onErrorContainer,style=MaterialTheme.typography.labelLarge) }
 }) { content() }
 if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text(words[if(session) 3 else 5])},text={Text(label+"\n\n"+words[if(session) 4 else 6])},confirmButton={TextButton({if(enabled) onDelete();confirm=false},enabled=enabled,modifier=Modifier.testTag("confirm-delete")) { Text(words[1]) }},dismissButton={TextButton({confirm=false},modifier=Modifier.testTag("cancel-delete")) { Text(words[2]) }})
}
