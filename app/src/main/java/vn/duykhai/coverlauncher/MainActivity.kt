package vn.duykhai.coverlauncher

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("cover_launcher", Context.MODE_PRIVATE) }
    private val displayManager by lazy { getSystemService(DISPLAY_SERVICE) as DisplayManager }
    private var selectedDisplayId: Int
        get() = prefs.getInt("target_display_id", Display.DEFAULT_DISPLAY)
        set(value) { prefs.edit().putInt("target_display_id", value).apply() }

    private var currentTab = "apps"
    private var searchText = ""
    private lateinit var content: LinearLayout
    private lateinit var appGrid: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderShell()
        renderCurrentTab()
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) renderCurrentTab()
    }

    private fun renderShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(18), dp(14), dp(12))
            setBackgroundColor(0xFF10131A.toInt())
        }
        root.addView(TextView(this).apply {
            text = "DUYKHAI COVER"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, dp(3))
        })
        root.addView(TextView(this).apply {
            text = "Flip 5 / Flip 6 • Cover tools"
            textSize = 12f
            setTextColor(0xFF9BA7B8.toInt())
            setPadding(0, 0, 0, dp(12))
        })
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        nav.addView(navButton("APP", "apps"), LinearLayout.LayoutParams(0, dp(42), 1f))
        nav.addView(navButton("WIDGET", "widgets"), LinearLayout.LayoutParams(0, dp(42), 1f))
        nav.addView(navButton("THÔNG BÁO", "notifications"), LinearLayout.LayoutParams(0, dp(42), 1f))
        nav.addView(navButton("TOOLS", "tools"), LinearLayout.LayoutParams(0, dp(42), 1f))
        root.addView(nav)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        root.addView(content, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun navButton(label: String, tab: String) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setOnClickListener {
            currentTab = tab
            renderCurrentTab()
        }
    }

    private fun renderCurrentTab() {
        content.removeAllViews()
        when (currentTab) {
            "display" -> renderDisplayTab()
            "widgets" -> renderWidgetsTab()
            "notifications" -> renderNotificationsTab()
            "tools" -> renderToolsTab()
            else -> renderAppsTab()
        }
    }

    private fun renderWidgetsTab() {
        content.addView(infoText("Bảng widget Android: thêm và sắp xếp các widget được hệ thống cho phép."))
        content.addView(Button(this).apply {
            text = "Mở bảng widget"
            isAllCaps = false
            setOnClickListener { startActivity(Intent(this@MainActivity, WidgetBoardActivity::class.java)) }
        })
        content.addView(infoText("Widget được lưu trên thiết bị. Khả năng hiển thị trên màn hình ngoài phụ thuộc cơ chế cover screen của Samsung và từng widget."))
    }

    private fun renderNotificationsTab() {
        content.addView(TextView(this).apply {
            text = "TRUNG TÂM THÔNG BÁO"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        content.addView(Button(this).apply {
            text = "Cấp quyền đọc thông báo"
            isAllCaps = false
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        })
        val entries = CoverNotificationListener.snapshot
        if (entries.isEmpty()) {
            content.addView(infoText("Chưa có thông báo được đọc. Hãy cấp quyền truy cập thông báo cho DuyKhai Cover."))
        } else {
            entries.forEach { entry ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(10), dp(9), dp(10), dp(9))
                    setBackgroundColor(0xFF1A202B.toInt())
                    addView(TextView(this@MainActivity).apply {
                        text = entry.appName
                        textSize = 11f
                        setTextColor(0xFF75B7FF.toInt())
                    })
                    addView(TextView(this@MainActivity).apply {
                        text = entry.title.ifBlank { "(Không có tiêu đề)" }
                        textSize = 14f
                        setTextColor(0xFFFFFFFF.toInt())
                    })
                    addView(TextView(this@MainActivity).apply {
                        text = entry.text
                        textSize = 12f
                        setTextColor(0xFFB9C4D4.toInt())
                        maxLines = 4
                    })
                    setOnClickListener {
                        runCatching { entry.contentIntent?.send() }
                            .onFailure {
                                Toast.makeText(this@MainActivity, "Không mở được thông báo này", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
                content.addView(card, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) })
            }
        }
        content.addView(Button(this).apply {
            text = "Làm mới"
            isAllCaps = false
            setOnClickListener { renderNotificationsTab() }
        })
    }

    private fun renderToolsTab() {
        content.addView(TextView(this).apply {
            text = "CÔNG CỤ HỆ THỐNG"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        val actions: List<Pair<String, () -> Unit>> = listOf(
            "Chẩn đoán màn hình" to {
                currentTab = "display"
                renderCurrentTab()
            },
            "Quyền Trợ năng" to { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            "Quyền đọc thông báo" to { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
            "Cài đặt hiển thị" to { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) },
            "Cài đặt nhà phát triển" to { startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
        )
        actions.forEach { (label, action) ->
            content.addView(Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener { action() }
            })
        }
        content.addView(infoText("ADB/Shizuku, phản chiếu màn hình, điều khiển cảm ứng và AI Bubble sẽ được triển khai thành các module riêng. Chúng chưa được bật trong bản build này."))
    }

    private fun renderAppsTab() {
        val search = EditText(this).apply {
            hint = "Tìm ứng dụng..."
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF8C96A6.toInt())
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(0xFF202633.toInt())
            setText(searchText)
        }
        content.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(46)
        ))

        val selected = findDisplay(selectedDisplayId)
        content.addView(TextView(this).apply {
            text = if (selected != null && selected.displayId != Display.DEFAULT_DISPLAY) {
                "Màn hình đích: ${displayLabel(selected)}"
            } else {
                "Màn hình đích: Màn hình chính (chưa chọn được màn hình phụ)"
            }
            textSize = 12f
            setTextColor(0xFFB9C4D4.toInt())
            setPadding(0, dp(8), 0, dp(8))
        })
        content.addView(Button(this).apply {
            text = "Chọn màn hình đích"
            isAllCaps = false
            setOnClickListener {
                currentTab = "display"
                renderCurrentTab()
            }
        })

        val scroll = ScrollView(this)
        appGrid = GridLayout(this).apply {
            columnCount = 4
            alignmentMode = GridLayout.ALIGN_BOUNDS
            useDefaultMargins = true
        }
        scroll.addView(appGrid)
        content.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        search.addTextChangedListener(SimpleTextWatcher { value ->
            searchText = value
            populateAppGrid()
        })
        populateAppGrid()
    }

    private fun populateAppGrid() {
        if (!::appGrid.isInitialized) return
        appGrid.removeAllViews()
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).distinctBy { it.activityInfo.packageName }
            .filter { it.loadLabel(packageManager).toString().contains(searchText, true) }
            .sortedWith(compareByDescending<android.content.pm.ResolveInfo> {
                isFavorite(it.activityInfo.packageName)
            }.thenBy { it.loadLabel(packageManager).toString().lowercase() })

        apps.forEach { resolved ->
            val packageName = resolved.activityInfo.packageName
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(9), dp(3), dp(9))
                isClickable = true
                isFocusable = true
                setOnClickListener { launchApp(packageName) }
                setOnLongClickListener {
                    toggleFavorite(packageName)
                    Toast.makeText(
                        this@MainActivity,
                        if (isFavorite(packageName)) "Đã thêm yêu thích" else "Đã bỏ yêu thích",
                        Toast.LENGTH_SHORT
                    ).show()
                    populateAppGrid()
                    true
                }
            }
            item.addView(ImageView(this).apply {
                setImageDrawable(resolved.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
            })
            item.addView(TextView(this).apply {
                val star = if (isFavorite(packageName)) "★ " else ""
                text = star + resolved.loadLabel(packageManager).toString()
                textSize = 10.5f
                maxLines = 2
                gravity = Gravity.CENTER
                setTextColor(0xFFF4F5F7.toInt())
                setPadding(0, dp(5), 0, 0)
            })
            appGrid.addView(item, GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
    }

    private fun renderAppGrid() {
        populateAppGrid()
    }


    private fun renderDisplayTab() {
        val displays = displayManager.displays.sortedBy { it.displayId }
        content.addView(TextView(this).apply {
            text = "CHẨN ĐOÁN MÀN HÌNH"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        content.addView(TextView(this).apply {
            text = "Chọn màn hình đích để thử mở ứng dụng. Samsung có thể không công khai màn hình cover như một display riêng."
            textSize = 12f
            setTextColor(0xFFB9C4D4.toInt())
            setPadding(0, dp(6), 0, dp(10))
        })
        if (displays.isEmpty()) {
            content.addView(infoText("Android không trả về display nào."))
            return
        }
        displays.forEach { display ->
            val metrics = DisplayDiagnostics.describe(display)
            val isSelected = display.displayId == selectedDisplayId
            content.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(9), dp(10), dp(9))
                setBackgroundColor(if (isSelected) 0xFF26354A.toInt() else 0xFF1A202B.toInt())
                addView(TextView(this@MainActivity).apply {
                    text = (if (isSelected) "✓ ĐANG CHỌN • " else "") + displayLabel(display)
                    textSize = 14f
                    setTextColor(0xFFFFFFFF.toInt())
                    setTypeface(null, android.graphics.Typeface.BOLD)
                })
                addView(TextView(this@MainActivity).apply {
                    text = metrics
                    textSize = 11f
                    setTextColor(0xFFB9C4D4.toInt())
                    setPadding(0, dp(5), 0, dp(5))
                })
                addView(Button(this@MainActivity).apply {
                    text = if (isSelected) "Đang chọn" else "Chọn màn hình này"
                    isAllCaps = false
                    isEnabled = !isSelected
                    setOnClickListener {
                        selectedDisplayId = display.displayId
                        renderDisplayTab()
                    }
                })
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) })
        }
        content.addView(Button(this).apply {
            text = "Mở cài đặt Trợ năng"
            isAllCaps = false
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        content.addView(Button(this).apply {
            text = "Làm mới danh sách màn hình"
            isAllCaps = false
            setOnClickListener { renderDisplayTab() }
        })
    }

    private fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(this, "Không thể mở ứng dụng này", Toast.LENGTH_SHORT).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        try {
            if (selectedDisplayId == Display.DEFAULT_DISPLAY) {
                startActivity(intent)
            } else {
                val options = ActivityOptions.makeBasic()
                    .setLaunchDisplayId(selectedDisplayId)
                    .toBundle()
                startActivity(intent, options)
            }
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Samsung/Android từ chối mở trên display đã chọn: ${error.localizedMessage ?: error.javaClass.simpleName}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun findDisplay(id: Int): Display? =
        displayManager.displays.firstOrNull { it.displayId == id }

    private fun displayLabel(display: Display): String =
        "${display.name} (ID ${display.displayId})"

    private fun infoText(value: String) = TextView(this).apply {
        text = value
        setTextColor(0xFFB9C4D4.toInt())
        setPadding(0, dp(8), 0, dp(8))
    }

    private fun isFavorite(packageName: String): Boolean =
        prefs.getStringSet("favorites", emptySet())?.contains(packageName) == true

    private fun toggleFavorite(packageName: String) {
        val values = prefs.getStringSet("favorites", emptySet())?.toMutableSet() ?: mutableSetOf()
        if (!values.add(packageName)) values.remove(packageName)
        prefs.edit().putStringSet("favorites", values).apply()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

private class SimpleTextWatcher(val changed: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        changed(s?.toString().orEmpty())
    }
    override fun afterTextChanged(s: android.text.Editable?) = Unit
}
