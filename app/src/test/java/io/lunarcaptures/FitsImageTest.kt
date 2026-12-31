package io.lunarcaptures
import org.junit.Assert.*
import org.junit.Test
import java.io.*
class FitsImageTest {
 @Test fun floatMasterPreservesFractionsAndFitsBlockLayout() {
  val values=floatArrayOf(.125f,127.5f,255f,1.25f,2.5f,3.75f)
  val out=ByteArrayOutputStream();FitsImage.write(out,3,2,values,2,90,"0".repeat(64))
  val bytes=out.toByteArray();assertEquals(5760,bytes.size)
  val header=String(bytes,0,2880,Charsets.US_ASCII)
  assertTrue(header.startsWith("SIMPLE  =                    T"));assertTrue(header.contains("BITPIX  =                  -32"));assertTrue(header.contains("SRCSHA"))
  val data=DataInputStream(ByteArrayInputStream(bytes,2880,24))
  assertArrayEquals(floatArrayOf(1.25f,2.5f,3.75f,.125f,127.5f,255f),FloatArray(6) { data.readFloat() },0f)
  val file=File("build/test-fixtures/float-master.fits");file.parentFile!!.mkdirs();file.writeBytes(bytes)
 }
 @Test fun invalidPixelsAreRejected() {
  assertThrows(IllegalArgumentException::class.java) { FitsImage.write(ByteArrayOutputStream(),1,1,floatArrayOf(Float.NaN),2,0) }
 }
}
