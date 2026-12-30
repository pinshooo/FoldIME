package dev.foldime

import android.app.NotificationManager
import android.content.*
import android.content.res.ColorStateList
import android.database.ContentObserver
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.provider.Settings.Secure
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.*
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import dev.foldime.R.string as S

class Main: AppCompatActivity(),DisplayManager.DisplayListener {
    private lateinit var scroll:ScrollView
    private lateinit var box:LinearLayout
    private lateinit var status:TextView
    private lateinit var monitor:TextView
    private lateinit var keyboard:TextView
    private lateinit var permission:TextView
    private lateinit var logs:TextView
    private lateinit var backgroundStatus:TextView
    private lateinit var notificationLink:MaterialButton
    private lateinit var notificationHelp:TextView
    private lateinit var hint:TextView
    private val sizes=mutableMapOf<String,TextView>()
    private val choices=mutableMapOf<String,MaterialButton>()
    private val cards=mutableMapOf<String,View>()
    private val sections=mutableListOf<Details>()
    private val expanded=mutableMapOf<String,Boolean>()
    private var choosing:String?=null
    private var picker:androidx.appcompat.app.AlertDialog?=null
    private val listener=SharedPreferences.OnSharedPreferenceChangeListener { _,_-> refresh() }
    private val observer=object:ContentObserver(Handler(Looper.getMainLooper())){
        override fun onChange(selfChange:Boolean) = refresh()
    }
    private fun dp(n:Int)=(resources.displayMetrics.density*n+0.5f).toInt()
    private fun column()=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
    private fun label(value:String="",sp:Float=14f)=TextView(this).apply {
        text=value
        textSize=sp
        setTextColor(getColor(if(sp>=16) R.color.ink else R.color.secondary_text))
        if(sp>=16) typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        setPadding(0,dp(4),0,dp(4))
        box.addView(this)
    }
    private fun heading(id:Int)=label(getString(id),17f).apply { isAccessibilityHeading=true }
    private fun card(key:String, content:()->Unit) {
        val parent=box
        val panel=MaterialCardView(this).apply {
            radius=dp(20).toFloat()
            cardElevation=0f
            strokeWidth=dp(1)
            strokeColor=getColor(R.color.divider)
            setCardBackgroundColor(getColor(R.color.panel))
        }
        cards[key]=panel
        parent.addView(panel,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(12) })
        box=column().apply { setPadding(dp(16),dp(11),dp(16),dp(11)) }
        panel.addView(box)
        content()
        box=parent
    }
    private fun row(content:()->Unit) {
        val parent=box
        box=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        parent.addView(box,LinearLayout.LayoutParams(-1,-2))
        content()
        box=parent
    }
    private fun View.fill(gap:Int=0) {
        layoutParams=LinearLayout.LayoutParams(0,-2,1f).apply { marginStart=dp(gap) }
    }
    private fun badge()=label("",13f).apply {
        setPadding(dp(10),dp(5),dp(10),dp(5))
        background=GradientDrawable().apply {
            cornerRadius=dp(18).toFloat()
            setColor(getColor(R.color.tint))
        }
    }
    private fun TextView.indicate(active:Boolean,yes:Int,no:Int) {
        setText(if(active)yes else no)
        setTextColor(getColor(if(active)R.color.accent else R.color.state_denied))
        (background as GradientDrawable).setColor(getColor(if(active) R.color.tint else R.color.page))
    }
    private fun message(id:Int)=Toast.makeText(this,id,Toast.LENGTH_LONG).show()
    private fun appInfo()=Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName"))
    private fun link(title:Int,intent:Intent)=button(getString(title)) {
        if(runCatching { startActivity(intent) }.isFailure) {
            message(S.fallback)
            if(intent.action!=Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                runCatching { startActivity(appInfo()) }
        }
    }.apply { setIconResource(R.drawable.ui_forward) }
    private fun button(value:String,action:()->Unit)=MaterialButton(this,null,com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
        layoutParams=LinearLayout.LayoutParams(-1,-2)
        text=value
        isAllCaps=false
        letterSpacing=0f
        textSize=14f
        minimumWidth=0
        minWidth=0
        minHeight=dp(48)
        cornerRadius=dp(13)
        strokeWidth=0
        insetTop=dp(3)
        insetBottom=dp(3)
        setPadding(dp(10),dp(6),dp(10),dp(6))
        gravity=Gravity.START or Gravity.CENTER_VERTICAL
        setTextColor(getColor(R.color.accent))
        iconGravity=MaterialButton.ICON_GRAVITY_END
        iconSize=dp(17)
        iconPadding=dp(4)
        setOnClickListener { action() }
        box.addView(this)
    }
    private inner class Details(val key:String,summary:Int,bodyContent:()->Unit) {
        private val parent=box
        private val control=button(getString(summary)) {
            expanded[key]=expanded[key]!=true
            render()
        }
        private val body=column()
        init {
            parent.addView(body)
            box=body
            bodyContent()
            box=parent
            sections.add(this)
        }
        fun render(initial:Boolean=false) {
            val show=expanded.getOrPut(key) { initial }
            body.isVisible=show
            control.setIconResource(if(show) R.drawable.ui_up else R.drawable.ui_down)
            control.stateDescription=getString(if(show) S.expanded else S.collapsed)
        }
    }
    private fun MaterialButton.showAccess(title:Int,access:Access) {
        val (color,caption)=when(access) {
            Access.ALLOWED -> R.color.state_allowed to S.enabled_label
            Access.DENIED -> R.color.state_denied to S.blocked
            Access.CHECK -> R.color.state_check to S.check_setting
        }
        val value=getString(caption)
        val line=getString(S.row_format,getString(title),"● "+value)
        text=android.text.SpannableString(line).apply {
            setSpan(android.text.style.ForegroundColorSpan(getColor(color)),line.indexOf('●'),length,0)
        }
        setTextColor(getColor(R.color.ink))
        backgroundTintList=ColorStateList.valueOf(getColor(R.color.page))
    }
    private fun readNotifications():Access = try {
        val nm=getSystemService(NotificationManager::class.java)
        val enabled=nm.areNotificationsEnabled() && (Build.VERSION.SDK_INT<33 ||
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED)
        if(!enabled) Access.DENIED else {
            val importance=nm.getNotificationChannel("fold")?.importance
            notificationAccess(enabled,importance
                ?.takeUnless { it==NotificationManager.IMPORTANCE_UNSPECIFIED }
                ?.let { it>NotificationManager.IMPORTANCE_NONE })
        }
    } catch(_:RuntimeException) { Access.CHECK }

    private fun select(side:String,position:Int=0) {
        val list=enabled()
        if(list.isEmpty()) { message(S.no_ime); logLine(getString(S.no_ime)); return }
        choosing=side
        val dialog=MaterialAlertDialogBuilder(this).setTitle(sideName(side))
            .setItems(list.map { it.loadLabel(packageManager).toString()+"\n"+it.packageName }.toTypedArray()){ _,n->
                p.edit().putString(side,list[n].id).apply()
                if(auto) startWatch()
            }.show()
        picker=dialog
        dialog.listView.setSelection(position)
        dialog.setOnDismissListener { picker=null; choosing=null }
    }

    private inner class Dashboard:LinearLayout(this@Main) {
        val left=column()
        val right=column()
        private val stackedLeft=LayoutParams(-1,-2)
        private val stackedRight=LayoutParams(-1,-2)
        private val wideLeft=LayoutParams(0,-2,1f)
        private val wideRight=LayoutParams(0,-2,1f).apply { marginStart=dp(16) }
        private var wide:Boolean?=null
        init {
            addView(left)
            addView(right)
        }
        override fun onMeasure(widthMeasureSpec:Int,heightMeasureSpec:Int) {
            val width=MeasureSpec.getSize(widthMeasureSpec)
            val dual=useTwoColumns((width/resources.displayMetrics.density).toInt())
            if(wide!=dual) {
                wide=dual
                orientation=if(dual) HORIZONTAL else VERTICAL
                left.layoutParams=if(dual) wideLeft else stackedLeft
                right.layoutParams=if(dual) wideRight else stackedRight
            }
            super.onMeasure(widthMeasureSpec,heightMeasureSpec)
        }
    }
    private fun cardY(v:View):Int {
        val rect=android.graphics.Rect()
        v.getDrawingRect(rect)
        scroll.offsetDescendantRectToMyCoords(v,rect)
        return rect.top
    }
    override fun onSaveInstanceState(out:Bundle) {
        super.onSaveInstanceState(out)
        expanded.forEach { (key,value)->out.putBoolean("expanded.$key",value) }
        out.putString("picker",choosing)
        out.putInt("position",picker?.listView?.firstVisiblePosition?:0)
        val y=scroll.scrollY
        val anchor=cards.entries.filter { cardY(it.value)<=y }.maxByOrNull { cardY(it.value) }
        out.putString("anchor",anchor?.key)
        out.putInt("offset",y-(anchor?.value?.let(::cardY)?:0))
    }
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        if (isTaskRoot) runCatching {
            getSystemService(android.app.ActivityManager::class.java).appTasks
                .firstOrNull { it.taskInfo?.taskId == taskId }
                ?.setExcludeFromRecents(true)
        }.onFailure { logLine("Lifecycle: recents exclusion failed ${it.javaClass.simpleName}") }
        scroll=ScrollView(this).apply {
            setBackgroundColor(getColor(R.color.page))
            isFillViewport=true
        }
        box=column()
        scroll.addView(box)
        WindowCompat.setDecorFitsSystemWindows(window,false)
        val light=resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK !=
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        ViewCompat.setOnApplyWindowInsetsListener(scroll){ v,i->
            val b=i.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(dp(16)+b.left,b.top+dp(8),dp(16)+b.right,b.bottom+dp(4))
            i
        }
        setContentView(scroll)
        WindowCompat.getInsetsController(window,scroll).apply {
            isAppearanceLightStatusBars=light
            isAppearanceLightNavigationBars=light
        }
        row {
            label(getString(R.string.watch_title),24f).apply {
                val icon=androidx.appcompat.content.res.AppCompatResources.getDrawable(this@Main,R.mipmap.ic_launcher)?.mutate()
                icon?.setBounds(0,0,dp(38),dp(38))
                compoundDrawablePadding=dp(10)
                setCompoundDrawablesRelative(icon,null,null,null)
                gravity=Gravity.CENTER_VERTICAL
                setPadding(0,dp(5),0,dp(14))
                fill()
            }
            label(getString(S.version,packageManager.getPackageInfo(packageName,0).versionName),14f)
        }
        val dashboard=Dashboard()
        box.addView(dashboard,LinearLayout.LayoutParams(-1,-2))
        box=dashboard.left
        buildMonitoring()
        for(side in listOf(OPEN,CLOSED)) buildDisplay(side)
        card("guide") {
            Details("keyboard",S.screens_done) { label(getString(S.keyboard_help)) }
        }
        box=dashboard.right
        buildPermission()
        buildBackground()
        card("settings") {
            heading(S.system_links)
            link(S.keyboard_settings,Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            link(S.app_info,appInfo())
            link(S.optimization,Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            backgroundStatus=label("",13f)
        }
        card("logs") {
            row {
                heading(S.diagnostics).fill()
                label(getString(S.log_info),13f)
            }
            Details("logs",S.show_log) {
                logs=label("",13f).apply { setTextIsSelectable(true) }
            }
        }
        if(savedInstanceState!=null) {
            for(section in sections) expanded[section.key]=savedInstanceState.getBoolean("expanded."+section.key)
            scroll.doOnPreDraw {
                val anchor=cards[savedInstanceState.getString("anchor")]
                scroll.scrollTo(0,(anchor?.let(::cardY)?:0)+savedInstanceState.getInt("offset"))
            }
            savedInstanceState.getString("picker")?.let { select(it,savedInstanceState.getInt("position")) }
        }
    }

    override fun onDestroy() {
        picker?.dismiss()
        super.onDestroy()
    }

    private fun buildMonitoring()=card("monitor") {
        row {
            heading(S.monitor).fill()
            monitor=badge()
        }
        MaterialSwitch(this).apply {
            setTextColor(getColor(R.color.ink))
            textSize=16f
            minHeight=dp(48)
            text=getString(S.auto_switch)
            isChecked=auto
            isSaveEnabled=false
            setOnCheckedChangeListener { _,on->
                p.edit().putBoolean("auto",on).apply()
                if(on) {
                    startWatch()
                    if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
                        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),1)
                } else stopService(Intent(this@Main,Watch::class.java))
            }
            box.addView(this)
        }
        status=label("",14f)
        keyboard=label("",14f)
        hint=label("",14f).apply { setTextColor(getColor(R.color.accent)) }
    }

    private fun buildDisplay(side:String)=card(side) {
        row {
            label(sideName(side),17f).apply {
                isAccessibilityHeading=true
                setCompoundDrawablesRelativeWithIntrinsicBounds(if(side==OPEN) R.drawable.ui_unfolded else R.drawable.ui_folded,0,0,0)
                compoundDrawablePadding=dp(8)
                fill()
            }
            sizes[side]=label("",13f)
        }
        choices[side]=button("") { select(side) }.apply {
            textSize=16f
            setIconResource(R.drawable.ui_down)
            backgroundTintList=ColorStateList.valueOf(getColor(R.color.tint))
        }
        row {
            button(getString(S.save_screen)) {
                val s=size()
                if(auto || s.isEmpty()) message(S.save_error)
                else {
                    p.edit().putString("s$side",s).apply()
                    logLine("${getString(S.saved)} ${sideName(side)} $s")
                    if(state()==null) message(S.need_sizes)
                }
            }.apply {
                contentDescription=getString(S.register_desc,sideName(side))
                gravity=Gravity.CENTER
                fill()
            }
            button(getString(S.test_keyboard)){switchTo(side,getString(S.manual))}.apply {
                contentDescription=getString(S.test_desc,sideName(side))
                gravity=Gravity.CENTER
                fill(4)
            }
        }
    }

    private fun buildPermission()=card("permission") {
        row {
            heading(S.permission_title).fill()
            permission=badge()
        }
        Details("adb",S.adb_done) {
            label(getString(S.permission_help),15f)
            link(S.developer,Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            val cmd="adb shell pm grant $packageName $PERM"
            label(cmd,14f).apply { typeface=Typeface.MONOSPACE; setTextIsSelectable(true) }
            button(getString(S.copy)){
                getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("ADB",cmd))
                if(Build.VERSION.SDK_INT<33) message(S.copied)
            }
            label(getString(S.permission_note),14f)
            button(getString(S.refresh)){ refresh(); scroll.smoothScrollTo(0,0) }
        }
    }

    private fun buildBackground()=card("background") {
        heading(S.background_title)
        if(isVivoFamily(Build.MANUFACTURER,Build.BRAND)) {
            link(S.autostart,Intent("com.iqoo.secure.BGSTARTUPMANAGER").setPackage("com.vivo.permissionmanager"))
                .showAccess(S.autostart,Access.CHECK)
            link(S.power,Intent("com.iqoo.powersaving.battery.high.power.jump").setPackage("com.iqoo.powersaving"))
                .showAccess(S.power,Access.CHECK)
        }
        notificationLink=link(S.notifications,Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE,packageName))
        notificationHelp=label("",14f)
        Details("background",S.bg_help) {
            label(getString(if(isVivoFamily(Build.MANUFACTURER,Build.BRAND)) S.vivo_help else S.general_help))
            label(getString(S.access_note))
        }
    }
    private fun refresh(){
        backgroundStatus.text=getString(S.screen_summary,getString(S.optimization),getString(if(batteryExempt) S.exempt else S.optimized))
        val names=enabled().associate { it.id to it.loadLabel(packageManager).toString() }
        val cur=current()
        permission.indicate(allowed,S.granted,S.missing)
        val ready=detect(p.getString("s$OPEN",null).orEmpty(),p.getString("s$OPEN",null),p.getString("s$CLOSED",null))==OPEN &&
            choices.keys.all { p.getString(it,null) in names }
        sections.forEach { it.render(when(it.key) {
            "adb" -> !allowed
            "keyboard" -> !ready
            "background" -> !ready || !allowed
            else -> false
        }) }
        val access=readNotifications()
        notificationLink.showAccess(S.notifications,access)
        notificationHelp.isVisible=access!=Access.ALLOWED
        notificationHelp.setText(if(access==Access.DENIED) S.notification_help else S.check_channel)
        val screen=size()
        monitor.indicate(Watch.running,S.running,S.stopped)
        status.text=getString(S.status,sideName(state(screen)),screen)
        keyboard.text=getString(S.active_ime,names[cur]?:cur?:getString(S.unknown))
        val next=when {
            !allowed -> S.next_permission
            state(screen)==null || !ready -> S.next_setup
            !auto -> S.next_on
            !Watch.running -> S.next_monitor
            else -> null
        }
        hint.visibility=if(next==null) View.GONE else View.VISIBLE
        if(next!=null) hint.setText(next)
        choices.forEach { (side,v)->
            val id=p.getString(side,null)
            sizes.getValue(side).text=p.getString("s$side",null)?:getString(S.none)
            v.text=names[id]?:getString(if(id==null) S.none else S.invalid)
            v.contentDescription=getString(S.choose_desc,sideName(side),v.text)
        }
        logs.text=p.getString("log","")
    }
    override fun onResume(){
        super.onResume()
        recordPreviousExit()
        p.registerOnSharedPreferenceChangeListener(listener)
        dm.registerDisplayListener(this,null)
        contentResolver.registerContentObserver(Secure.getUriFor(Secure.DEFAULT_INPUT_METHOD),false,observer)
        if(auto && !Watch.running) startWatch()
        refresh()
    }
    override fun onPause(){
        dm.unregisterDisplayListener(this)
        contentResolver.unregisterContentObserver(observer)
        p.unregisterOnSharedPreferenceChangeListener(listener)
        super.onPause()
    }
    override fun onDisplayAdded(id:Int)=refresh()
    override fun onDisplayRemoved(id:Int)=refresh()
    override fun onDisplayChanged(id:Int)=refresh()
}
