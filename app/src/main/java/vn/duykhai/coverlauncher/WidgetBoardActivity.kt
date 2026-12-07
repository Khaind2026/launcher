package vn.duykhai.coverlauncher

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class WidgetBoardActivity : Activity() {
    private lateinit var host: AppWidgetHost
    private lateinit var manager: AppWidgetManager
    private lateinit var board: LinearLayout
    private val prefs by lazy { getSharedPreferences("cover_widgets", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manager = AppWidgetManager.getInstance(this)
        host = AppWidgetHost(this, HOST_ID)
        host.startListening()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            setBackgroundColor(0xFF10131A.toInt())
        }
        root.addView(TextView(this).apply {
            text = "WIDGET BOARD"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 0, 0, dp(8))
        })
        root.addView(TextView(this).apply {
            text = "Thêm widget Android được hệ thống cho phép. Một số widget có thể chỉ hiển thị trên màn hình chính."
            textSize = 12f
            setTextColor(0xFFB9C4D4.toInt())
            setPadding(0, 0, 0, dp(12))
        })
        root.addView(Button(this).apply {
            text = "＋ Thêm widget"
            isAllCaps = false
            setOnClickListener { pickWidget() }
        })
        val scroll = ScrollView(this)
        board = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(board)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(Button(this).apply {
            text = "Đóng"
            isAllCaps = false
            setOnClickListener { finish() }
        })
        setContentView(root)
        restoreWidgets()
    }

    private fun pickWidget() {
        val id = host.allocateAppWidgetId()
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        }
        runCatching { startActivityForResult(intent, REQUEST_PICK) }
            .onFailure {
                host.deleteAppWidgetId(id)
                Toast.makeText(this, "Không thể mở bộ chọn widget: ${it.message}", Toast.LENGTH_LONG).show()
            }
        pendingWidgetId = id
    }

    @Deprecated("Deprecated by Android; retained for compatibility with the system widget picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK) return
        val id = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
            ?: pendingWidgetId
        if (resultCode == RESULT_OK && id > 0) {
            val info = manager.getAppWidgetInfo(id)
            if (info != null) {
                val ids = prefs.getStringSet("ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                ids.add(id.toString())
                prefs.edit().putStringSet("ids", ids).apply()
                addWidget(id)
            } else {
                host.deleteAppWidgetId(id)
            }
        } else if (id > 0) {
            host.deleteAppWidgetId(id)
        }
        pendingWidgetId = -1
    }

    private fun restoreWidgets() {
        val ids = prefs.getStringSet("ids", emptySet()).orEmpty()
        ids.mapNotNull { it.toIntOrNull() }.forEach { id ->
            if (manager.getAppWidgetInfo(id) != null) addWidget(id)
        }
    }

    private fun addWidget(id: Int) {
        val info = manager.getAppWidgetInfo(id) ?: return
        val view: AppWidgetHostView = host.createView(this, id, info)
        view.setAppWidget(id, info)
        board.addView(view, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(12)
        })
    }

    override fun onDestroy() {
        runCatching { host.stopListening() }
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val HOST_ID = 0xD00
        private const val REQUEST_PICK = 704
    }

    private var pendingWidgetId: Int = -1
}
