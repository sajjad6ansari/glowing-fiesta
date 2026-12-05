package com.clearfix.lite

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private val ink = Color.rgb(24, 43, 39)
    private val muted = Color.rgb(111, 128, 122)
    private val green = Color.rgb(22, 160, 133)
    private lateinit var list: LinearLayout
    private lateinit var count: TextView
    private var apps: List<ApplicationInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(245, 248, 247)
        window.navigationBarColor = Color.rgb(245, 248, 247)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        render()
        loadApps()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(12))
            setBackgroundColor(Color.rgb(245, 248, 247))
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val mark = TextView(this).apply {
            text = "C"; textSize = 23f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            background = rounded(green, 15); layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            typeface = Typeface.DEFAULT_BOLD
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        heading.addView(label("Clearfix Lite", 22f, ink, true))
        heading.addView(label("A cleaner, lighter phone", 13f, muted, false))
        header.addView(mark); header.addView(heading)
        root.addView(header)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(Color.WHITE, 20)
        }
        val small = label("APP MANAGEMENT", 11f, green, true)
        hero.addView(small)
        hero.addView(label("Your apps,\none tap away.", 25f, ink, true).apply { setPadding(0, dp(8), 0, dp(6)) })
        hero.addView(label("Open Android settings for an app and clear its cache using the system controls.", 14f, muted, false))
        count = label("Loading installed apps…", 13f, muted, true).apply { setPadding(0, dp(16), 0, 0) }
        hero.addView(count)
        root.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(22) })

        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(22), 0, dp(10)) }
        row.addView(label("Installed apps", 18f, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label("CACHE TOOLS", 10f, muted, true))
        root.addView(row)

        val scroll = ScrollView(this).apply { isFillViewport = true; overScrollMode = View.OVER_SCROLL_NEVER }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = label("Private by design • No ads • No account", 11f, muted, false).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun loadApps() {
        val pm = packageManager
        apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
        count.text = "${apps.size} launchable apps found"
        list.removeAllViews()
        if (apps.isEmpty()) {
            list.addView(label("No launchable apps found.", 14f, muted, false).apply { setPadding(4, 18, 4, 18) })
            return
        }
        apps.forEach { info ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(10), dp(10)); background = rounded(Color.WHITE, 16)
            }
            val icon = ImageView(this).apply {
                setImageDrawable(pm.getApplicationIcon(info)); scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
            }
            val names = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(8), 0) }
            names.addView(label(pm.getApplicationLabel(info).toString(), 15f, ink, true))
            names.addView(label(info.packageName, 10f, muted, false))
            val button = TextView(this).apply {
                text = "Open"; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
                setTextColor(green); setPadding(dp(13), dp(9), dp(13), dp(9)); background = rounded(Color.rgb(230, 247, 242), 12)
                setOnClickListener { openAppSettings(info.packageName) }
            }
            row.addView(icon)
            row.addView(names, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(button)
            list.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
        }
    }

    private fun openAppSettings(packageName: String) {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open app settings on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
