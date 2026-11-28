package com.clonevault.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clonevault.app.data.CloneInstanceEntity
import com.clonevault.app.data.CloneVaultDatabase
import com.clonevault.app.data.CloneVaultRepository
import com.clonevault.app.data.DeviceIdentityTools
import com.clonevault.app.data.InstalledAppInfo
import com.clonevault.app.data.InstalledAppScanner
import com.clonevault.app.data.IsolationMode
import com.clonevault.app.data.RealDeviceSnapshot
import com.clonevault.app.data.SandboxStorageManager
import com.clonevault.app.data.WebSandboxTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaultTab {
    VAULT,
    CATALOG,
    DEVICE,
}

sealed interface VaultDestination {
    data class Tabs(val tab: VaultTab = VaultTab.VAULT) : VaultDestination
    data class Editor(val draft: CloneInstanceEntity, val isNew: Boolean) : VaultDestination
    data class Sandbox(val clone: CloneInstanceEntity) : VaultDestination
}

data class PinChallenge(
    val clone: CloneInstanceEntity,
    val targetAction: PinTargetAction,
)

enum class PinTargetAction {
    LAUNCH,
    EDIT,
}

class CloneVaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CloneVaultRepository(
        CloneVaultDatabase.getInstance(application).cloneInstanceDao()
    )

    val clones: StateFlow<List<CloneInstanceEntity>> = repository.allClones
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isScanningApps = MutableStateFlow(false)
    val isScanningApps: StateFlow<Boolean> = _isScanningApps.asStateFlow()

    val realDeviceSnapshot: RealDeviceSnapshot = DeviceIdentityTools.readRealDeviceSnapshot(application)
    val multiProfileSupported: Boolean = SandboxStorageManager.isMultiProfileSupported()
    val managedProfileSupported: Boolean = SandboxStorageManager.isManagedProfileSupported(application)

    private val _destination = MutableStateFlow<VaultDestination>(VaultDestination.Tabs(VaultTab.VAULT))
    val destination: StateFlow<VaultDestination> = _destination.asStateFlow()

    private val _pinChallenge = MutableStateFlow<PinChallenge?>(null)
    val pinChallenge: StateFlow<PinChallenge?> = _pinChallenge.asStateFlow()

    private val _exportTarget = MutableStateFlow<CloneInstanceEntity?>(null)
    val exportTarget: StateFlow<CloneInstanceEntity?> = _exportTarget.asStateFlow()

    private val _nativeLaunchSheetTarget = MutableStateFlow<CloneInstanceEntity?>(null)
    val nativeLaunchSheetTarget: StateFlow<CloneInstanceEntity?> = _nativeLaunchSheetTarget.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _isScanningApps.value = true
            val scanned = InstalledAppScanner.scanInstalledApps(getApplication())
            _installedApps.value = scanned
            _isScanningApps.value = false
        }
    }

    fun selectTab(tab: VaultTab) {
        _destination.value = VaultDestination.Tabs(tab)
    }

    fun navigateBackToVault(tab: VaultTab = VaultTab.VAULT) {
        _destination.value = VaultDestination.Tabs(tab)
    }

    fun startCloneFromWebTemplate(template: WebSandboxTemplate) {
        viewModelScope.launch {
            val badge = repository.nextBadgeNumber(template.packageHint)
            val draft = DeviceIdentityTools.createDraftClone(
                sourceAppName = template.name,
                sourcePackageName = template.packageHint,
                badgeNumber = badge,
                isolationMode = IsolationMode.SANDBOX_WEB,
                sandboxUrl = template.url,
                accentIndex = template.defaultAccentIndex,
            )
            _destination.value = VaultDestination.Editor(draft = draft, isNew = true)
        }
    }

    fun startCloneFromCustomUrl(name: String, rawUrl: String) {
        val cleanUrl = rawUrl.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        val cleanName = name.trim().ifBlank {
            cleanUrl.removePrefix("https://").removePrefix("http://").substringBefore("/").ifBlank { "Web App" }
        }
        val pkgKey = "web.${cleanName.lowercase().replace(Regex("[^a-z0-9]+"), ".")}"
        viewModelScope.launch {
            val badge = repository.nextBadgeNumber(pkgKey)
            val draft = DeviceIdentityTools.createDraftClone(
                sourceAppName = cleanName,
                sourcePackageName = pkgKey,
                badgeNumber = badge,
                isolationMode = IsolationMode.SANDBOX_WEB,
                sandboxUrl = cleanUrl,
            )
            _destination.value = VaultDestination.Editor(draft = draft, isNew = true)
        }
    }

    fun startCloneFromInstalledApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            val badge = repository.nextBadgeNumber(app.packageName)
            val hasWebCounterpart = !app.suggestedWebUrl.isNullOrBlank()
            val draft = DeviceIdentityTools.createDraftClone(
                sourceAppName = app.appName,
                sourcePackageName = app.packageName,
                badgeNumber = badge,
                isolationMode = if (hasWebCounterpart) IsolationMode.SANDBOX_WEB else IsolationMode.NATIVE_PROFILE,
                sandboxUrl = app.suggestedWebUrl.orEmpty(),
            )
            _destination.value = VaultDestination.Editor(draft = draft, isNew = true)
        }
    }

    fun requestEditClone(clone: CloneInstanceEntity) {
        if (clone.isPinLocked) {
            _pinChallenge.value = PinChallenge(clone, PinTargetAction.EDIT)
        } else {
            _destination.value = VaultDestination.Editor(draft = clone, isNew = false)
        }
    }

    fun requestLaunchClone(clone: CloneInstanceEntity) {
        if (clone.isPinLocked) {
            _pinChallenge.value = PinChallenge(clone, PinTargetAction.LAUNCH)
        } else {
            performLaunch(clone)
        }
    }

    fun handleShortcutLaunch(cloneId: Long) {
        if (cloneId <= 0L) return
        viewModelScope.launch {
            val clone = repository.getCloneById(cloneId)
            if (clone != null) {
                requestLaunchClone(clone)
            } else {
                _toastEvents.tryEmit("Cloned instance no longer exists in Vault.")
            }
        }
    }

    fun dismissPinChallenge() {
        _pinChallenge.value = null
    }

    fun onPinVerified(challenge: PinChallenge) {
        _pinChallenge.value = null
        when (challenge.targetAction) {
            PinTargetAction.LAUNCH -> performLaunch(challenge.clone)
            PinTargetAction.EDIT -> _destination.value = VaultDestination.Editor(draft = challenge.clone, isNew = false)
        }
    }

    private fun performLaunch(clone: CloneInstanceEntity) {
        viewModelScope.launch {
            repository.markLaunched(clone.id)
        }
        if (clone.isolationMode == IsolationMode.SANDBOX_WEB && clone.sandboxUrl.isNotBlank()) {
            _destination.value = VaultDestination.Sandbox(clone)
        } else {
            _nativeLaunchSheetTarget.value = clone
        }
    }

    fun launchSandboxDirectly(clone: CloneInstanceEntity) {
        _nativeLaunchSheetTarget.value = null
        if (clone.sandboxUrl.isNotBlank()) {
            _destination.value = VaultDestination.Sandbox(clone)
        } else {
            _toastEvents.tryEmit("Add a Sandbox URL in Identity Editor to open in an isolated container.")
        }
    }

    fun dismissNativeLaunchSheet() {
        _nativeLaunchSheetTarget.value = null
    }

    fun openExportDialog(clone: CloneInstanceEntity) {
        _exportTarget.value = clone
    }

    fun dismissExportDialog() {
        _exportTarget.value = null
    }

    fun saveClone(clone: CloneInstanceEntity, isNew: Boolean) {
        viewModelScope.launch {
            repository.saveClone(clone)
            _destination.value = VaultDestination.Tabs(VaultTab.VAULT)
            _toastEvents.tryEmit(
                if (isNew) "Created isolated instance '${clone.displayName}'"
                else "Updated identity for '${clone.displayName}'"
            )
        }
    }

    fun wipeCloneData(clone: CloneInstanceEntity) {
        viewModelScope.launch {
            val ok = repository.wipeCloneData(clone)
            _toastEvents.tryEmit(
                if (ok) "Wiped isolated cookies & storage for '${clone.displayName}'"
                else "Cleared session data for '${clone.displayName}'"
            )
        }
    }

    fun deleteClone(clone: CloneInstanceEntity) {
        viewModelScope.launch {
            repository.deleteClone(clone)
            if ((_destination.value as? VaultDestination.Editor)?.draft?.id == clone.id) {
                _destination.value = VaultDestination.Tabs(VaultTab.VAULT)
            }
            _toastEvents.tryEmit("Removed '${clone.displayName}' and wiped its isolated storage")
        }
    }

    fun pinShortcut(clone: CloneInstanceEntity) {
        val ok = SandboxStorageManager.pinCloneShortcut(getApplication(), clone)
        _toastEvents.tryEmit(
            if (ok) "Shortcut request sent for '${clone.displayName}'"
            else "Home screen launcher does not support pinned shortcuts"
        )
    }

    fun showToast(message: String) {
        _toastEvents.tryEmit(message)
    }
}
