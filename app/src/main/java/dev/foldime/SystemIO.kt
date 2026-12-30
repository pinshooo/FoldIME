package dev.foldime

import android.content.*
import android.hardware.display.DisplayManager
import android.os.*
import android.provider.Settings.Secure
import android.view.Display
import android.view.inputmethod.InputMethodManager
import java.time.LocalTime

const val PERM = "android.permission.WRITE_SECURE_SETTINGS"
val Context.p get() = getSharedPreferences("fold",0)
val Context.allowed get() = checkSelfPermission(PERM)==android.content.pm.PackageManager.PERMISSION_GRANTED
val Context.auto get() = p.getBoolean("auto",false)
val Context.dm get() = applicationContext.getSystemService(DisplayManager::class.java)!!
val Context.imm get() = getSystemService(InputMethodManager::class.java)!!
fun Context.enabled() = runCatching { imm.enabledInputMethodList }.getOrDefault(emptyList())
fun Context.current() = runCatching {
    if (Build.VERSION.SDK_INT>=34) imm.currentInputMethodInfo?.id
    else Secure.getString(contentResolver,Secure.DEFAULT_INPUT_METHOD)
}.getOrNull()
fun Context.size():String {
    val d = dm.getDisplay(Display.DEFAULT_DISPLAY) ?: return ""
    if (d.state!=Display.STATE_ON || !getSystemService(PowerManager::class.java)!!.isInteractive) return ""
    return d.mode.run { key(physicalWidth,physicalHeight) }
}
fun Context.state(s:String=size()) = detect(s,p.getString("s開",null),p.getString("s閉",null))
fun Context.logLine(msg:String) {
    val line = "${LocalTime.now().withNano(0)} $msg"
    android.util.Log.i("FoldIME",line)
    p.edit().putString("log",(line+"\n"+p.getString("log","")).lines().take(60).joinToString("\n")).apply()
}
fun Context.sideName(side:String?)=getString(when(side) {
    OPEN -> R.string.open_side
    CLOSED -> R.string.closed_side
    else -> R.string.unknown
})
fun Context.switchTo(side:String, reason:String) {
    val id=p.getString(side,null)
    val old=current()
    val ids=enabled().map { it.id }
    val prefix="$reason ${sideName(side)} $old → $id"
    if (!shouldWrite(id,old,ids,allowed)) {
        logLine("$prefix · "+when {
            !allowed -> getString(R.string.no_permission)
            id !in ids -> getString(R.string.no_target)
            old.isNullOrBlank() -> getString(R.string.no_current)
            else -> getString(R.string.unchanged)
        })
        return
    }
    val app=applicationContext
    try {
        if (!Secure.putString(contentResolver,Secure.DEFAULT_INPUT_METHOD,id)) {
            logLine("$prefix ${getString(R.string.rejected)}")
            return
        }
        logLine("$prefix ${getString(R.string.verifying)}")
        Handler(Looper.getMainLooper()).postDelayed({
            val actual=app.current()
            app.logLine(sideName(side)+" "+(if (actual==id) getString(R.string.confirmed) else getString(R.string.mismatch))+" $actual")
        },900)
    } catch(e:RuntimeException) { logLine("$prefix ${getString(R.string.failure)} ${e.javaClass.simpleName}") }
}
fun Context.startWatch(source:String="ui") {
    try { startForegroundService(Intent(this,Watch::class.java).putExtra("source",source)) }
    catch(e:RuntimeException) { logLine("${getString(R.string.start_failure)} ${e.javaClass.simpleName}") }
}
