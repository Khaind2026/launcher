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
        nav.addView(navButton("ỨNG DỤNG", "apps"), LinearLayout.LayoutParams(0, dp(42), 1f))
        nav.addView(navButton("MÀN HÌNH", "display"), LinearLayout.LayoutParams(0, dp(42), 1f))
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
        if (currentTab == "display") renderDisplayTab() else renderAppsTab()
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

