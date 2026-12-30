package dev.foldime

fun key(w:Int, h:Int) = if (w<=0 || h<=0) "" else "${minOf(w,h)}×${maxOf(w,h)}"
const val OPEN = "開"
const val CLOSED = "閉"
fun detect(size:String, a:String?, b:String?):String? {
    if (size.isBlank() || a.isNullOrBlank() || b.isNullOrBlank() || a==b) return null
    return when(size) { a -> OPEN; b -> CLOSED; else -> null }
}
fun shouldWrite(target:String?, current:String?, enabled:List<String>, granted:Boolean) =
    granted && !target.isNullOrBlank() && target in enabled && current != target && !current.isNullOrBlank()
