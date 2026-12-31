package io.lunarcaptures
object NativeStack {
 init { System.loadLibrary("lunar") }
 external fun create(reference:ByteArray,width:Int,height:Int,radius:Int):Long
 external fun add(handle:Long,frame:ByteArray):DoubleArray
 external fun info(handle:Long):IntArray
 external fun master(handle:Long):FloatArray
 external fun close(handle:Long)
}
