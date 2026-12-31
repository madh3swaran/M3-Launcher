package com.madh3swaran.launcher

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.DateFormat
import java.util.Date

class SettingsActivity : Activity() {
    private var page = "root"
    private lateinit var scroll: ScrollView
    private lateinit var header: FrameLayout
    private lateinit var body: LinearLayout
    private lateinit var toolbar: FrameLayout
    private lateinit var mask: CornerMask
    private lateinit var small: TextView
    private lateinit var back: GlyphView
    private var insetTop = 0
    private var insetBottom = 0
    private var imeBottom = 0
    private var pinned: Set<String>? = null
    private var query = ""
    private var updateStatus: String? = null
    private var latestTag: String? = null
    private var latestNotes: String? = null
    private var latestUrl: String? = null
    private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    override fun onCreate(savedInstanceState: Bundle?) {
        Prefs.init(this)
        val themeMode = Prefs.str("theme_mode")
        C.apply(themeMode)
        setTheme(when (themeMode) {
            "dark" -> R.style.SettingsThemeDark
            "transparent" -> R.style.SettingsThemeTransparent
            else -> R.style.SettingsTheme
        })
        super.onCreate(savedInstanceState)
        if (Model.apps.isEmpty()) Model.loadApps(this)
        IconCache.refresh(this)
        page = intent.getStringExtra("page") ?: "root"
        window.edgeToEdge(C.IS_LIGHT)
        window.navigationBarColor = C.NAV_BAR
        if (Build_SDK() >= 28) window.navigationBarDividerColor = C.NAV_DIVIDER
        setMaxRefreshRate(Prefs.bool("max_refresh"))
        build()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    override fun onPause() {
        super.onPause()
    }

    private fun titleOf(): String = when (page) {
        "icons" -> "Icons"
        "home" -> "Home screen"
        "gestures" -> "Gestures settings"
        "drawer" -> "App drawer"
        "misc" -> "Miscellaneous"
        "hidden" -> "Hidden & Protected apps"
        "updates" -> "Updates"
        "about" -> "About"
        else -> "Home settings"
    }

    @Suppress("DEPRECATION")
    private fun build() {
        val frame = FrameLayout(this)
        frame.setBackgroundColor(C.TOP)
        scroll = ScrollView(this)
        scroll.isFillViewport = true
        scroll.overScrollMode = View.OVER_SCROLL_NEVER
        scroll.isVerticalScrollBarEnabled = false
        scroll.setBackgroundColor(C.TOP)
        val content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        header = FrameLayout(this)
        val big = TextView(this)
        big.text = titleOf()
        big.textSize = 38f
        big.setTextColor(C.TEXT)
        big.setPadding(dpi(24f), 0, dpi(20f), dpi(21f))
        header.addView(big, FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM))
        content.addView(header, LinearLayout.LayoutParams(MATCH, dpi(229f)))
        body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        body.background = topRect(C.CARD, dp(28f))
        content.addView(body, LinearLayout.LayoutParams(MATCH, MATCH))
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, MATCH))
        frame.addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))

        toolbar = FrameLayout(this)
        toolbar.setBackgroundColor(C.TOP)
        back = GlyphView(this, GlyphView.BACK, C.TEXT)
        back.setOnClickListener { finish() }
        toolbar.addView(back, FrameLayout.LayoutParams(dpi(40f), dpi(40f), Gravity.TOP or Gravity.START).apply {
            leftMargin = dpi(9f)
            topMargin = dpi(11f)
        })
        small = TextView(this)
        small.text = titleOf()
        small.textSize = 22f
        small.setTextColor(C.TEXT)
        small.gravity = Gravity.CENTER_VERTICAL
        small.alpha = 0f
        toolbar.addView(small, FrameLayout.LayoutParams(WRAP, dpi(40f), Gravity.TOP or Gravity.START).apply {
            leftMargin = dpi(62f)
            topMargin = dpi(11f)
        })
        frame.addView(toolbar, FrameLayout.LayoutParams(MATCH, dpi(62f), Gravity.TOP))
        mask = CornerMask(this, C.TOP, dp(28f))
        frame.addView(mask, FrameLayout.LayoutParams(MATCH, dpi(28f), Gravity.TOP).apply { topMargin = dpi(62f) })
        setContentView(frame)

        scroll.setOnScrollChangeListener { _, _, y, _, _ ->
            small.alpha = ((y - dp(70f)) / dp(50f)).coerceIn(0f, 1f)
        }
        frame.setOnApplyWindowInsetsListener { _, ins ->
            if (Build_SDK() >= 30) {
                val sb = ins.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                insetTop = sb.top
                insetBottom = sb.bottom
                imeBottom = ins.getInsets(WindowInsets.Type.ime()).bottom
            } else {
                insetTop = ins.stableInsetTop
                insetBottom = ins.stableInsetBottom
                imeBottom = ins.systemWindowInsetBottom
            }
            applyInsets()
            ins
        }
        frame.requestApplyInsets()
    }

    private fun Build_SDK(): Int = android.os.Build.VERSION.SDK_INT

    private fun applyInsets() {
        (header.layoutParams as LinearLayout.LayoutParams).height = insetTop + dpi(179f)
        header.requestLayout()
        (toolbar.layoutParams as FrameLayout.LayoutParams).height = insetTop + dpi(62f)
        toolbar.requestLayout()
        (mask.layoutParams as FrameLayout.LayoutParams).topMargin = insetTop + dpi(62f)
        mask.requestLayout()
        (back.layoutParams as FrameLayout.LayoutParams).topMargin = insetTop + dpi(11f)
        back.requestLayout()
        (small.layoutParams as FrameLayout.LayoutParams).topMargin = insetTop + dpi(11f)
        small.requestLayout()
        body.setPadding(0, 0, 0, maxOf(insetBottom, imeBottom) + dpi(24f))
    }

    private fun render() {
        if (!::body.isInitialized) return
        body.removeAllViews()
        when (page) {
            "icons" -> iconsPage()
            "home" -> homePage()
            "gestures" -> gesturesPage()
            "drawer" -> drawerPage()
            "misc" -> miscPage()
            "hidden" -> hiddenPage()
            "updates" -> updatesPage()
            "about" -> aboutPage()
            else -> rootPage()
        }
    }

    private fun add(v: View) {
        body.addView(v, LinearLayout.LayoutParams(MATCH, WRAP))
    }

    private fun addOption(v: View) {
        body.addView(v, LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(dpi(16f), dpi(4f), dpi(16f), dpi(4f))
        })
    }

    private fun section(label: String, first: Boolean = false): TextView {
        val t = TextView(this)
        t.text = label
        t.textSize = 14f
        t.setTextColor(C.RED)
        t.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        t.setPadding(dpi(25f), dpi(if (first) 40f else 30f), dpi(25f), dpi(6f))
        add(t)
        return t
    }

    private fun texts(title: String, summary: String?): LinearLayout {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        val a = TextView(this)
        a.text = title
        a.textSize = 19f
        a.setTextColor(C.TEXT)
        l.addView(a)
        if (summary != null) {
            val b = TextView(this)
            b.text = summary
            b.textSize = 13f
            b.setTextColor(C.TEXT2)
            l.addView(b)
        }
        return l
    }

    private fun baseRow(): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.minimumHeight = dpi(59f)
        row.setPadding(dpi(20f), dpi(14f), dpi(16f), dpi(14f))
        return row
    }

    private fun switchRow(title: String, summary: String?, key: String, enabled: Boolean = true, after: (Boolean) -> Unit = {}) {
        val row = baseRow()
        row.addView(texts(title, summary), LinearLayout.LayoutParams(0, WRAP, 1f))
        val sw = SwitchView(this)
        sw.set(Prefs.bool(key), false)
        row.addView(sw)
        if (!enabled) {
            row.alpha = 0.4f
            row.background = rrect(C.ROW, dp(22f))
        } else {
            row.background = rippleOn(rrect(C.ROW, dp(22f)), rrect(Color.BLACK, dp(22f)))
            row.setOnClickListener {
                val v = !sw.checked
                sw.set(v, true)
                Prefs.put(key, v)
                after(v)
            }
        }
        addOption(row)
    }

    private fun clickRow(title: String, summary: String?, trailing: View? = null, onClick: () -> Unit) {
        val row = baseRow()
        row.addView(texts(title, summary), LinearLayout.LayoutParams(0, WRAP, 1f))
        if (trailing != null) row.addView(trailing)
        row.background = rippleOn(rrect(C.ROW, dp(22f)), rrect(Color.BLACK, dp(22f)))
        row.setOnClickListener { onClick() }
        addOption(row)
    }

    private fun sliderRow(title: String, key: String, lo: Int, hi: Int, step: Int, unit: String, enabled: Boolean = true, labels: List<String>? = null) {
        val def = Prefs.def(key) as Int
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.background = rrect(C.ROW, dp(22f))
        col.setPadding(0, dpi(16f), 0, dpi(10f))
        val t = TextView(this)
        t.text = title
        t.textSize = 19f
        t.setTextColor(C.TEXT)
        col.addView(t, LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dpi(20f) })
        val grp = FrameLayout(this)
        val sl = StepSlider(this)
        sl.lo = lo
        sl.hi = hi
        sl.step = step
        sl.value = Prefs.int(key)
        sl.isEnabled = enabled
        grp.addView(sl, FrameLayout.LayoutParams(MATCH, dpi(36f)).apply { topMargin = dpi(18f) })
        val vr = LinearLayout(this)
        vr.orientation = LinearLayout.HORIZONTAL
        vr.gravity = Gravity.CENTER_VERTICAL
        val vt = TextView(this)
        vt.textSize = 13f
        vt.setTextColor(C.TEXT2)
        val reset = GlyphView(this, GlyphView.RESET, C.TEXT2)
        vr.addView(vt)
        vr.addView(reset, LinearLayout.LayoutParams(dpi(20f), dpi(20f)).apply { leftMargin = dpi(8f) })
        grp.addView(vr, FrameLayout.LayoutParams(WRAP, dpi(24f)).apply { leftMargin = dpi(20f) })
        col.addView(grp, LinearLayout.LayoutParams(MATCH, dpi(54f)))
        fun upd(v: Int) {
            val d = v == def
            var s = "Value: $v$unit"
            if (labels != null && v in labels.indices) s += " \u2013 " + labels[v]
            if (d) s += " (by default)"
            vt.text = s
            reset.visibility = if (d) View.GONE else View.VISIBLE
        }
        upd(sl.value)
        sl.onChange = { v ->
            Prefs.put(key, v)
            upd(v)
        }
        reset.setOnClickListener {
            Prefs.put(key, def)
            sl.value = def
            upd(def)
        }
        if (!enabled) col.alpha = 0.4f
        addOption(col)
    }

    private fun modernDialog(title: String, buildBody: (LinearLayout, Dialog) -> Unit): Dialog {
        val d = Dialog(this)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        d.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val w = minOf(resources.displayMetrics.widthPixels - dpi(40f), dpi(360f))
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rrect(C.CARD, dp(26f))
            setPadding(dpi(20f), dpi(20f), dpi(20f), dpi(18f))
        }
        val tv = TextView(this).apply {
            text = title
            textSize = 19f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(C.TEXT)
            setPadding(dpi(4f), 0, dpi(4f), dpi(12f))
        }
        card.addView(tv)
        buildBody(card, d)
        d.setContentView(card, ViewGroup.LayoutParams(w, WRAP))
        d.show()
        return d
    }

    private fun choose(title: String, items: List<String>, selected: Int = -1, onPick: (Int) -> Unit) {
        modernDialog(title) { card, d ->
            items.forEachIndexed { idx, label ->
                val row = TextView(this).apply {
                    text = if (idx == selected) "\u2713  $label" else label
                    textSize = 15f
                    typeface = if (idx == selected) Typeface.create("sans-serif-medium", Typeface.BOLD) else Typeface.DEFAULT
                    setTextColor(if (idx == selected) C.RED else C.TEXT)
                    background = rippleOn(rrect(C.ROW, dp(18f)), rrect(Color.BLACK, dp(18f)))
                    setPadding(dpi(16f), dpi(14f), dpi(16f), dpi(14f))
                    setOnClickListener {
                        d.dismiss()
                        onPick(idx)
                    }
                }
                card.addView(row, LinearLayout.LayoutParams(MATCH, WRAP).apply {
                    topMargin = dpi(4f)
                    bottomMargin = dpi(4f)
                })
            }
        }
    }

    private fun openProtected() {
        val km = getSystemService(android.app.KeyguardManager::class.java)
        @Suppress("DEPRECATION")
        val i = km.createConfirmDeviceCredentialIntent("Hidden & Protected apps", "Confirm to open")
        if (i == null) {
            open("hidden")
        } else {
            @Suppress("DEPRECATION")
            startActivityForResult(i, 21)
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 21 && resultCode == RESULT_OK) open("hidden")
    }

    override fun onStop() {
        super.onStop()
        if (page == "hidden" && !isChangingConfigurations) finish()
    }

    private fun open(target: String) {
        startActivity(Intent(this, SettingsActivity::class.java).putExtra("page", target))
    }

    private fun rootPage() {
        val lp = { LinearLayout.LayoutParams(MATCH, WRAP).apply { setMargins(dpi(16f), dpi(5f), dpi(16f), dpi(5f)) } }
        val spacer = View(this)
        body.addView(spacer, LinearLayout.LayoutParams(MATCH, dpi(20f)))

        val mode = Prefs.str("theme_mode")
        val modeLabel = when (mode) {
            "dark" -> "Dark"
            "transparent" -> "Transparent"
            else -> "Light"
        }
        val themeCard = LinearLayout(this)
        themeCard.orientation = LinearLayout.HORIZONTAL
        themeCard.gravity = Gravity.CENTER_VERTICAL
        themeCard.minimumHeight = dpi(72f)
        themeCard.setPadding(dpi(26f), dpi(12f), dpi(22f), dpi(12f))
        themeCard.background = rippleOn(rrect(C.ROW, dp(22f)), rrect(Color.BLACK, dp(22f)))
        val ttx = LinearLayout(this)
        ttx.orientation = LinearLayout.VERTICAL
        val ta = TextView(this)
        ta.text = "Theme"
        ta.textSize = 14f
        ta.setTextColor(C.TEXT)
        val tb = TextView(this)
        tb.text = "$modeLabel mode (Light / Dark / Transparent)"
        tb.textSize = 13f
        tb.setTextColor(C.TEXT2)
        ttx.addView(ta)
        ttx.addView(tb, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dpi(2.5f) })
        themeCard.addView(ttx, LinearLayout.LayoutParams(0, WRAP, 1f))
        val tiv = ImageView(this)
        tiv.setImageResource(R.drawable.ic_palette)
        if (!C.IS_LIGHT) tiv.setColorFilter(C.TEXT)
        themeCard.addView(tiv, LinearLayout.LayoutParams(dpi(24f), dpi(24f)))
        themeCard.setOnClickListener {
            val labels = listOf("Light", "Dark", "Transparent")
            val values = listOf("light", "dark", "transparent")
            val cur = values.indexOf(mode).coerceAtLeast(0)
            choose("Settings & Launcher Theme", labels, cur) { which ->
                Prefs.put("theme_mode", values[which])
                recreate()
            }
        }
        body.addView(themeCard, lp())

        val cards = listOf(
            arrayOf("Icons", "Set icon size and more", "icons", R.drawable.ic_palette),
            arrayOf("Home screen", "Set Google now panel and more", "home", R.drawable.ic_home),
            arrayOf("Gestures settings", "Configure shake gesture settings", "gestures", R.drawable.ic_touch),
            arrayOf("App drawer", "Customize your app drawer", "drawer", R.drawable.ic_apps),
            arrayOf("Miscellaneous", "Other options", "misc", R.drawable.ic_code),
            arrayOf("Updates", "Sync with GitHub releases", "updates", R.drawable.ic_update),
            arrayOf("About", "Version, features and links", "about", R.drawable.ic_about)
        )
        for (c in cards) {
            val card = LinearLayout(this)
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL
            card.minimumHeight = dpi(72f)
            card.setPadding(dpi(26f), dpi(12f), dpi(22f), dpi(12f))
            card.background = rippleOn(rrect(C.ROW, dp(22f)), rrect(Color.BLACK, dp(22f)))
            val tx = LinearLayout(this)
            tx.orientation = LinearLayout.VERTICAL
            val a = TextView(this)
            a.text = c[0] as String
            a.textSize = 14f
            a.setTextColor(C.TEXT)
            val b = TextView(this)
            b.text = c[1] as String
            b.textSize = 13f
            b.setTextColor(C.TEXT2)
            tx.addView(a)
            tx.addView(b, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dpi(2.5f) })
            card.addView(tx, LinearLayout.LayoutParams(0, WRAP, 1f))
            val iv = ImageView(this)
            iv.setImageResource(c[3] as Int)
            if (!C.IS_LIGHT) iv.setColorFilter(C.TEXT)
            card.addView(iv, LinearLayout.LayoutParams(dpi(24f), dpi(24f)))
            card.setOnClickListener { open(c[2] as String) }
            body.addView(card, lp())
        }
    }

    private fun iconsPage() {
        val packs = IconPack.list(this)
        val cur = Prefs.str("icon_pack")
        val curName = packs.firstOrNull { it.first == cur }?.second ?: "System default"
        val sp = View(this)
        body.addView(sp, LinearLayout.LayoutParams(MATCH, dpi(25f)))
        clickRow("Icon pack", curName) {
            val names = listOf("System default") + packs.map { it.second }
            choose("Icon pack", names) { i ->
                Prefs.put("icon_pack", if (i == 0) "" else packs[i - 1].first)
                render()
            }
        }
        clickRow("Themed Icons", if (Prefs.bool("themed_icons")) "Enabled" else "Disabled") {
            choose("Themed Icons", listOf("Disabled", "Enabled")) { i ->
                Prefs.put("themed_icons", i == 1)
                render()
            }
        }
        switchRow("Apply themed icons to app drawer", "Follow themed icons used on home screen", "themed_drawer")
        switchRow("Force Monochrome themed icons", "Generate monochromatic icons, if it is not provided by the app\n(requires re-toggling of themed icons)", "force_mono")
        val ok = hasNotifAccess()
        val warn = if (ok) null else GlyphView(this, GlyphView.WARN, C.TEXT).also { it.layoutParams = LinearLayout.LayoutParams(dpi(26f), dpi(26f)) }
        clickRow("Notification dots", if (ok) "Notification access granted" else "Notification access needed", warn) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        sliderRow("Icon size", "icon_size", 50, 150, 5, " %")
        sliderRow("Font size", "font_size", 50, 150, 5, " %")
        sliderRow("Max lines for app label", "label_lines", 1, 4, 1, "")
    }

    private fun homePage() {
        section("General", true)
        switchRow("Lock layout", "Prevent icons and widgets from being added, removed or moved", "lock_layout")
        switchRow("Add app icons to home screen", "For new apps", "add_new_icons")
        switchRow("Fill gaps after uninstall", "Shift icons back on all pages except the home page", "fill_gaps")
        switchRow("Double tap to sleep", "Double tap on empty space for screen off", "double_tap_sleep") { on ->
            if (on && !lockServiceOn()) {
                Toast.makeText(this, "Enable the M3 Launcher accessibility service", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        switchRow("Wallpaper scrolling", "Wallpaper scrolling effect for multiple screens", "wp_scroll")
        switchRow("Wallpaper zooming", "Zoom in or out the wallpaper when using drawer", "wp_zoom")
        switchRow("Allow short parallax", "Enable full wallpaper scroll effect on smaller numbers of pages instead of cropping the wallpaper", "short_parallax")
        switchRow("Single page center", "Center wallpaper if only using a single page", "single_page_center")
        section("Interface")
        switchRow("Show status bar", "Show/hide the status bar when viewing the home screen", "status_bar")
        switchRow("Enable status bar shadow", "Add a translucent shadow to the status bar", "status_shadow")
        switchRow("Icon labels on desktop", null, "desktop_labels")
        switchRow("Swipe down for notifications", "Pull down anywhere on home screen to expand status bar", "swipe_down")
        switchRow("Hotseat background", "Add translucent background to the app dock", "hotseat_bg") { render() }
        sliderRow("Background opacity", "hotseat_bg_opacity", 0, 100, 5, " %", Prefs.bool("hotseat_bg"))
        section("Quickspace")
        switchRow("At A Glance", "Show at the top of your home screen", "glance")
        switchRow("Random messages", "Make your companion more lively with random messages", "random_msgs")
        switchRow("Extended style", "Switch to extended style", "extended")
        switchRow("Now playing", "Show the song you're playing", "now_playing") { on ->
            if (on && !hasNotifAccess()) startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        section("Search bar")
        switchRow("Google search bar", "Search bar in the bottom dock", "qsb")
        switchRow("Themed hotseat search bar", "Use themed icons style for search bar", "themed_qsb")
        switchRow("Monochrome search bar theme", "Enable monochrome theme for search bar", "mono_qsb")
        sliderRow("Corner radius", "qsb_radius", 0, 100, 5, " %")
    }

    private fun gesturesPage() {
        val art = GestureArt(this)
        body.addView(art, LinearLayout.LayoutParams(dpi(246f), dpi(246f)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dpi(55f)
            bottomMargin = dpi(28f)
        })
        sliderRow("Shake gesture actions", "shake_action", 0, 4, 1, "", true, listOf("Off", "Flashlight", "Lock screen", "App drawer", "Camera"))
        sliderRow("Shake gestures Intensity", "shake_intensity", 0, 16, 1, "")
        switchRow("Shake to reorganize home", "Shake your device to fill empty gaps on the home screen", "shake_reorganize")
    }

    private fun drawerPage() {
        val sp = View(this)
        body.addView(sp, LinearLayout.LayoutParams(MATCH, dpi(25f)))
        switchRow("App search bar", "Search bar on top of the app drawer", "drawer_search")
        switchRow("Icon labels in drawer", null, "drawer_labels")
        val rows = Prefs.int("drawer_rows")
        clickRow("App grid", Prefs.int("drawer_cols").toString() + " x " + (if (rows == 0) "Auto" else rows.toString())) { gridDialog() }
        sliderRow("Row height", "row_height", 75, 150, 5, " %", rows == 0)
        sliderRow("Background opacity", "drawer_opacity", 0, 100, 5, " %")
    }

    private fun miscPage() {
        val sp = View(this)
        body.addView(sp, LinearLayout.LayoutParams(MATCH, dpi(25f)))
        switchRow("Allow home screen rotation", "When phone is rotated", "rotation")
        switchRow("High refresh rate", "Keep the display at your selected maximum refresh rate while the launcher is open", "max_refresh") { on -> setMaxRefreshRate(on) }
        sliderRow("Launcher vibration intensity", "vibration", 0, 10, 1, "")
        clickRow("Hidden & Protected apps", null) { openProtected() }
        clickRow("Reset settings", "Restore all launcher preferences to default") {
            modernDialog("Reset settings?") { card, d ->
                val msg = TextView(this).apply {
                    text = "This will restore theme, grid, icon size, and gesture settings to defaults."
                    textSize = 14f
                    setTextColor(C.TEXT2)
                    setPadding(dpi(4f), 0, dpi(4f), dpi(14f))
                }
                card.addView(msg)
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.END
                }
                val cancel = TextView(this).apply {
                    text = "Cancel"
                    textSize = 14f
                    setTextColor(C.TEXT2)
                    background = rippleOn(rrect(C.ROW, dp(18f)), rrect(Color.BLACK, dp(18f)))
                    setPadding(dpi(16f), dpi(10f), dpi(16f), dpi(10f))
                    setOnClickListener { d.dismiss() }
                }
                val ok = TextView(this).apply {
                    text = "Reset"
                    textSize = 14f
                    setTextColor(Color.WHITE)
                    background = rippleOn(rrect(C.RED, dp(18f)), rrect(Color.BLACK, dp(18f)))
                    setPadding(dpi(18f), dpi(10f), dpi(18f), dpi(10f))
                    setOnClickListener {
                        Prefs.sp.edit().clear().apply()
                        Prefs.rev++
                        d.dismiss()
                        recreate()
                    }
                }
                row.addView(cancel, LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dpi(10f) })
                row.addView(ok)
                card.addView(row)
            }
        }
        clickRow("Restart", "Restart the launcher manually to apply any pending settings") {
            startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            Handler(Looper.getMainLooper()).postDelayed({ Process.killProcess(Process.myPid()) }, 350)
        }
    }

    private fun gridDialog() {
        val ll = LinearLayout(this)
        ll.orientation = LinearLayout.HORIZONTAL
        ll.gravity = Gravity.CENTER
        ll.setPadding(dpi(24f), dpi(16f), dpi(24f), dpi(8f))
        val cols = NumberPicker(this)
        cols.minValue = 3
        cols.maxValue = 8
        cols.value = Prefs.int("drawer_cols").coerceIn(3, 8)
        cols.wrapSelectorWheel = false
        val rowVals = arrayOf("Auto") + (4..12).map { it.toString() }
        val rows = NumberPicker(this)
        rows.minValue = 0
        rows.maxValue = rowVals.size - 1
        rows.displayedValues = rowVals
        val cur = Prefs.int("drawer_rows")
        rows.value = if (cur <= 0) 0 else (cur - 3).coerceIn(1, rowVals.size - 1)
        rows.wrapSelectorWheel = false
        for ((label, np) in listOf("Columns" to cols, "Rows" to rows)) {
            val c = LinearLayout(this)
            c.orientation = LinearLayout.VERTICAL
            c.gravity = Gravity.CENTER_HORIZONTAL
            val t = TextView(this)
            t.text = label
            t.textSize = 14f
            t.setTextColor(C.TEXT2)
            c.addView(t)
            c.addView(np)
            ll.addView(c, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
        modernDialog("App grid") { card, d ->
            card.addView(ll)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, dpi(10f), 0, 0)
            }
            val cancel = TextView(this).apply {
                text = "Cancel"
                textSize = 14f
                setTextColor(C.TEXT2)
                background = rippleOn(rrect(C.ROW, dp(18f)), rrect(Color.BLACK, dp(18f)))
                setPadding(dpi(16f), dpi(10f), dpi(16f), dpi(10f))
                setOnClickListener { d.dismiss() }
            }
            val ok = TextView(this).apply {
                text = "Apply"
                textSize = 14f
                setTextColor(Color.WHITE)
                background = rippleOn(rrect(C.RED, dp(18f)), rrect(Color.BLACK, dp(18f)))
                setPadding(dpi(18f), dpi(10f), dpi(18f), dpi(10f))
                setOnClickListener {
                    Prefs.put("drawer_cols", cols.value)
                    Prefs.put("drawer_rows", if (rows.value == 0) 0 else rows.value + 3)
                    d.dismiss()
                    render()
                }
            }
            row.addView(cancel, LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dpi(10f) })
            row.addView(ok)
            card.addView(row)
        }
    }

    private fun hiddenPage() {
        val hidden = HashSet(Prefs.strSet("hidden"))
        val locked = HashSet(Prefs.strSet("locked"))
        val pin = pinned ?: (hidden + locked).also { pinned = it }
        toolbar.isFocusableInTouchMode = true
        toolbar.requestFocus()

        val box = LinearLayout(this)
        box.orientation = LinearLayout.HORIZONTAL
        box.gravity = Gravity.CENTER_VERTICAL
        box.background = rrect(C.ROW, dp(24f))
        box.setPadding(dpi(16f), 0, dpi(8f), 0)
        box.addView(GlyphView(this, GlyphView.SEARCH, C.TEXT2), LinearLayout.LayoutParams(dpi(20f), dpi(20f)))
        val search = EditText(this)
        search.hint = "Search apps"
        search.textSize = 16f
        search.setTextColor(C.TEXT)
        search.background = null
        search.setSingleLine()
        search.imeOptions = EditorInfo.IME_ACTION_SEARCH or EditorInfo.IME_FLAG_NO_EXTRACT_UI
        search.setPadding(dpi(12f), 0, 0, 0)
        box.addView(search, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        val clear = FrameLayout(this)
        clear.background = android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x1F000000), null, rrect(Color.BLACK, dp(18f))
        )
        clear.contentDescription = "Clear search"
        clear.addView(GlyphView(this, GlyphView.CLOSE, C.TEXT2), FrameLayout.LayoutParams(dpi(20f), dpi(20f), Gravity.CENTER))
        clear.setOnClickListener { search.text.clear() }
        box.addView(clear, LinearLayout.LayoutParams(dpi(36f), dpi(36f)))
        body.addView(box, LinearLayout.LayoutParams(MATCH, dpi(48f)).apply { setMargins(dpi(16f), dpi(16f), dpi(16f), dpi(12f)) })

        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.setPadding(dpi(25f), 0, dpi(17f), 0)
        head.addView(View(this), LinearLayout.LayoutParams(0, dpi(1f), 1f))
        for (n in listOf("Hidden", "Protected")) {
            val t = TextView(this)
            t.text = n
            t.textSize = 12f
            t.gravity = Gravity.CENTER
            t.setTextColor(C.TEXT2)
            head.addView(t, LinearLayout.LayoutParams(dpi(64f), WRAP).apply { leftMargin = dpi(6f) })
        }
        add(head)

        fun appRow(a: AppInfo): View {
            val key = a.cn.flattenToString()
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(dpi(25f), dpi(8f), dpi(17f), dpi(8f))
            val iv = ImageView(this)
            iv.setImageDrawable(BitmapDrawable(resources, IconCache.get(this, a.cn, true)))
            row.addView(iv, LinearLayout.LayoutParams(dpi(36f), dpi(36f)).apply { rightMargin = dpi(14f) })
            val t = TextView(this)
            t.text = a.label
            t.textSize = 16f
            t.setTextColor(C.TEXT)
            t.setSingleLine()
            t.ellipsize = android.text.TextUtils.TruncateAt.END
            row.addView(t, LinearLayout.LayoutParams(0, WRAP, 1f))
            val s1 = SwitchView(this)
            s1.set(key in hidden, false)
            s1.setOnClickListener {
                val v = !s1.checked
                s1.set(v, true)
                if (v) hidden.add(key) else hidden.remove(key)
                Prefs.putStrSet("hidden", hidden)
            }
            val s2 = SwitchView(this)
            s2.set(key in locked, false)
            s2.setOnClickListener {
                val v = !s2.checked
                s2.set(v, true)
                if (v) locked.add(key) else locked.remove(key)
                Prefs.putStrSet("locked", locked)
            }
            row.addView(s1, LinearLayout.LayoutParams(dpi(57f), dpi(28f)).apply { leftMargin = dpi(10f) })
            row.addView(s2, LinearLayout.LayoutParams(dpi(57f), dpi(28f)).apply { leftMargin = dpi(13f) })
            add(row)
            return row
        }

        val (top, rest) = Model.apps.partition { it.cn.flattenToString() in pin }
        val groups = listOf("Hidden & protected" to top, "All apps" to rest)
            .filter { it.second.isNotEmpty() }
            .map { (label, apps) -> section(label) to apps.map { it.label to appRow(it) } }
        val none = TextView(this)
        none.text = "No apps found"
        none.textSize = 16f
        none.gravity = Gravity.CENTER
        none.setTextColor(C.TEXT2)
        none.setPadding(0, dpi(32f), 0, 0)
        add(none)

        fun filter(q: String) {
            var total = 0
            for ((title, rows) in groups) {
                var count = 0
                for ((label, row) in rows) {
                    val match = label.contains(q.trim(), true)
                    row.visibility = if (match) View.VISIBLE else View.GONE
                    if (match) count++
                }
                title.visibility = if (count > 0) View.VISIBLE else View.GONE
                total += count
            }
            none.visibility = if (total == 0) View.VISIBLE else View.GONE
        }

        search.setText(query)
        filter(query)
        clear.visibility = if (query.isEmpty()) View.INVISIBLE else View.VISIBLE
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                clear.visibility = if (query.isEmpty()) View.INVISIBLE else View.VISIBLE
                filter(query)
            }
        })
        search.setOnEditorActionListener { v, _, _ ->
            getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(v.windowToken, 0)
            toolbar.requestFocus()
            true
        }
        search.setOnFocusChangeListener { _, focused ->
            if (focused) scroll.postDelayed({ scroll.smoothScrollTo(0, body.top + box.top - toolbar.height - dpi(8f)) }, 250)
        }
        scroll.post { body.minimumHeight = scroll.height - toolbar.height }
    }

    private fun paragraph(value: String) {
        val t = TextView(this)
        t.text = value
        t.textSize = 14f
        t.setTextColor(C.TEXT2)
        t.setLineSpacing(dp(3f), 1f)
        t.setPadding(dpi(25f), dpi(6f), dpi(25f), dpi(6f))
        add(t)
    }

    private fun infoRow(title: String, summary: String) {
        val row = baseRow()
        row.background = rrect(C.ROW, dp(22f))
        row.addView(texts(title, summary), LinearLayout.LayoutParams(0, WRAP, 1f))
        addOption(row)
    }

    private fun button(label: String, filled: Boolean, onClick: () -> Unit) {
        val t = TextView(this)
        t.text = label
        t.textSize = 16f
        t.gravity = Gravity.CENTER
        t.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        t.setTextColor(if (filled) Color.WHITE else C.TEXT)
        t.background = rippleOn(rrect(if (filled) C.RED else C.TOP, dp(24f)), rrect(Color.BLACK, dp(24f)))
        t.setOnClickListener { onClick() }
        body.addView(t, LinearLayout.LayoutParams(MATCH, dpi(48f)).apply { setMargins(dpi(25f), dpi(10f), dpi(25f), 0) })
    }

    private fun link(title: String, summary: String, url: String) {
        clickRow(title, summary) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkUpdate() {
        updateStatus = "Syncing with GitHub\u2026"
        render()
        Updater.check(this) { rel, err ->
            if (err != null) {
                updateStatus = err
            } else if (rel != null) {
                updateStatus = "Update available: ${rel.tag} (${Updater.formatSize(rel.sizeBytes)})"
                Updater.showMiniPopup(this, rel)
            } else {
                updateStatus = "You are up to date (v${Updater.versionName(this)})"
            }
            if (!isDestroyed) render()
        }
    }

    private fun updatesPage() {
        section("Installed", true)
        clickRow("M3 Launcher v" + Updater.versionName(this), updateStatus ?: "Tap to check GitHub Releases") {
            checkUpdate()
        }
        switchRow("Auto-check updates", "Check GitHub Releases automatically", "auto_update")
        val rel = Updater.latest
        if (rel != null && rel.version != Updater.versionName(this).removePrefix("v")) {
            section("Available Update (${rel.tag})")
            infoRow("Package Size", Updater.formatSize(rel.sizeBytes))
            if (rel.notes.isNotEmpty()) paragraph(rel.notes)
            button("Download & Install (${Updater.formatSize(rel.sizeBytes)})", true) {
                Updater.showMiniPopup(this, rel)
            }
        }
        section("Repository")
        link("GitHub Releases", "View all versions & changelogs", "${Updater.REPO_URL}/releases")
        link("Source code", "github.com/madh3swaran/M3-Launcher", Updater.REPO_URL)
    }

    private fun aboutPage() {
        val repoUrl = Updater.REPO_URL
        val icon = ImageView(this)
        icon.setImageResource(R.mipmap.ic_launcher)
        body.addView(icon, LinearLayout.LayoutParams(dpi(88f), dpi(88f)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dpi(28f)
        })
        val name = TextView(this)
        name.text = "M3 Launcher"
        name.textSize = 24f
        name.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        name.gravity = Gravity.CENTER
        name.setTextColor(C.TEXT)
        name.setPadding(0, dpi(12f), 0, 0)
        add(name)
        val badge = TextView(this)
        badge.text = "v" + Updater.versionName(this) + "  \u2022  Native Kotlin"
        badge.textSize = 13f
        badge.gravity = Gravity.CENTER
        badge.setTextColor(C.RED)
        badge.setPadding(0, dpi(4f), 0, dpi(8f))
        add(badge)

        section("Developer")
        val devCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rippleOn(rrect(C.ROW, dp(22f)), rrect(Color.BLACK, dp(22f)))
            setPadding(dpi(20f), dpi(16f), dpi(20f), dpi(16f))
            setOnClickListener {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/madh3swaran"))) } catch (_: Exception) {}
            }
        }
        val avatar = TextView(this).apply {
            text = "M3"
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rrect(C.RED, dp(22f))
        }
        devCard.addView(avatar, LinearLayout.LayoutParams(dpi(44f), dpi(44f)).apply { rightMargin = dpi(16f) })
        devCard.addView(texts("madh3swaran", "Creator & Lead Developer \u2022 github.com/madh3swaran"), LinearLayout.LayoutParams(0, WRAP, 1f))
        addOption(devCard)

        section("About")
        paragraph("Ultra-lightweight, zero-bloat Android launcher built on pure Android Framework APIs with spring physics, Light/Dark/Transparent themes, and fluent system navigation.")
        section("Source & Releases")
        link("Source code", "github.com/madh3swaran/M3-Launcher", repoUrl)
        link("Releases", "Download APKs & changelogs", "$repoUrl/releases")
        section("System Details")
        infoRow("Version", Updater.versionName(this))
        infoRow("Package", packageName)
        infoRow("Architecture", "Pure Framework \u2022 Zero AndroidX")
        infoRow("Requires", "Android 8.0 (API 26) or newer")
    }
}
