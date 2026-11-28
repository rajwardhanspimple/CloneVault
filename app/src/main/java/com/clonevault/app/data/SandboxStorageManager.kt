package com.clonevault.app.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.clonevault.app.MainActivity
import com.clonevault.app.ui.theme.CloneAccentPalette
import java.io.File

object SandboxStorageManager {
    const val EXTRA_LAUNCH_CLONE_ID = "extra_launch_clone_id"

    /** Returns (and creates) the private directory on disk for a Space or app profile. */
    fun ensureIsolatedSpaceDirectory(context: Context, profileKey: String): File {
        val dir = File(File(context.filesDir, "clone_spaces"), profileKey)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /** Wipes this Space/profile's private directory inside CloneVault storage. */
    fun wipeCloneStorage(profileKey: String, context: Context? = null): Boolean {
        val ctx = context ?: return false
        val dir = File(File(ctx.filesDir, "clone_spaces"), profileKey)
        return if (dir.exists()) {
            runCatching { dir.deleteRecursively() }.getOrDefault(false)
        } else {
            true
        }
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

    fun launchHostApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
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
