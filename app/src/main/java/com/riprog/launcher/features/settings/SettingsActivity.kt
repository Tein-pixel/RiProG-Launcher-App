package com.riprog.launcher.features.settings

import com.riprog.launcher.core.theme.ThemeUtils
import com.riprog.launcher.core.theme.ThemeManager
import com.riprog.launcher.core.preferences.LauncherPreferences
import com.riprog.launcher.features.main.AutoDimmingBackground
import com.riprog.launcher.R
import com.riprog.launcher.data.icons.IconPackManager

import androidx.activity.ComponentActivity
import android.app.Activity
import android.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.core.content.ContextCompat
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.util.TypedValue
import android.view.*
import android.widget.*
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SettingsActivity : ComponentActivity() {

    private lateinit var settingsManager: LauncherPreferences
    private lateinit var recyclerView: RecyclerView
    private var autoDimmingBackground: AutoDimmingBackground? = null

    private lateinit var themedContext: Context
    private lateinit var rootContainer: FrameLayout
    private lateinit var contentLayer: FrameLayout
    private lateinit var closeBtn: ImageView
    private val themeUpdateHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var themeUpdateRunnable: Runnable? = null

    override fun attachBaseContext(newBase: Context) {
        val sm = LauncherPreferences(newBase)
        super.attachBaseContext(ThemeManager.applyThemeToContext(newBase, sm.themeMode))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        settingsManager = LauncherPreferences(this)
        themedContext = ThemeManager.applyThemeToContext(this, settingsManager.themeMode)
        ThemeManager.applyThemeMode(this, settingsManager.themeMode)

        val w = window
        w.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        WindowCompat.setDecorFitsSystemWindows(w, false)
        ThemeUtils.applyWindowBlur(w, settingsManager.isAcrylic)

        rootContainer = FrameLayout(this)

        autoDimmingBackground = AutoDimmingBackground(this, rootContainer, settingsManager)

        contentLayer = FrameLayout(this)
        contentLayer.background = ThemeUtils.getThemedSurface(themedContext, settingsManager, 0f)
        rootContainer.addView(contentLayer, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))

        recyclerView = RecyclerView(this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.isVerticalScrollBarEnabled = false
        recyclerView.clipToPadding = false

        recyclerView.setPadding(dpToPx(24), dpToPx(32), dpToPx(24), dpToPx(32))

        contentLayer.addView(recyclerView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))

        closeBtn = ImageView(this)
        this.closeBtn.setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
        val adaptiveColor = ThemeUtils.getAdaptiveColor(themedContext, settingsManager, true)
        this.closeBtn.setColorFilter(adaptiveColor)
        closeBtn.alpha = 0.6f
        closeBtn.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12))
        closeBtn.setOnClickListener { finish() }
        val closeLp = FrameLayout.LayoutParams(dpToPx(48), dpToPx(48), Gravity.TOP or Gravity.END)
        contentLayer.addView(closeBtn, closeLp)

        ViewCompat.setOnApplyWindowInsetsListener(closeBtn) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val lp = v.layoutParams as FrameLayout.LayoutParams
            lp.topMargin = systemBars.top + dpToPx(16)
            lp.rightMargin = dpToPx(16)
            v.layoutParams = lp
            insets
        }

        ViewCompat.setOnApplyWindowInsetsListener(recyclerView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                dpToPx(24),
                systemBars.top + dpToPx(32),
                dpToPx(24),
                systemBars.bottom + dpToPx(32)
            )
            insets
        }

        setupAdapter()
        setContentView(rootContainer)
    }

    override fun onResume() {
        super.onResume()
        autoDimmingBackground?.updateDimVisibility()
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        applyThemeUpdates()
    }

    private fun applyThemeUpdates() {
        themedContext = ThemeManager.applyThemeToContext(this, settingsManager.themeMode)

        contentLayer.background = ThemeUtils.getThemedSurface(themedContext, settingsManager, 0f)

        val adaptiveColor = ThemeUtils.getAdaptiveColor(themedContext, settingsManager, true)
        closeBtn.setColorFilter(adaptiveColor)

        ThemeUtils.applyWindowBlur(window, settingsManager.isAcrylic)
        ThemeUtils.updateStatusBarContrast(this)
        autoDimmingBackground?.updateDimVisibility()

        recyclerView.adapter?.notifyDataSetChanged()
    }

    private fun refreshTheme() {
        themeUpdateRunnable?.let { themeUpdateHandler.removeCallbacks(it) }
        themeUpdateRunnable = Runnable {
            applyThemeUpdates()
        }
        themeUpdateHandler.postDelayed(themeUpdateRunnable!!, 100)
    }

    private fun setupAdapter() {
        val items = mutableListOf<SettingItem>()
        items.add(SettingItem(SettingType.TITLE))

        items.add(SettingItem(SettingType.CATEGORY, titleString = getString(R.string.category_home), iconRes = R.drawable.ic_layout))
        items.add(SettingItem(SettingType.TOGGLE, titleRes = R.string.setting_freeform, summaryRes = R.string.setting_freeform_summary, isChecked = settingsManager.isFreeformHome, onToggle = {
            settingsManager.isFreeformHome = it
        }))
        items.add(SettingItem(SettingType.TOGGLE, titleRes = R.string.setting_hide_labels, summaryRes = R.string.setting_hide_labels_summary, isChecked = settingsManager.isHideLabels, onToggle = {
            settingsManager.isHideLabels = it
        }))

        items.add(SettingItem(SettingType.CATEGORY, titleString = getString(R.string.category_appearance), iconRes = R.drawable.ic_wallpaper))
        items.add(SettingItem(SettingType.THEME))
        items.add(SettingItem(SettingType.STYLE))
        items.add(SettingItem(SettingType.ICON_PACK))
        items.add(SettingItem(SettingType.TOGGLE, titleRes = R.string.setting_darken_wallpaper, summaryRes = R.string.setting_darken_wallpaper_summary, isChecked = settingsManager.isDarkenWallpaper, onToggle = {
            settingsManager.isDarkenWallpaper = it
            autoDimmingBackground?.updateDimVisibility()
        }))

        items.add(SettingItem(SettingType.CATEGORY, titleString = getString(R.string.category_about), iconRes = R.drawable.ic_info))
        items.add(SettingItem(SettingType.ABOUT))

        recyclerView.adapter = SettingsAdapter(items)
    }

    private enum class SettingType {
        TITLE, CATEGORY, TOGGLE, THEME, STYLE, ICON_PACK, ABOUT
    }

    private data class SettingItem(
        val type: SettingType,
        val titleRes: Int = 0,
        val summaryRes: Int = 0,
        val iconRes: Int = 0,
        val titleString: String? = null,
        var isChecked: Boolean = false,
        val onToggle: ((Boolean) -> Unit)? = null,
    )

    private inner class SettingsAdapter(val items: List<SettingItem>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemViewType(position: Int): Int = items[position].type.ordinal
        override fun getItemCount(): Int = items.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val context = parent.context
            val type = SettingType.entries[viewType]

            return when (type) {
                SettingType.TITLE -> {
                    val titleLayout = LinearLayout(context)
                    titleLayout.orientation = LinearLayout.HORIZONTAL
                    titleLayout.gravity = Gravity.CENTER_VERTICAL
                    titleLayout.setPadding(0, 0, 0, dpToPx(32))

                    val titleIcon = ImageView(context)
                    titleIcon.setImageResource(R.drawable.ic_settings)
                    val iconParams = LinearLayout.LayoutParams(dpToPx(32), dpToPx(32))
                    iconParams.rightMargin = dpToPx(12)
                    titleLayout.addView(titleIcon, iconParams)

                    val titleText = TextView(context)
                    titleText.setText(R.string.title_settings)
                    titleText.textSize = 32f
                    titleText.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                    titleLayout.addView(titleText)
                    TitleViewHolder(titleLayout, titleIcon, titleText)
                }
                SettingType.CATEGORY -> {
                    val layout = LinearLayout(context)
                    layout.orientation = LinearLayout.HORIZONTAL
                    layout.gravity = Gravity.CENTER_VERTICAL
                    layout.setPadding(0, dpToPx(24), 0, dpToPx(12))
                    CategoryViewHolder(layout)
                }
                SettingType.TOGGLE -> {
                    val item = LinearLayout(context)
                    item.orientation = LinearLayout.HORIZONTAL
                    item.gravity = Gravity.CENTER_VERTICAL
                    item.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))

                    val textLayout = LinearLayout(context)
                    textLayout.orientation = LinearLayout.VERTICAL
                    val textParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    item.addView(textLayout, textParams)

                    val titleView = TextView(context)
                    titleView.textSize = 18f
                    textLayout.addView(titleView)

                    val summaryView = TextView(context)
                    summaryView.textSize = 14f
                    textLayout.addView(summaryView)

                    val toggle = Switch(context)
                    toggle.isClickable = false
                    item.addView(toggle)

                    val lp = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    lp.bottomMargin = dpToPx(8)
                    item.layoutParams = lp
                    ToggleViewHolder(item, titleView, summaryView, toggle)
                }
                SettingType.THEME, SettingType.STYLE, SettingType.ICON_PACK -> {
                    val item = LinearLayout(context)
                    item.orientation = LinearLayout.VERTICAL
                    item.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))

                    val titleView = TextView(context)
                    titleView.setText(
                        when (type) {
                            SettingType.THEME -> R.string.setting_theme_mode
                            SettingType.STYLE -> R.string.setting_theme_style
                            else -> R.string.setting_icon_pack
                        }
                    )
                    titleView.textSize = 18f
                    item.addView(titleView)

                    val optionsLayout = LinearLayout(context)
                    optionsLayout.orientation = LinearLayout.HORIZONTAL
                    optionsLayout.setPadding(0, dpToPx(8), 0, 0)
                    item.addView(optionsLayout)

                    val lp = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    lp.bottomMargin = dpToPx(8)
                    item.layoutParams = lp
                    ThemeViewHolder(item, titleView, optionsLayout)
                }
                SettingType.ABOUT -> {
                    val aboutContent = TextView(context)
                    aboutContent.setTextColor(ContextCompat.getColor(context, R.color.foreground_dim))
                    aboutContent.setLinkTextColor(ContextCompat.getColor(context, R.color.accent_blue))
                    aboutContent.textSize = 14f
                    aboutContent.setPadding(0, 0, 0, dpToPx(32))
                    SimpleViewHolder(aboutContent)
                }
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val item = items[position]
            val adaptiveColor = ThemeUtils.getAdaptiveColor(themedContext, settingsManager, true)
            val dimColor = ContextCompat.getColor(themedContext, R.color.foreground_dim)

            when (item.type) {
                SettingType.TITLE -> {
                    val h = holder as TitleViewHolder
                    h.icon.setColorFilter(adaptiveColor)
                    h.title.setTextColor(adaptiveColor)
                }
                SettingType.CATEGORY -> {
                    val h = holder as CategoryViewHolder
                    val layout = h.itemView as LinearLayout
                    layout.removeAllViews()
                    if (item.iconRes != 0) {
                        val icon = ImageView(themedContext)
                        icon.setImageResource(item.iconRes)
                        icon.setColorFilter(adaptiveColor)
                        val lp = LinearLayout.LayoutParams(dpToPx(20), dpToPx(20))
                        lp.rightMargin = dpToPx(8)
                        layout.addView(icon, lp)
                    }
                    val tv = TextView(themedContext)
                    tv.text = item.titleString
                    tv.textSize = 14f
                    tv.setTypeface(null, Typeface.BOLD)
                    tv.setTextColor(adaptiveColor)
                    tv.isAllCaps = true
                    layout.addView(tv)
                }
                SettingType.TOGGLE -> {
                    val h = holder as ToggleViewHolder
                    ThemeManager.applySettingItemStyle(themedContext, h.itemView as LinearLayout, settingsManager)
                    h.title.setText(item.titleRes)
                    h.title.setTextColor(adaptiveColor)
                    h.summary.setText(item.summaryRes)
                    h.summary.setTextColor(dimColor)
                    h.toggle.isChecked = item.isChecked
                    h.itemView.setOnClickListener {
                        val newState = !h.toggle.isChecked
                        h.toggle.isChecked = newState
                        item.isChecked = newState
                        item.onToggle?.invoke(newState)
                    }
                }
                SettingType.THEME -> {
                    val h = holder as ThemeViewHolder
                    ThemeManager.applySettingItemStyle(themedContext, h.itemView as LinearLayout, settingsManager)
                    h.title.setTextColor(adaptiveColor)
                    h.options.removeAllViews()
                    val modes = arrayOf(getString(R.string.theme_system), getString(R.string.theme_light), getString(R.string.theme_dark))
                    val values = arrayOf("system", "light", "dark")
                    val current = settingsManager.themeMode

                    for (i in modes.indices) {
                        val index = i
                        val option = TextView(themedContext)
                        option.text = modes[i]
                        option.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
                        option.textSize = 14f

                        val isSelected = values[i] == current
                        option.setTextColor(if (isSelected) adaptiveColor else dimColor)

                        if (isSelected) {
                            val gd = GradientDrawable()
                            gd.setColor(ContextCompat.getColor(themedContext, R.color.search_background))
                            gd.cornerRadius = dpToPx(8).toFloat()
                            option.background = gd
                        }

                        option.setOnClickListener {
                            settingsManager.themeMode = values[index]
                            ThemeManager.applyThemeMode(this@SettingsActivity, values[index])
                            refreshTheme()
                        }

                        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        h.options.addView(option, lp)
                        option.gravity = Gravity.CENTER
                    }
                }
                SettingType.STYLE -> {
                    val h = holder as ThemeViewHolder
                    ThemeManager.applySettingItemStyle(themedContext, h.itemView as LinearLayout, settingsManager)
                    h.title.setTextColor(adaptiveColor)
                    h.options.removeAllViews()
                    val styles = arrayOf(getString(R.string.theme_style_standard), getString(R.string.theme_style_acrylic))
                    val values = arrayOf(false, true)
                    val current = settingsManager.isAcrylic

                    for (i in styles.indices) {
                        val index = i
                        val option = TextView(themedContext)
                        option.text = styles[i]
                        option.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
                        option.textSize = 14f

                        val isSelected = values[i] == current
                        option.setTextColor(if (isSelected) adaptiveColor else dimColor)

                        if (isSelected) {
                            val gd = GradientDrawable()
                            gd.setColor(ContextCompat.getColor(themedContext, R.color.search_background))
                            gd.cornerRadius = dpToPx(8).toFloat()
                            option.background = gd
                        }

                        option.setOnClickListener {
                            settingsManager.isAcrylic = values[index]
                            refreshTheme()
                        }

                        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        h.options.addView(option, lp)
                        option.gravity = Gravity.CENTER
                    }
                }
                SettingType.ICON_PACK -> {
                    val h = holder as ThemeViewHolder
                    ThemeManager.applySettingItemStyle(themedContext, h.itemView as LinearLayout, settingsManager)
                    h.title.setTextColor(adaptiveColor)
                    h.options.removeAllViews()

                    val selectedPackage = settingsManager.iconPackPackageName
                    val selectedLabel = if (selectedPackage.isNullOrEmpty()) {
                        getString(R.string.setting_icon_pack_default)
                    } else {
                        IconPackManager.getInstalledIconPacks(this@SettingsActivity)
                            .firstOrNull { it.packageName == selectedPackage }
                            ?.label ?: getString(R.string.setting_icon_pack_default)
                    }

                    val choice = TextView(themedContext)
                    choice.text = "$selectedLabel  ›"
                    choice.textSize = 14f
                    choice.setTextColor(adaptiveColor)
                    choice.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
                    choice.setOnClickListener { showIconPackPicker() }
                    h.options.addView(
                        choice,
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    )
                    h.itemView.setOnClickListener { showIconPackPicker() }
                }
                SettingType.ABOUT -> {
                    val tv = holder.itemView as TextView
                    tv.setTextColor(dimColor)
                    tv.setLinkTextColor(ContextCompat.getColor(themedContext, R.color.accent_blue))
                    tv.setText(R.string.about_content)
                    Linkify.addLinks(tv, Linkify.WEB_URLS)
                    tv.movementMethod = LinkMovementMethod.getInstance()
                }
            }
        }
    }

    private class SimpleViewHolder(view: View) : RecyclerView.ViewHolder(view)
    private class TitleViewHolder(view: View, val icon: ImageView, val title: TextView) : RecyclerView.ViewHolder(view)
    private class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view)
    private class ToggleViewHolder(view: View, val title: TextView, val summary: TextView, val toggle: Switch) : RecyclerView.ViewHolder(view)
    private class ThemeViewHolder(view: View, val title: TextView, val options: LinearLayout) : RecyclerView.ViewHolder(view)
    private fun showIconPackPicker() {
        val packs = IconPackManager.getInstalledIconPacks(this)
        val entries = ArrayList<String>()
        entries.add(getString(R.string.setting_icon_pack_default))
        entries.addAll(packs.map { it.label })

        val currentPackage = settingsManager.iconPackPackageName
        val selectedIndex = packs.indexOfFirst { it.packageName == currentPackage }
            .let { if (currentPackage == null || it < 0) 0 else it + 1 }

        AlertDialog.Builder(this)
            .setTitle(R.string.setting_icon_pack)
            .setSingleChoiceItems(entries.toTypedArray(), selectedIndex) { dialog, which ->
                val selectedPackage = packs.getOrNull(which - 1)?.packageName
                dialog.dismiss()
                if (settingsManager.iconPackPackageName != selectedPackage) {
                    settingsManager.iconPackPackageName = selectedPackage
                    setResult(Activity.RESULT_OK)
                    finish()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), resources.displayMetrics
        ).toInt()
    }
}
