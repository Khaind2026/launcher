package vn.duykhai.coverlauncher

import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

private const val COVER_DISPLAY_ID = 1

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
            setPadding(0, 0, 0, dp(10))
        }
        root.addView(heading)

        val setup = Button(this).apply {
            text = "Bật quyền Trợ năng"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        root.addView(setup)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
            alignmentMode = GridLayout.ALIGN_BOUNDS
            useDefaultMargins = true
        }

        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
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
                setOnClickListener { launchApp(info.packageName) }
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

        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(this, "Không thể mở ứng dụng này", Toast.LENGTH_SHORT).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

        try {
            val options = ActivityOptions.makeBasic()
                .setLaunchDisplayId(COVER_DISPLAY_ID)
                .toBundle()
            val service = CoverLaunchAccessibility.instance
            if (service != null) {
                service.startActivity(intent, options)
            } else {
                startActivity(intent, options)
                Toast.makeText(this, "Chưa bật Trợ năng; nếu Samsung chặn, hãy bật quyền rồi thử lại.", Toast.LENGTH_LONG).show()
            }
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Không mở được trên màn hình ngoài: ${error.localizedMessage ?: error.javaClass.simpleName}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
