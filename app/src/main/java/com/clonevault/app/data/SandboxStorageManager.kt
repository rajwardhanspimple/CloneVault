package com.clonevault.app.data

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.provider.Settings
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.annotation.UiThread
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.clonevault.app.MainActivity
import com.clonevault.app.ui.theme.CloneAccentPalette

object SandboxStorageManager {
    const val EXTRA_LAUNCH_CLONE_ID = "extra_launch_clone_id"

    fun isMultiProfileSupported(): Boolean {
        return runCatching {
            WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)
        }.getOrDefault(false)
    }

    fun isManagedProfileSupported(context: Context): Boolean {
        return runCatching {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)
        }.getOrDefault(false)
    }

    /**
     * Binds a WebView instance to its clone-specific isolated storage profile
     * (separate cookies, localStorage, IndexedDB, and cache on disk).
     */
    @UiThread
    fun attachIsolatedProfile(webView: WebView, clone: CloneInstanceEntity): Boolean {
        if (!isMultiProfileSupported()) return false
        return runCatching {
            val profileStore = ProfileStore.getInstance()
            val profile = profileStore.getOrCreateProfile(clone.storageProfileKey)
            WebViewCompat.setProfile(webView, clone.storageProfileKey)
            val cookieManager = profile.cookieManager
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(webView, !clone.blockThirdPartyCookies)
            true
        }.getOrDefault(false)
    }

    /**
     * Wipes ONLY this clone's isolated cookies, web storage, and on-disk profile.
     * Leaves the original app and all other clones completely untouched.
     */
    @UiThread
    fun wipeCloneStorage(profileKey: String): Boolean {
        if (isMultiProfileSupported()) {
            return runCatching {
                val store = ProfileStore.getInstance()
                val existing = store.getProfile(profileKey)
                existing?.cookieManager?.removeAllCookies(null)
                existing?.cookieManager?.flush()
                existing?.webStorage?.deleteAllData()
                store.deleteProfile(profileKey)
                true
            }.getOrDefault(false)
        }
        return runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
            true
        }.getOrDefault(false)
    }

    fun pinCloneShortcut(context: Context, clone: CloneInstanceEntity): Boolean {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_LAUNCH_CLONE_ID, clone.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val iconBitmap = renderShortcutBitmap(clone)
        val shortcut = ShortcutInfoCompat.Builder(context, "clone_${clone.id}_${clone.storageProfileKey}")
            .setShortLabel(clone.displayName.take(24))
            .setLongLabel("${clone.displayName} (${clone.deviceModel})")
            .setIcon(IconCompat.createWithBitmap(iconBitmap))
            .setIntent(intent)
            .build()

        return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }

    fun launchOriginalApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openWorkProfileSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_SYNC_SETTINGS),
            Intent(Settings.ACTION_ADD_ACCOUNT),
            Intent(Settings.ACTION_PRIVACY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolved = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (resolved) return true
        }
        return false
    }

    fun openDeviceProvisioningGuide(context: Context): Boolean {
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            openWorkProfileSettings(context)
        }
    }

    private fun renderShortcutBitmap(clone: CloneInstanceEntity): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accentColor = CloneAccentPalette[clone.accentColorIndex.coerceIn(0, CloneAccentPalette.lastIndex)].toArgb()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F1925.toInt() }
        canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), 44f, 44f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawRoundRect(RectF(10f, 10f, size - 10f, size - 10f), 38f, 38f, borderPaint)

        val initials = clone.displayName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "CV" }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val yPos = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(initials, size / 2f, yPos, textPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawCircle(size - 38f, size - 38f, 24f, badgePaint)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF090D14.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val badgeY = (size - 38f) - ((badgeTextPaint.descent() + badgeTextPaint.ascent()) / 2f)
        canvas.drawText("${clone.badgeNumber}", size - 38f, badgeY, badgeTextPaint)
        return bitmap
    }
}
