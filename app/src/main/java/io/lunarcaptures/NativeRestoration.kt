package io.lunarcaptures
import java.util.concurrent.atomic.AtomicBoolean
object NativeRestoration {
 init { System.loadLibrary("lunar") }
 external fun render(pixels:FloatArray,width:Int,height:Int,sigma:Double,iterations:Int,cancelled:AtomicBoolean):FloatArray
}
