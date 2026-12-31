package io.lunarcaptures
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
internal fun readAtomicText(file:File,maxBytes:Long):String? = try {
 AtomicFile(file).openRead().use { require(it.channel.size() in 1..maxBytes);it.readBytes().toString(Charsets.UTF_8) }
} catch(_:FileNotFoundException) { null }
