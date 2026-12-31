package io.lunarcaptures
import java.util.concurrent.atomic.AtomicBoolean
object NativeWavelet {
 init { System.loadLibrary("lunar") }
 external fun render(pixels:FloatArray,width:Int,height:Int,gains:FloatArray,thresholds:FloatArray,cancelled:AtomicBoolean):FloatArray
}
