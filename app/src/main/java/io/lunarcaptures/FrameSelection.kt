package io.lunarcaptures

import android.util.AtomicFile
import org.json.*
import java.io.File

data class FrameSelection(val percent:Int=25,val included:Set<Int> = emptySet(),val excluded:Set<Int> = emptySet()) {
 fun indices(report:AnalysisReport):Set<Int> {
  require(percent in 1..100 && (included+excluded).all { it in report.scores.indices })
  return (report.selected(percent).map { it.index }.toSet()+included)-excluded
 }
 fun override(index:Int,keep:Boolean)=if(keep) copy(included=included+index,excluded=excluded-index) else copy(included=included-index,excluded=excluded+index)
}
internal fun AnalysisStore.readSelection(report:AnalysisReport):FrameSelection {
 val file=File(runDirectory(report),"selection.json")
 val text=readAtomicText(file,1_048_576) ?: return FrameSelection()
 val json=JSONObject(text)
 fun indices(key:String):Set<Int> { val a=json.getJSONArray(key);require(a.length()<=report.scores.size);return (0 until a.length()).map { a.getInt(it) }.toSet() }
 return FrameSelection(json.getInt("percent"),indices("included"),indices("excluded")).also { it.indices(report) }
}
internal fun AnalysisStore.writeSelection(report:AnalysisReport,selection:FrameSelection) {
 selection.indices(report)
 val json=JSONObject().put("percent",selection.percent).put("included",JSONArray(selection.included.sorted())).put("excluded",JSONArray(selection.excluded.sorted()))
 val atomic=AtomicFile(File(runDirectory(report),"selection.json"));val out=atomic.startWrite()
 try { out.write(json.toString().toByteArray());atomic.finishWrite(out) } catch(e:Exception) { atomic.failWrite(out);throw e }
}
