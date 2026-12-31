package io.lunarcaptures
import org.junit.Assert.*
import org.junit.Test
class ProcessingContractTest {
 @Test fun allProcessingLanguagesHaveEveryLabel() {
  assertEquals(3,processingWords.size)
  assertTrue(waveletWords.all { it.size==20 && it.all(String::isNotBlank) })
  assertTrue(stackWords.all { it.size==10 && it.all(String::isNotBlank) })
  assertTrue(processingWords.all { it.size==processingWords.first().size && it.all(String::isNotBlank) })
  assertTrue(captureWords.all { it.phase.size==CapturePhase.entries.size && it.phase.all(String::isNotBlank) })
 }
 @Test fun cameraRotationUsesSensorAndDisplayDirections() {
  val rear=CaptureMode("0",1280,720,30,"video/avc",1_000_000,30,30,90,false)
  assertEquals(listOf(90,0,270,180),listOf(0,90,180,270).map(rear::rotation))
  assertEquals(listOf(90,180,270,0),listOf(0,90,180,270).map(rear.copy(front=true)::rotation))
 }
 @Test fun equalQualityHasStableRankingAndManualChoicesTakePriority() {
  val rows=(0..9).map { FrameScore(it,it*1000L,100.0,10.0,50.0,3.0,0.0) }
  val report=AnalysisReport("clip","run",64,64,0,0,"hash",0,rows,0,List(256) { 0 })
  assertEquals(listOf(0,1,2),report.selected(25).map { it.index })
  val choice=FrameSelection(25).override(0,false).override(9,true)
  assertEquals(setOf(1,2,9),choice.indices(report))
 }
}
