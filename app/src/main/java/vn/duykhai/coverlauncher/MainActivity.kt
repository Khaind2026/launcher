package vn.duykhai.coverlauncher

import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderAppGrid()
    }

    private fun renderAppGrid() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(16))
            setBackgroundColor(0xFF10131A.toInt())
        }

        val heading = TextView(this).apply {
            text = "DuyKhai Cover Launcher"
            textSize = 21f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }
        root.addView(heading)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
            alignmentMode = GridLayout.ALIGN_BOUNDS
            useDefaultMargins = true
        }

        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            0
        ).distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        apps.forEach { resolved ->
            val info = resolved.activityInfo
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))
                isClickable = true
                isFocusable = true
                setOnClickListener { launchOnCurrentDisplay(info.packageName) }
            }

            val icon = ImageView(this).apply {
                setImageDrawable(resolved.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
            }
            val label = TextView(this).apply {
                text = resolved.loadLabel(packageManager)
                textSize = 11f
                maxLines = 2
                gravity = Gravity.CENTER
                setTextColor(0xFFF4F5F7.toInt())
                setPadding(0, dp(6), 0, 0)
            }
            item.addView(icon)
            item.addView(label)

            val cell = GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            grid.addView(item, cell)
        }

        if (apps.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Không tìm thấy ứng dụng có thể mở."
                setTextColor(0xFFFFFFFF.toInt())
            }
            root.addView(empty)
        }

        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun launchOnCurrentDisplay(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent == null) {
            Toast.makeText(this, "Không thể mở ứng dụng này", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val displayId = display?.displayId
            val options = ActivityOptions.makeBasic()
            if (displayId != null && displayId != 0) {
                options.launchDisplayId = displayId
            }
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent, options.toBundle())
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Firmware không cho phép mở ứng dụng trên màn hình hiện tại: ${error.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
