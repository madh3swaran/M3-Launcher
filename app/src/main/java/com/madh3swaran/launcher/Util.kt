package com.madh3swaran.launcher

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.View
import android.view.Window
import android.view.WindowManager

object C {
    var RED = 0xFFEC4D44.toInt()
    var RED_LIGHT = 0xFFF49E98.toInt()
    var TOP = 0xFFEDDFDE.toInt()
    var CARD = 0xFFFBEEEC.toInt()
    var ROW = 0xFFFFFFFF.toInt()
    var TEXT = 0xFF1E1918.toInt()
    var TEXT2 = 0xFF534341.toInt()
    var LABEL = 0xFF362F2E.toInt()
    var OFF_TRACK = 0xFF6D5A58.toInt()
    var OFF_THUMB = 0xFFF2D6D2.toInt()
    var DARK = 0xFF4A3F3E.toInt()
    var DARK_OFF = 0xFF8D7B79.toInt()
    var RIPPLE = 0x1F000000
    var NAV_BAR = 0xFFFCFAFA.toInt()
    var NAV_DIVIDER = 0xFFDCD1CF.toInt()
    var IS_LIGHT = true

    fun apply(mode: String) {
        when (mode) {
            "dark" -> {
                RED = 0xFF38BDF8.toInt()
                RED_LIGHT = 0xFF0284C7.toInt()
                TOP = 0xFF0B0F17.toInt()
                CARD = 0xFF111827.toInt()
                ROW = 0xFF1E293B.toInt()
                TEXT = 0xFFF8FAFC.toInt()
                TEXT2 = 0xFF94A3B8.toInt()
                LABEL = 0xFFE2E8F0.toInt()
                OFF_TRACK = 0xFF475569.toInt()
                OFF_THUMB = 0xFF94A3B8.toInt()
                DARK = 0xFF1E293B.toInt()
                DARK_OFF = 0xFF475569.toInt()
                RIPPLE = 0x26FFFFFF
                NAV_BAR = 0xFF0B0F17.toInt()
                NAV_DIVIDER = 0xFF1E293B.toInt()
                IS_LIGHT = false
            }
            "transparent" -> {
                RED = 0xFF38BDF8.toInt()
                RED_LIGHT = 0xFF0EA5E9.toInt()
                TOP = 0x660B0F17.toInt()
                CARD = 0x99111827.toInt()
                ROW = 0x881E293B.toInt()
                TEXT = 0xFFF8FAFC.toInt()
                TEXT2 = 0xFFCBD5E1.toInt()
                LABEL = 0xFFF1F5F9.toInt()
                OFF_TRACK = 0x88475569.toInt()
                OFF_THUMB = 0xFFCBD5E1.toInt()
                DARK = 0x991E293B.toInt()
                DARK_OFF = 0x88475569.toInt()
                RIPPLE = 0x2EFFFFFF
                NAV_BAR = 0x00000000
                NAV_DIVIDER = 0x00000000
                IS_LIGHT = false
            }
            else -> {
                RED = 0xFFEC4D44.toInt()
                RED_LIGHT = 0xFFF49E98.toInt()
                TOP = 0xFFEDDFDE.toInt()
                CARD = 0xFFFBEEEC.toInt()
                ROW = 0xFFFFFFFF.toInt()
                TEXT = 0xFF1E1918.toInt()
                TEXT2 = 0xFF534341.toInt()
                LABEL = 0xFF362F2E.toInt()
                OFF_TRACK = 0xFF6D5A58.toInt()
                OFF_THUMB = 0xFFF2D6D2.toInt()
                DARK = 0xFF4A3F3E.toInt()
                DARK_OFF = 0xFF8D7B79.toInt()
                RIPPLE = 0x1F000000
                NAV_BAR = 0xFFFCFAFA.toInt()
                NAV_DIVIDER = 0xFFDCD1CF.toInt()
                IS_LIGHT = true
            }
        }
    }
}

fun Context.dp(v: Float): Float = v * resources.displayMetrics.density
fun Context.dpi(v: Float): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
fun Context.sp(v: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)
fun View.dp(v: Float): Float = context.dp(v)
fun View.dpi(v: Float): Int = context.dpi(v)

fun rrect(color: Int, r: Float): GradientDrawable = GradientDrawable().apply {
    setColor(color)
    cornerRadius = r
}

fun topRect(color: Int, r: Float): GradientDrawable = GradientDrawable().apply {
    setColor(color)
    cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
}

fun rippleOn(content: Drawable, mask: Drawable): Drawable = RippleDrawable(ColorStateList.valueOf(0x1F000000), content, mask)

fun ripple(): Drawable = RippleDrawable(ColorStateList.valueOf(0x1F000000), null, ColorDrawable(Color.BLACK))

@Suppress("DEPRECATION")
fun Window.edgeToEdge(light: Boolean, hideStatus: Boolean = false) {
    if (Build.VERSION.SDK_INT >= 30) setDecorFitsSystemWindows(false)
    var f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    if (light) {
        f = f or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        f = f or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    }
    if (hideStatus) f = f or View.SYSTEM_UI_FLAG_FULLSCREEN
    decorView.systemUiVisibility = f
    statusBarColor = 0
    navigationBarColor = 0
    if (Build.VERSION.SDK_INT >= 28) {
        val a = attributes
        a.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        attributes = a
    }
    if (Build.VERSION.SDK_INT >= 29) {
        isNavigationBarContrastEnforced = false
        isStatusBarContrastEnforced = false
    }
}

fun Context.hasNotifAccess(): Boolean {
    val s = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
    return s.contains(packageName)
}

fun Context.lockServiceOn(): Boolean {
    val s = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    return s.contains("$packageName/")
}

@Suppress("DEPRECATION")
fun Activity.setMaxRefreshRate(on: Boolean) {
    if (Build.VERSION.SDK_INT < 23) return
    try {
        val a = window.attributes
        var modeId = 0
        var rate = 0f
        if (on) {
            val d = windowManager.defaultDisplay
            val cur = d.mode
            val modes = d.supportedModes.filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
            val top = modes.maxOfOrNull { it.refreshRate } ?: 0f
            val cap = Settings.System.getFloat(contentResolver, "peak_refresh_rate", 0f)
            val limit = if (cap >= 30f && cap < top) cap else top
            val best = modes.filter { it.refreshRate <= limit + 0.5f }.maxByOrNull { it.refreshRate }
            if (best != null) {
                modeId = best.modeId
                rate = best.refreshRate
            }
        }
        if (a.preferredDisplayModeId != modeId || a.preferredRefreshRate != rate) {
            a.preferredDisplayModeId = modeId
            a.preferredRefreshRate = rate
            window.attributes = a
        }
    } catch (e: Throwable) {
    }
}
