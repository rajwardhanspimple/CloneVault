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
        WebSandboxTemplate("whatsapp", "WhatsApp", "Messaging", "https://web.whatsapp.com", "com.whatsapp", 5),
        WebSandboxTemplate("telegram", "Telegram", "Messaging", "https://web.telegram.org", "org.telegram.messenger", 1),
        WebSandboxTemplate("instagram", "Instagram", "Social", "https://www.instagram.com", "com.instagram.android", 6),
        WebSandboxTemplate("facebook", "Facebook", "Social", "https://m.facebook.com", "com.facebook.katana", 7),
        WebSandboxTemplate("x", "X / Twitter", "Social", "https://x.com", "com.twitter.android", 0),
        WebSandboxTemplate("tiktok", "TikTok", "Social", "https://www.tiktok.com", "com.zhiliaoapp.musically", 4),
        WebSandboxTemplate("snapchat", "Snapchat", "Social", "https://web.snapchat.com", "com.snapchat.android", 2),
        WebSandboxTemplate("reddit", "Reddit", "Community", "https://www.reddit.com", "com.reddit.frontpage", 2),
        WebSandboxTemplate("discord", "Discord", "Messaging", "https://discord.com/app", "com.discord", 3),
        WebSandboxTemplate("gmail", "Gmail", "Mail & Work", "https://mail.google.com", "com.google.android.gm", 4),
        WebSandboxTemplate("contacts", "Google Contacts", "Productivity", "https://contacts.google.com", "com.google.android.contacts", 1),
        WebSandboxTemplate("youtube", "YouTube", "Media", "https://m.youtube.com", "com.google.android.youtube", 4),
        WebSandboxTemplate("spotify", "Spotify", "Media", "https://open.spotify.com", "com.spotify.music", 5),
        WebSandboxTemplate("github", "GitHub", "Developer", "https://github.com", "com.github.android", 7),
        WebSandboxTemplate("linkedin", "LinkedIn", "Work", "https://www.linkedin.com", "com.linkedin.android", 1),
        WebSandboxTemplate("notion", "Notion", "Productivity", "https://www.notion.so", "notion.id", 0),
        WebSandboxTemplate("amazon", "Amazon", "Shopping", "https://www.amazon.com", "com.amazon.mShop.android.shopping", 2),
    )

    private val knownWebCounterparts: Map<String, String> = mapOf(
        "com.whatsapp" to "https://web.whatsapp.com",
        "com.whatsapp.w4b" to "https://web.whatsapp.com",
        "org.telegram.messenger" to "https://web.telegram.org",
        "org.telegram.messenger.web" to "https://web.telegram.org",
        "com.instagram.android" to "https://www.instagram.com",
        "com.twitter.android" to "https://x.com",
        "com.reddit.frontpage" to "https://www.reddit.com",
        "com.discord" to "https://discord.com/app",
        "com.google.android.gm" to "https://mail.google.com",
        "com.google.android.contacts" to "https://contacts.google.com",
        "com.android.contacts" to "https://contacts.google.com",
        "com.google.android.calendar" to "https://calendar.google.com",
        "com.android.calendar" to "https://calendar.google.com",
        "com.google.android.apps.messaging" to "https://messages.google.com/web",
        "com.android.messaging" to "https://messages.google.com/web",
        "com.google.android.apps.photos" to "https://photos.google.com",
        "com.google.android.keep" to "https://keep.google.com",
        "com.google.android.apps.docs" to "https://drive.google.com",
        "com.google.android.apps.docs.editors.docs" to "https://docs.google.com",
        "com.google.android.apps.docs.editors.sheets" to "https://sheets.google.com",
        "com.google.android.apps.docs.editors.slides" to "https://slides.google.com",
        "com.google.android.apps.meetings" to "https://meet.google.com",
        "com.google.android.apps.tachyon" to "https://meet.google.com",
        "com.google.android.apps.maps" to "https://maps.google.com",
        "com.google.android.googlequicksearchbox" to "https://www.google.com",
        "com.android.vending" to "https://play.google.com",
        "com.google.android.youtube" to "https://m.youtube.com",
        "com.google.android.apps.youtube.music" to "https://music.youtube.com",
        "com.github.android" to "https://github.com",
        "com.linkedin.android" to "https://www.linkedin.com",
        "com.facebook.katana" to "https://m.facebook.com",
        "com.facebook.orca" to "https://www.messenger.com",
        "com.spotify.music" to "https://open.spotify.com",
        "com.zhiliaoapp.musically" to "https://www.tiktok.com",
        "com.ss.android.ugc.trill" to "https://www.tiktok.com",
        "com.snapchat.android" to "https://web.snapchat.com",
        "com.amazon.mShop.android.shopping" to "https://www.amazon.com",
        "com.netflix.mediaclient" to "https://www.netflix.com",
        "com.pinterest" to "https://www.pinterest.com",
        "tv.twitch.android.app" to "https://m.twitch.tv",
        "com.android.chrome" to "https://duckduckgo.com",
        "org.mozilla.firefox" to "https://duckduckgo.com",
        "com.brave.browser" to "https://duckduckgo.com",
        "com.microsoft.emmx" to "https://duckduckgo.com",
        "com.microsoft.office.outlook" to "https://outlook.live.com",
        "com.slack" to "https://app.slack.com",
        "us.zoom.videomeetings" to "https://app.zoom.us/wc",
        "com.dropbox.android" to "https://www.dropbox.com",
        "com.paypal.android.p2pmobile" to "https://www.paypal.com",
        "com.openai.chatgpt" to "https://chatgpt.com",
        "notion.id" to "https://www.notion.so",
    )

    fun findWebCounterpart(packageName: String, appName: String = ""): String? {
        knownWebCounterparts[packageName]?.let { return it }
        val lowerName = appName.trim().lowercase()
        return when {
            lowerName == "contacts" || lowerName == "google contacts" -> "https://contacts.google.com"
            lowerName == "calendar" || lowerName == "google calendar" -> "https://calendar.google.com"
            lowerName == "messages" -> "https://messages.google.com/web"
            lowerName == "photos" -> "https://photos.google.com"
            lowerName == "gmail" -> "https://mail.google.com"
            lowerName == "drive" -> "https://drive.google.com"
            lowerName == "maps" -> "https://maps.google.com"
            lowerName == "youtube" -> "https://m.youtube.com"
            lowerName == "chrome" -> "https://duckduckgo.com"
            else -> null
        }
    }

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
                    suggestedWebUrl = findWebCounterpart(pkg, label),
                )
            )
        }

        return results.sortedBy { it.appName.lowercase() }
    }
}
