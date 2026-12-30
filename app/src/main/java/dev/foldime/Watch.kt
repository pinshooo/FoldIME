package dev.foldime

import android.app.*
import android.content.*
import android.hardware.display.DisplayManager
import android.os.*
import android.view.Display

class Boot: BroadcastReceiver() {
    override fun onReceive(c:Context,i:Intent) {
        if(i.action !in listOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED)) return
        c.logLine("Lifecycle: ${i.action} auto=${c.auto} granted=${c.allowed}")
        if(c.auto) c.startWatch(i.action ?: "broadcast")
    }
}
class Watch: Service(),DisplayManager.DisplayListener {
    companion object { var running=false }
    private val handler=Handler(Looper.getMainLooper())
    private val displayHandler=Handler(Looper.getMainLooper())
    private var last:String?=null
    private var sample:String?=null
    private val screen=object:BroadcastReceiver(){
        override fun onReceive(c:Context,i:Intent) = signal()
    }
    private var notificationBody:String?=null
    private fun showMonitoringNotification() {
        val body=getString(R.string.watch_body)
        if(body==notificationBody) return
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("fold",getString(R.string.auto_switch),NotificationManager.IMPORTANCE_LOW))
        val tap=PendingIntent.getActivity(this,0,Intent.makeMainActivity(ComponentName(this,Main::class.java)).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE)
        startForeground(1,Notification.Builder(this,"fold")
            .setSmallIcon(R.drawable.ic_stat_foldime)
            .setContentTitle(getString(R.string.watch_title))
            .setContentText(body)
            .setContentIntent(tap).setOngoing(true).setOnlyAlertOnce(true).build())
        notificationBody=body
    }
    override fun onCreate() {
        super.onCreate()
        showMonitoringNotification()
        running=true
        dm.registerDisplayListener(this,displayHandler)
        registerReceiver(screen,IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF); addAction(Intent.ACTION_USER_PRESENT); addAction(Intent.ACTION_CONFIGURATION_CHANGED) })
        logLine(getString(R.string.started))
    }
    override fun onStartCommand(i:Intent?,flags:Int,startId:Int):Int {
        logLine("Lifecycle: service start source=${i?.getStringExtra("source") ?: "sticky-restart"} auto=$auto granted=$allowed")
        recordPreviousExit()
        if (!auto) { stopSelf(); return START_NOT_STICKY }
        sample=null
        last=null
        observe()
        return START_STICKY
    }

    private val settle=Handler(Looper.getMainLooper())
    private fun signal() {
        observe()
        settle.removeCallbacksAndMessages(null)
        settle.postDelayed({ observe() },350)
    }
    override fun onConfigurationChanged(config:android.content.res.Configuration) {
        super.onConfigurationChanged(config)
        showMonitoringNotification()
        logLine("${getString(R.string.config)} sw=${config.smallestScreenWidthDp} size=${size()}")
        signal()
    }
    private fun observe() {
        val s=size()
        if (sample==s) return
        sample=s
        handler.removeCallbacksAndMessages(null)
        logLine("${getString(R.string.display)} ${s.ifEmpty { getString(R.string.screen_off) }} / ${sideName(state(s))}")
        if(s.isEmpty()) return
        handler.postDelayed({
            if(size()!=s) observe()
            else {
                val side=state(s)
                if(auto && side!=null && side!=last) {
                    last=side
                    switchTo(side,getString(R.string.automatic))
                }
            }
        },600)
    }
    override fun onDisplayAdded(id:Int) = signal()
    override fun onDisplayRemoved(id:Int) = signal()
    override fun onDisplayChanged(id:Int) { signal() }
    override fun onTaskRemoved(rootIntent:Intent?) {
        super.onTaskRemoved(rootIntent)
        logLine("Lifecycle: task removed; monitoring=${running && auto}")
        if(auto) signal()
    }
    override fun onBind(i:Intent):IBinder?=null
    override fun onDestroy() {
        running=false
        settle.removeCallbacksAndMessages(null)
        dm.unregisterDisplayListener(this)
        displayHandler.removeCallbacksAndMessages(null)
        unregisterReceiver(screen)
        handler.removeCallbacksAndMessages(null)
        logLine(getString(R.string.ended))
        super.onDestroy()
    }
}
