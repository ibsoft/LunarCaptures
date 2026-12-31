package io.lunarcaptures
import java.io.*

/** A primary float image, with bottom row first in FITS storage. No invented WCS. */
data class FloatImage(val width:Int,val height:Int,val pixels:FloatArray,val rotation:Int,val used:Int,val sourceSha256:String?)
object FitsImage {
 /** Restricted reader for this application's single-block-header float files, not general FITS import. */
 fun readOwnImage(file:File):FloatImage {
  require(file.length() in 5760..40_000_000L)
  return DataInputStream(file.inputStream().buffered(65536)).use { input ->
   val header=ByteArray(2880);input.readFully(header)
   val cards=header.toString(Charsets.US_ASCII).chunked(80)
   require(cards.any { it.take(8).trim()=="END" })
   val fields=cards.filter { it.substring(8,10)=="= " }.associate { it.take(8).trim() to it.substring(10).substringBefore("/").trim().removeSurrounding("'").trim() }
   require(fields["SIMPLE"]=="T" && fields["BITPIX"]=="-32" && fields["NAXIS"]=="2" && fields["ORIGIN"]=="LunarCaptures" && fields["ROWORDER"]=="BOTTOM-UP")
   val w=fields["NAXIS1"]!!.toInt();val h=fields["NAXIS2"]!!.toInt();val rotation=fields["ROTDEG"]!!.toInt();val used=fields["NCOMBINE"]!!.toInt()
   require(w in 1..3840 && h in 1..2160 && rotation in listOf(0,90,180,270) && used in 2..20000)
   require(file.length()==2880L+((w.toLong()*h*4+2879)/2880)*2880)
   val pixels=FloatArray(w*h)
   for(y in h-1 downTo 0) for(x in 0 until w) pixels[y*w+x]=input.readFloat().also { require(it.isFinite() && kotlin.math.abs(it)<=1e6) }
   FloatImage(w,h,pixels,rotation,used,fields["SRCSHA"])
  }
 }

 fun write(output:OutputStream,width:Int,height:Int,pixels:FloatArray,used:Int,rotation:Int,sourceSha256:String?=null,stage:String="MASTER",gains:List<Float>?=null,thresholds:List<Float>?=null,sigma:Double?=null,iterations:Int?=null) {
  require(width in 1..3840 && height in 1..2160 && pixels.size.toLong()==width.toLong()*height && pixels.all { it.isFinite() })
  require(used in 2..20000 && rotation in listOf(0,90,180,270))
  fun number(key:String,value:Any)=key.padEnd(8)+"= "+value.toString().padStart(20)
  fun string(key:String,value:String)=key.padEnd(8)+"= "+("'"+value.replace("'","''")+"'").padEnd(20)
  require(stage in listOf("MASTER","WAVELET","RESTORE"))
  require(stage!="WAVELET" || (gains?.size==6 && thresholds?.size==6 && gains.all { it.isFinite() } && thresholds.all { it.isFinite() }))
  require(stage!="RESTORE" || (sigma!=null && sigma.isFinite() && sigma in .4..4.0 && iterations!=null && iterations in 1..30))
  require(sourceSha256==null || sourceSha256.matches(Regex("[0-9a-f]{64}")))
  val cards=listOf(number("SIMPLE","T"),number("BITPIX",-32),number("NAXIS",2),number("NAXIS1",width),number("NAXIS2",height),
   string("ORIGIN","LunarCaptures"),string("BUNIT","YCODE"),number("NCOMBINE",used),number("ROTDEG",rotation),string("ROWORDER","BOTTOM-UP"),
   if(stage=="MASTER") "HISTORY Derived unsharpened mean of registered decoded 8-bit video luminance." else if(stage=="RESTORE") "HISTORY Gaussian Richardson-Lucy edit; reflect101 normalized adjoint." else "HISTORY Six-scale B3-spline wavelet edit of an immutable stacked master.",
   "HISTORY Not sensor RAW, not linearized photometry, not drizzle.") + (sourceSha256?.let { listOf(string("SRCSHA",it)) } ?: emptyList()) + (if(stage=="WAVELET") (0..5).flatMap { listOf(number("GAIN${it+1}",gains!![it]),number("THRESH${it+1}",thresholds!![it])) } else if(stage=="RESTORE") listOf(number("PSFSIGMA",sigma!!),number("RLITER",iterations!!)) else emptyList()) + "END"
  val header=cards.joinToString("") { require(it.length<=80);it.padEnd(80) }
  output.write(header.padEnd(((header.length+2879)/2880)*2880,' ').toByteArray(Charsets.US_ASCII))
  val data=DataOutputStream(output)
  for(y in height-1 downTo 0) for(x in 0 until width) data.writeFloat(pixels[y*width+x])
  val padding=(2880-(pixels.size.toLong()*4%2880)).toInt()%2880
  output.write(ByteArray(padding));output.flush()
 }
}
