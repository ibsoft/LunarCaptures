package io.lunarcaptures
import org.junit.Assert.*
import org.junit.Test
class PreviewGeometryTest {
 @Test fun sensorAlreadyOrientedBufferFitsAllDisplayRotations() {
  for(sensor in listOf(0,90,180,270)) for(display in listOf(0,90,180,270)) for(size in listOf(720 to 1560,1560 to 720,900 to 900)) {
   val(w,h)=size;val matrix=cameraPreviewMatrix(w,h,1280,720,sensor,display)
   val corners=floatArrayOf(0f,0f,w.toFloat(),0f,w.toFloat(),h.toFloat(),0f,h.toFloat());matrix.mapPoints(corners)
   val xs=listOf(corners[0],corners[2],corners[4],corners[6]);val ys=listOf(corners[1],corners[3],corners[5],corners[7])
   assertTrue(xs.min()>=-.001f && xs.max()<=w+.001f);assertTrue(ys.min()>=-.001f && ys.max()<=h+.001f)
   val rw=xs.max()-xs.min();val rh=ys.max()-ys.min()
   val expected=if((sensor-display+360)%180==0) 1280f/720 else 720f/1280
   assertEquals(expected,rw/rh,.0001f)
   assertTrue(kotlin.math.abs(rw-w)<.001 || kotlin.math.abs(rh-h)<.001)
   if(display==0) { assertTrue(corners[2]>corners[0]);assertEquals(corners[1],corners[3],.001f) }
  }
 }
}
