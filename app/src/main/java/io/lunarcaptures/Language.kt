package io.lunarcaptures

internal val copy=listOf(
 "Projects|Camera|Settings|Session name|Create session|Read camera capabilities|No accessible cameras|Manual exposure|Yes|No|Recording sizes|RGB float frames at maximum size in 256 MiB|Language|System|Theme|Exposure (ns)|Storage error|Allow camera access to inspect sensors|No sessions yet|Lunar Silver|Deep Space|AMOLED Black|Apollo|Blue Moon|Observatory Red|Light",
 "Έργα|Κάμερα|Ρυθμίσεις|Όνομα συνεδρίας|Νέα συνεδρία|Έλεγχος δυνατοτήτων κάμερας|Καμία διαθέσιμη κάμερα|Χειροκίνητη έκθεση|Ναι|Όχι|Αναλύσεις βίντεο|Καρέ RGB κινητής υποδιαστολής στη μέγιστη ανάλυση σε 256 MiB|Γλώσσα|Σύστημα|Θέμα|Έκθεση (ns)|Σφάλμα αποθήκευσης|Επιτρέψτε την πρόσβαση στην κάμερα για έλεγχο αισθητήρων|Δεν υπάρχουν συνεδρίες|Σεληνιακό ασημί|Βαθύ διάστημα|Μαύρο AMOLED|Απόλλων|Μπλε Σελήνη|Κόκκινο αστεροσκοπείου|Φωτεινό",
 "Proyectos|Cámara|Ajustes|Nombre de sesión|Crear sesión|Consultar capacidades|Sin cámaras accesibles|Exposición manual|Sí|No|Resoluciones de vídeo|Fotogramas RGB flotantes a máxima resolución en 256 MiB|Idioma|Sistema|Tema|Exposición (ns)|Error de almacenamiento|Permite el acceso a la cámara para consultar los sensores|Sin sesiones|Plata lunar|Espacio profundo|Negro AMOLED|Apolo|Luna azul|Rojo observatorio|Claro"
).map { it.split('|') }

internal fun languageIndex(preference:Int, system:String):Int =
    if(preference in 1..3) preference-1 else listOf("en","el","es").indexOf(system).coerceAtLeast(0)
