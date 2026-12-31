package io.lunarcaptures

object NativeQuality {
 init { System.loadLibrary("lunar") }
 external fun measure(pixels:ByteArray,width:Int,height:Int,white:Int):DoubleArray
}
