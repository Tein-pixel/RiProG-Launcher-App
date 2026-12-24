package com.riprog.launcher.data.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class InstalledIconPack(val packageName: String, val label: String)

object IconPackManager {
    private val themeActions = arrayOf(
        "org.adw.ActivityStarter.THEMES",
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.anddoes.launcher.THEME",
        "com.gau.go.launcherex.theme"
    )

    private data class IconMappings(
        val exactComponents: Map<String, String>,
        val packageFallbacks: Map<String, String>
    )

    private val mappingsCache = ConcurrentHashMap<String, IconMappings>()

    fun getInstalledIconPacks(context: Context): List<InstalledIconPack> {
        val packageManager = context.packageManager
        val found = LinkedHashMap<String, InstalledIconPack>()
        for (action in themeActions) {
            for (resolveInfo in queryThemeActivities(packageManager, Intent(action))) {
                val activityInfo = resolveInfo.activityInfo ?: continue
                val packageName = activityInfo.packageName
                if (packageName == context.packageName || found.containsKey(packageName)) continue
                val label = resolveInfo.loadLabel(packageManager)?.toString()
                    ?.takeIf { it.isNotBlank() } ?: packageName
                found[packageName] = InstalledIconPack(packageName, label)
            }
        }
        return found.values.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    fun loadIconDrawable(
        context: Context,
        iconPackPackage: String,
        appPackage: String,
        activityClass: String
    ): Drawable? {
        return try {
            val packContext = context.createPackageContext(iconPackPackage, Context.CONTEXT_RESTRICTED)
            val mappings = getMappings(iconPackPackage, packContext)
            val componentKey = activityClass.takeIf { it.isNotBlank() }
                ?.let { normalizeComponent("$appPackage/$it")?.first }
            val drawableName = componentKey?.let { mappings.exactComponents[it] }
                ?: mappings.packageFallbacks[appPackage]
                ?: return null
            val resources = packContext.resources
            val drawableId = resources.getIdentifier(drawableName, "drawable", iconPackPackage)
                .takeIf { it != 0 }
                ?: resources.getIdentifier(drawableName, "mipmap", iconPackPackage)
                    .takeIf { it != 0 }
                ?: return null
            packContext.getDrawable(drawableId)
        } catch (ignored: Exception) {
            null
        }
    }

    fun clearMappingsCache() {
        mappingsCache.clear()
    }

    private fun getMappings(packageName: String, packContext: Context): IconMappings {
        return mappingsCache[packageName] ?: synchronized(mappingsCache) {
            mappingsCache[packageName] ?: readMappings(packContext).also {
                mappingsCache[packageName] = it
            }
        }
    }

    private fun readMappings(packContext: Context): IconMappings {
        val exact = LinkedHashMap<String, String>()
        val fallback = LinkedHashMap<String, String>()
        val resources = packContext.resources
        val packageName = packContext.packageName

        try {
            val xmlId = resources.getIdentifier("appfilter", "xml", packageName)
            if (xmlId != 0) {
                val parser = resources.getXml(xmlId)
                try { parseMappings(parser, exact, fallback) } finally { parser.close() }
            }
        } catch (ignored: Exception) {
        }

        if (exact.isEmpty()) {
            try {
                val rawId = resources.getIdentifier("appfilter", "raw", packageName)
                if (rawId != 0) {
                    resources.openRawResource(rawId).use { input ->
                        val parser = Xml.newPullParser()
                        parser.setInput(input, "UTF-8")
                        parseMappings(parser, exact, fallback)
                    }
                }
            } catch (ignored: Exception) {
            }
        }

        if (exact.isEmpty()) {
            try {
                packContext.assets.open("appfilter.xml").use { input ->
                    val parser = Xml.newPullParser()
                    parser.setInput(input, "UTF-8")
                    parseMappings(parser, exact, fallback)
                }
            } catch (ignored: Exception) {
            }
        }
        return IconMappings(exact, fallback)
    }

    private fun parseMappings(
        parser: XmlPullParser,
        exact: MutableMap<String, String>,
        fallback: MutableMap<String, String>
    ) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    val normalized = normalizeComponent(component)
                    if (normalized != null) {
                        val name = drawable.substringAfterLast('/').removePrefix("@drawable/")
                        if (name.isNotBlank()) {
                            exact[normalized.first] = name
                            if (!fallback.containsKey(normalized.second)) {
                                fallback[normalized.second] = name
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }
    }

    private fun normalizeComponent(value: String): Pair<String, String>? {
        var component = value.trim()
        val start = component.indexOf('{')
        val end = component.lastIndexOf('}')
        if (start >= 0 && end > start) component = component.substring(start + 1, end)
        val separator = component.indexOf('/')
        if (separator <= 0 || separator == component.lastIndex) return null
        val packageName = component.substring(0, separator)
        var className = component.substring(separator + 1)
        if (className.startsWith(".")) className = packageName + className
        else if (!className.contains('.')) className = "$packageName.$className"
        return "$packageName/$className" to packageName
    }

    @Suppress("DEPRECATION")
    private fun queryThemeActivities(packageManager: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }
    }
}
