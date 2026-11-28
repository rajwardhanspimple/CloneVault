package com.clonevault.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clonevault.app.data.CloneInstanceEntity
import com.clonevault.app.data.CloneSpaceEntity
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
    data class Editor(
        val draft: CloneInstanceEntity,
        val isNew: Boolean,
        val editingSpace: CloneSpaceEntity? = null,
    ) : VaultDestination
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
    private val db = CloneVaultDatabase.getInstance(application)
    private val repository = CloneVaultRepository(
        spaceDao = db.cloneSpaceDao(),
        cloneDao = db.cloneInstanceDao(),
        appContext = application,
    )

    val spaces: StateFlow<List<CloneSpaceEntity>> = repository.allSpaces
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val clones: StateFlow<List<CloneInstanceEntity>> = repository.allClones
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _activeSpaceId = MutableStateFlow(1L)
    val activeSpaceId: StateFlow<Long> = _activeSpaceId.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isScanningApps = MutableStateFlow(false)
    val isScanningApps: StateFlow<Boolean> = _isScanningApps.asStateFlow()

    val realDeviceSnapshot: RealDeviceSnapshot = DeviceIdentityTools.readRealDeviceSnapshot(application)
    val multiProfileSupported: Boolean = SandboxStorageManager.isMultiProfileSupported()

    private val _destination = MutableStateFlow<VaultDestination>(VaultDestination.Tabs(VaultTab.VAULT))
    val destination: StateFlow<VaultDestination> = _destination.asStateFlow()

    private val _pinChallenge = MutableStateFlow<PinChallenge?>(null)
    val pinChallenge: StateFlow<PinChallenge?> = _pinChallenge.asStateFlow()

    private val _exportTarget = MutableStateFlow<CloneInstanceEntity?>(null)
    val exportTarget: StateFlow<CloneInstanceEntity?> = _exportTarget.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val defaultId = repository.ensureDefaultSpace()
            _activeSpaceId.value = defaultId
        }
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

    fun selectSpace(spaceId: Long) {
        _activeSpaceId.value = spaceId
    }

    fun createNewSpace() {
        viewModelScope.launch {
            val created = repository.createNewSpace()
            _activeSpaceId.value = created.id
            _toastEvents.tryEmit("Created isolated in-app '${created.name}'")
        }
    }

    fun editSpaceProfile(space: CloneSpaceEntity) {
        _destination.value = VaultDestination.Editor(
            draft = space.toProfileAdapter(),
            isNew = false,
            editingSpace = space,
        )
    }

    fun wipeSpaceData(space: CloneSpaceEntity) {
        viewModelScope.launch {
            repository.wipeSpaceData(space)
            _toastEvents.tryEmit("Wiped isolated cookies & storage for '${space.name}'")
        }
    }

    fun deleteSpace(space: CloneSpaceEntity) {
        viewModelScope.launch {
            if (spaces.value.size <= 1) {
                _toastEvents.tryEmit("At least one Space is required in CloneVault.")
                return@launch
            }
            repository.deleteSpace(space)
            val fallback = spaces.value.firstOrNull { it.id != space.id }
            if (fallback != null) {
                _activeSpaceId.value = fallback.id
            }
            _toastEvents.tryEmit("Deleted '${space.name}' and wiped its isolated storage")
        }
    }

    private fun currentSpaceOrNull(): CloneSpaceEntity? {
        val currentId = _activeSpaceId.value
        return spaces.value.firstOrNull { it.id == currentId } ?: spaces.value.firstOrNull()
    }

    private fun applySpaceIdentityToDraft(draft: CloneInstanceEntity, space: CloneSpaceEntity?): CloneInstanceEntity {
        if (space == null) return draft
        return draft.copy(
            spaceId = space.id,
            deviceId = space.deviceId,
            buildId = space.buildId,
            androidId = space.androidId,
            wifiMac = space.wifiMac,
            bluetoothMac = space.bluetoothMac,
            serialNumber = space.serialNumber,
            buildPropertiesEnabled = space.buildPropertiesEnabled,
            deviceModel = space.deviceModel,
            deviceBrand = space.deviceBrand,
            deviceProduct = space.deviceProduct,
            deviceName = space.deviceName,
            manufacturer = space.manufacturer,
            hardware = space.hardware,
            board = space.board,
            buildFingerprint = space.buildFingerprint,
            androidRelease = space.androidRelease,
        )
    }

    fun startCloneFromWebTemplate(template: WebSandboxTemplate) {
        viewModelScope.launch {
            val space = currentSpaceOrNull()
            val badge = repository.nextBadgeNumber(template.packageHint)
            val baseDraft = DeviceIdentityTools.createDraftClone(
                sourceAppName = template.name,
                sourcePackageName = template.packageHint,
                badgeNumber = badge,
                isolationMode = IsolationMode.SANDBOX_WEB,
                sandboxUrl = template.url,
                accentIndex = template.defaultAccentIndex,
            )
            _destination.value = VaultDestination.Editor(
                draft = applySpaceIdentityToDraft(baseDraft, space),
                isNew = true,
            )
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
            val space = currentSpaceOrNull()
            val badge = repository.nextBadgeNumber(pkgKey)
            val baseDraft = DeviceIdentityTools.createDraftClone(
                sourceAppName = cleanName,
                sourcePackageName = pkgKey,
                badgeNumber = badge,
                isolationMode = IsolationMode.SANDBOX_WEB,
                sandboxUrl = cleanUrl,
            )
            _destination.value = VaultDestination.Editor(
                draft = applySpaceIdentityToDraft(baseDraft, space),
                isNew = true,
            )
        }
    }

    fun startCloneFromInstalledApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            val space = currentSpaceOrNull()
            val badge = repository.nextBadgeNumber(app.packageName)
            val hasWebCounterpart = !app.suggestedWebUrl.isNullOrBlank()
            val baseDraft = DeviceIdentityTools.createDraftClone(
                sourceAppName = app.appName,
                sourcePackageName = app.packageName,
                badgeNumber = badge,
                isolationMode = if (hasWebCounterpart) IsolationMode.SANDBOX_WEB else IsolationMode.IN_APP_SPACE,
                sandboxUrl = app.suggestedWebUrl.orEmpty(),
            )
            _destination.value = VaultDestination.Editor(
                draft = applySpaceIdentityToDraft(baseDraft, space),
                isNew = true,
            )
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
            performLaunchInSpace(clone)
        }
    }

    fun handleShortcutLaunch(cloneId: Long) {
        if (cloneId <= 0L) return
        viewModelScope.launch {
            val clone = repository.getCloneById(cloneId)
            if (clone != null) {
                _activeSpaceId.value = clone.spaceId
                requestLaunchClone(clone)
            } else {
                _toastEvents.tryEmit("Cloned instance no longer exists in CloneVault.")
            }
        }
    }

    fun dismissPinChallenge() {
        _pinChallenge.value = null
    }

    fun onPinVerified(challenge: PinChallenge) {
        _pinChallenge.value = null
        when (challenge.targetAction) {
            PinTargetAction.LAUNCH -> performLaunchInSpace(challenge.clone)
            PinTargetAction.EDIT -> _destination.value = VaultDestination.Editor(draft = challenge.clone, isNew = false)
        }
    }

    /** Always launches directly inside CloneVault's in-app isolated Space container. */
    private fun performLaunchInSpace(clone: CloneInstanceEntity) {
        viewModelScope.launch {
            repository.markLaunched(clone.id)
        }
        _destination.value = VaultDestination.Sandbox(clone)
    }

    fun updateCloneSandboxUrl(clone: CloneInstanceEntity, newUrl: String) {
        val cleanUrl = newUrl.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        val updated = clone.copy(
            sandboxUrl = cleanUrl,
            isolationMode = IsolationMode.SANDBOX_WEB,
        )
        viewModelScope.launch {
            repository.saveClone(updated)
            _destination.value = VaultDestination.Sandbox(updated)
        }
    }

    fun openExportDialog(clone: CloneInstanceEntity) {
        _exportTarget.value = clone
    }

    fun dismissExportDialog() {
        _exportTarget.value = null
    }

    fun saveEditorResult(updated: CloneInstanceEntity, isNew: Boolean, editingSpace: CloneSpaceEntity?) {
        viewModelScope.launch {
            if (editingSpace != null) {
                val updatedSpace = editingSpace.applyFromProfileAdapter(updated)
                repository.updateSpace(updatedSpace)
                _destination.value = VaultDestination.Tabs(VaultTab.VAULT)
                _toastEvents.tryEmit("Updated Device Profile for '${updatedSpace.name}'")
            } else {
                repository.saveClone(updated)
                _activeSpaceId.value = updated.spaceId
                _destination.value = VaultDestination.Tabs(VaultTab.VAULT)
                _toastEvents.tryEmit(
                    if (isNew) "Added '${updated.displayName}' to in-app Space"
                    else "Updated identity for '${updated.displayName}'"
                )
            }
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
