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
    val suggestedWebUrl: String?,
)

data class WebSandboxTemplate(
    val id: String,
    val name: String,
    val category: String,
    val url: String,
    val packageHint: String,
    val defaultAccentIndex: Int,
)

object InstalledAppScanner {
    val webTemplates: List<WebSandboxTemplate> = listOf(
        WebSandboxTemplate("whatsapp", "WhatsApp Web", "Messaging", "https://web.whatsapp.com", "com.whatsapp", 5),
        WebSandboxTemplate("telegram", "Telegram Web", "Messaging", "https://web.telegram.org", "org.telegram.messenger", 1),
        WebSandboxTemplate("instagram", "Instagram", "Social", "https://www.instagram.com", "com.instagram.android", 6),
        WebSandboxTemplate("x", "X / Twitter", "Social", "https://x.com", "com.twitter.android", 0),
        WebSandboxTemplate("reddit", "Reddit", "Community", "https://www.reddit.com", "com.reddit.frontpage", 2),
        WebSandboxTemplate("discord", "Discord", "Messaging", "https://discord.com/app", "com.discord", 3),
        WebSandboxTemplate("gmail", "Gmail", "Mail & Work", "https://mail.google.com", "com.google.android.gm", 4),
        WebSandboxTemplate("github", "GitHub", "Developer", "https://github.com", "com.github.android", 7),
        WebSandboxTemplate("linkedin", "LinkedIn", "Work", "https://www.linkedin.com", "com.linkedin.android", 1),
        WebSandboxTemplate("notion", "Notion", "Productivity", "https://www.notion.so", "notion.id", 0),
    )

    private val knownWebCounterparts: Map<String, String> = mapOf(
        "com.whatsapp" to "https://web.whatsapp.com",
        "org.telegram.messenger" to "https://web.telegram.org",
        "com.instagram.android" to "https://www.instagram.com",
        "com.twitter.android" to "https://x.com",
        "com.reddit.frontpage" to "https://www.reddit.com",
        "com.discord" to "https://discord.com/app",
        "com.google.android.gm" to "https://mail.google.com",
        "com.github.android" to "https://github.com",
        "com.linkedin.android" to "https://www.linkedin.com",
        "com.facebook.katana" to "https://m.facebook.com",
        "com.google.android.youtube" to "https://m.youtube.com",
        "com.spotify.music" to "https://open.spotify.com",
    )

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
                    suggestedWebUrl = knownWebCounterparts[pkg],
                )
            )
        }

        return results.sortedBy { it.appName.lowercase() }
    }
}
