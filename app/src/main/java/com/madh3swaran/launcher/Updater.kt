package com.madh3swaran.launcher

import android.app.Activity
import android.app.Dialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object Updater {
    const val REPO_URL = "https://github.com/madh3swaran/M3-Launcher"
    private const val API_URL = "https://api.github.com/repos/madh3swaran/M3-Launcher/releases/latest"

    data class Release(
        val tag: String,
        val version: String,
        val notes: String,
        val apkUrl: String?,
        val sizeBytes: Long,
        val htmlUrl: String
    )

    private val ui = Handler(Looper.getMainLooper())
    var latest: Release? = null

    fun versionName(c: Context): String = try {
        @Suppress("DEPRECATION")
        c.packageManager.getPackageInfo(c.packageName, 0).versionName ?: "2.0"
    } catch (_: Exception) {
        "2.0"
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) String.format("%.2f MB", mb) else String.format("%.0f KB", kb)
    }

    fun check(c: Context, onResult: (Release?, String?) -> Unit) {
        Thread {
            try {
                val con = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 10000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "M3-Launcher")
                }
                val code = con.responseCode
                if (code == 200) {
                    val json = JSONObject(con.inputStream.bufferedReader().use { it.readText() })
                    val tag = json.optString("tag_name", "").trim()
                    val ver = tag.removePrefix("v").trim()
                    val notes = json.optString("body", "").trim()
                    val html = json.optString("html_url", "$REPO_URL/releases")
                    val assets = json.optJSONArray("assets")
                    var apkUrl: String? = null
                    var size = 0L
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val a = assets.getJSONObject(i)
                            val name = a.optString("name", "")
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                apkUrl = a.optString("browser_download_url", null)
                                size = a.optLong("size", 0L)
                                break
                            }
                        }
                    }
                    val rel = Release(tag, ver, notes, apkUrl, size, html)
                    latest = rel
                    val cur = versionName(c).removePrefix("v").trim()
                    val hasUpdate = ver.isNotEmpty() && ver != cur
                    ui.post { onResult(if (hasUpdate) rel else null, null) }
                } else if (code == 404) {
                    ui.post { onResult(null, "No GitHub releases published yet") }
                } else {
                    ui.post { onResult(null, "GitHub returned HTTP $code") }
                }
                con.disconnect()
            } catch (_: Exception) {
                ui.post { onResult(null, "Could not reach GitHub") }
            }
        }.start()
    }

    fun showMiniPopup(act: Activity, rel: Release) {
        if (act.isFinishing || act.isDestroyed) return
        val d = Dialog(act)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setGravity(Gravity.BOTTOM)
            attributes = attributes.apply {
                y = act.dpi(24f)
            }
        }

        val w = minOf(act.resources.displayMetrics.widthPixels - act.dpi(32f), act.dpi(380f))
        val root = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            background = rrect(C.CARD, act.dp(26f))
            setPadding(act.dpi(20f), act.dpi(18f), act.dpi(20f), act.dpi(18f))
        }

        val header = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(act).apply {
            text = "Update Available • ${rel.tag}"
            textSize = 17f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(C.TEXT)
        }
        val sizeBadge = TextView(act).apply {
            text = formatSize(rel.sizeBytes)
            textSize = 12f
            setTextColor(C.RED)
            background = rrect(C.ROW, act.dp(12f))
            setPadding(act.dpi(10f), act.dpi(4f), act.dpi(10f), act.dpi(4f))
        }
        header.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(sizeBadge)
        root.addView(header)

        if (rel.notes.isNotEmpty()) {
            val notes = TextView(act).apply {
                text = rel.notes.lines().take(4).joinToString("\n")
                textSize = 13f
                setTextColor(C.TEXT2)
                setPadding(0, act.dpi(8f), 0, act.dpi(4f))
            }
            root.addView(notes)
        }

        val progressWrap = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, act.dpi(10f), 0, act.dpi(6f))
        }
        val progressBar = ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
        }
        val progressText = TextView(act).apply {
            text = "Starting download…"
            textSize = 12f
            setTextColor(C.TEXT2)
            setPadding(0, act.dpi(4f), 0, 0)
        }
        progressWrap.addView(progressBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        progressWrap.addView(progressText)
        root.addView(progressWrap)

        val actions = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, act.dpi(12f), 0, 0)
        }
        val laterBtn = TextView(act).apply {
            text = "Later"
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(C.TEXT2)
            background = rippleOn(rrect(C.ROW, act.dp(18f)), rrect(Color.BLACK, act.dp(18f)))
            setPadding(act.dpi(16f), act.dpi(10f), act.dpi(16f), act.dpi(10f))
            setOnClickListener { d.dismiss() }
        }
        val dlBtn = TextView(act).apply {
            text = if (rel.apkUrl != null) "Download (${formatSize(rel.sizeBytes)})" else "Open GitHub"
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            background = rippleOn(rrect(C.RED, act.dp(18f)), rrect(Color.BLACK, act.dp(18f)))
            setPadding(act.dpi(18f), act.dpi(10f), act.dpi(18f), act.dpi(10f))
        }
        actions.addView(laterBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            rightMargin = act.dpi(10f)
        })
        actions.addView(dlBtn)
        root.addView(actions)

        dlBtn.setOnClickListener {
            val url = rel.apkUrl
            if (url == null) {
                try {
                    act.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rel.htmlUrl)))
                } catch (_: Exception) {}
                d.dismiss()
                return@setOnClickListener
            }
            if (Build.VERSION.SDK_INT >= 26 && !act.packageManager.canRequestPackageInstalls()) {
                Toast.makeText(act, "Allow M3 Launcher to install updates", Toast.LENGTH_LONG).show()
                try {
                    act.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${act.packageName}")))
                } catch (_: Exception) {}
                return@setOnClickListener
            }
            dlBtn.isEnabled = false
            dlBtn.alpha = 0.5f
            progressWrap.visibility = View.VISIBLE
            downloadAndInstall(act, url, rel.sizeBytes, progressBar, progressText, d)
        }

        d.setContentView(root, ViewGroup.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT))
        d.show()
    }

    private fun downloadAndInstall(
        act: Activity,
        apkUrl: String,
        expectedBytes: Long,
        bar: ProgressBar,
        status: TextView,
        dialog: Dialog
    ) {
        Thread {
            val outFile = File(act.cacheDir, "m3-update.apk")
            try {
                val con = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "M3-Launcher")
                }
                if (con.responseCode != 200) throw IllegalStateException("HTTP ${con.responseCode}")
                val total = if (con.contentLengthLong > 0) con.contentLengthLong else expectedBytes
                con.inputStream.use { input ->
                    outFile.outputStream().use { output ->
                        val buf = ByteArray(16384)
                        var readTotal = 0L
                        var lastUi = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n <= 0) break
                            output.write(buf, 0, n)
                            readTotal += n
                            val now = System.currentTimeMillis()
                            if (now - lastUi > 100 || readTotal == total) {
                                lastUi = now
                                val pct = if (total > 0) ((readTotal * 100) / total).toInt().coerceIn(0, 100) else 0
                                val msg = if (total > 0) "${formatSize(readTotal)} / ${formatSize(total)} ($pct%)" else formatSize(readTotal)
                                ui.post {
                                    bar.isIndeterminate = total <= 0
                                    bar.progress = pct
                                    status.text = msg
                                }
                            }
                        }
                    }
                }
                con.disconnect()
                ui.post {
                    status.text = "Installing update…"
                    installApk(act, outFile)
                    dialog.dismiss()
                }
            } catch (e: Exception) {
                ui.post {
                    status.text = "Download failed: ${e.message ?: "error"}"
                }
            }
        }.start()
    }

    private fun installApk(c: Context, file: File) {
        try {
            val pi = c.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            val sid = pi.createSession(params)
            val session = pi.openSession(sid)
            file.inputStream().use { inp ->
                session.openWrite("base.apk", 0, file.length()).use { out ->
                    inp.copyTo(out)
                    session.fsync(out)
                }
            }
            val flags = if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
            val intent = Intent(c, LauncherActivity::class.java)
            val pending = PendingIntent.getActivity(c, sid, intent, flags)
            session.commit(pending.intentSender)
            session.close()
        } catch (e: Exception) {
            Toast.makeText(c, "Install error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
