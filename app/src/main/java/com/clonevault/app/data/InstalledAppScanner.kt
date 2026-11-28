package com.clonevault.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

data class InstalledAppInfo(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val icon: Drawable?,
)

object InstalledAppScanner {
    fun scanInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = runCatching {
            pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        }.getOrDefault(emptyList())

        val seenPackages = HashSet<String>()
        val results = mutableListOf<InstalledAppInfo>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == selfPkg || !seenPackages.add(pkg)) continue

            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
            val icon = runCatching { info.loadIcon(pm) }.getOrNull()
            val version = runCatching {
                pm.getPackageInfo(pkg, 0).versionName.orEmpty()
            }.getOrDefault("")

            results.add(
                InstalledAppInfo(
                    appName = label,
                    packageName = pkg,
                    versionName = version.ifBlank { "1.0" },
                    icon = icon,
                )
            )
        }

        return results.sortedBy { it.appName.lowercase() }
    }
}
