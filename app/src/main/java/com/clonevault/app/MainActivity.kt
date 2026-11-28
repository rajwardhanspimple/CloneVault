package com.clonevault.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.clonevault.app.data.SandboxStorageManager
import com.clonevault.app.ui.CloneVaultApp
import com.clonevault.app.ui.CloneVaultViewModel
import com.clonevault.app.ui.theme.CloneVaultTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CloneVaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        handleIncomingShortcut(intent)
        setContent {
            CloneVaultTheme(darkTheme = true) {
                CloneVaultApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShortcut(intent)
    }

    private fun handleIncomingShortcut(intent: Intent?) {
        val cloneId = intent?.getLongExtra(SandboxStorageManager.EXTRA_LAUNCH_CLONE_ID, -1L) ?: -1L
        if (cloneId > 0L) {
            viewModel.handleShortcutLaunch(cloneId)
        }
    }
}
