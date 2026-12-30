package dev.foldime

fun isVivoFamily(manufacturer:String, brand:String) =
    listOf(manufacturer,brand).any { it.equals("vivo",true) || it.equals("iqoo",true) }

enum class Access { ALLOWED, DENIED, CHECK }

fun notificationAccess(appEnabled:Boolean, channelEnabled:Boolean?):Access = when {
    !appEnabled || channelEnabled == false -> Access.DENIED
    channelEnabled == true -> Access.ALLOWED
    else -> Access.CHECK
}

// Two 310 dp panels and a 16 dp gutter, after insets and page padding.
fun useTwoColumns(contentDp:Int) = contentDp >= 636
