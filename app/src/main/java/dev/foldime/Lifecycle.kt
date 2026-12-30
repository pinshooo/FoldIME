package dev.foldime

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.PowerManager
import java.text.DateFormat
import java.util.Date

val Context.batteryExempt: Boolean
    get() = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

fun Context.recordPreviousExit() {
    runCatching {
        val exit = getSystemService(ActivityManager::class.java)
            .getHistoricalProcessExitReasons(packageName, 0, 1).firstOrNull()
            ?: return
        if (exit.timestamp <= p.getLong("lastExitRecorded", 0)) return
        val reason = when (exit.reason) {
            ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
            ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
            ApplicationExitInfo.REASON_CRASH -> "CRASH"
            ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH_NATIVE"
            ApplicationExitInfo.REASON_ANR -> "ANR"
            ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "PERMISSION_CHANGE"
            ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
            else -> "reason=${exit.reason}"
        }
        logLine("Lifecycle: previous process exit ${DateFormat.getDateTimeInstance().format(Date(exit.timestamp))} $reason pid=${exit.pid} status=${exit.status} importance=${exit.importance}")
        p.edit().putLong("lastExitRecorded", exit.timestamp).apply()
    }.onFailure { android.util.Log.w("FoldIME", "Exit history unavailable", it) }
}
