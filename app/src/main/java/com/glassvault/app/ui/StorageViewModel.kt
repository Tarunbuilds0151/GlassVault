package com.glassvault.app.ui

import android.app.Application
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glassvault.app.data.StorageRepository
import com.glassvault.app.model.AppSettings
import com.glassvault.app.model.CategorySummary
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.FolderSummary
import com.glassvault.app.model.JunkScanResult
import com.glassvault.app.model.SortOrder
import com.glassvault.app.model.StorageStats
import com.glassvault.app.model.ThemeMode
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.theme.AppFont
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.hasStoragePermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Immutable
data class VaultUiState(
    val hasPermission: Boolean = false,
    val storageStats: StorageStats = StorageStats(),
    val quickFolders: List<FolderSummary> = emptyList(),
    val recentFiles: List<VaultFile> = emptyList(),
    val categories: List<CategorySummary> = emptyList(),
    val cleanCategoryBytes: Map<FileCategory, Long> = emptyMap(),
    val usedPercent: Int = 0,
    val categorizedFiles: Map<FileCategory, List<VaultFile>> = emptyMap(),
    val allIndexedFiles: List<VaultFile> = emptyList(),
    val currentDirectory: String = StorageRepository.rootStoragePath(),
    val directoryFiles: List<VaultFile> = emptyList(),
    val selectedCategoryFilter: FileCategory? = null,
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val isGridView: Boolean = false,
    val isScanning: Boolean = false,
    val isRefreshing: Boolean = false,
    val junkScanResult: JunkScanResult? = null,
    val isScanningJunk: Boolean = false,
    val showJunkSheet: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val snackbarMessage: String? = null
)

class StorageViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("glassvault_prefs", Context.MODE_PRIVATE)
    private var directoryJob: Job? = null
    private var scanJob: Job? = null

    private val _uiState = MutableStateFlow(
        VaultUiState(
            hasPermission = hasStoragePermission(application),
            settings = AppSettings(
                showHiddenFiles = prefs.getBoolean("show_hidden", false),
                enhancedGlassBlur = prefs.getBoolean(
                    "enhanced_blur",
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ),
                themeMode = runCatching {
                    ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                appFont = runCatching {
                    AppFont.valueOf(prefs.getString("app_font", AppFont.SF_PRO_TEXT.name) ?: AppFont.SF_PRO_TEXT.name)
                }.getOrDefault(AppFont.SF_PRO_TEXT),
                useColorfulAccents = prefs.getBoolean("colorful_accents", true)
            )
        )
    )
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    init {
        if (_uiState.value.hasPermission) {
            refreshAll()
        }
    }

    fun recheckPermission() {
        val granted = hasStoragePermission(getApplication())
        val wasGranted = _uiState.value.hasPermission
        _uiState.update { it.copy(hasPermission = granted) }
        if (granted && !wasGranted) {
            refreshAll()
        } else if (granted && _uiState.value.allIndexedFiles.isEmpty()) {
            refreshAll()
        }
    }

    fun refreshAll(pullToRefresh: Boolean = false) {
        if (!hasStoragePermission(getApplication())) return
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = !pullToRefresh && it.allIndexedFiles.isEmpty(),
                    isRefreshing = pullToRefresh
                )
            }
            val showHidden = _uiState.value.settings.showHiddenFiles
            val snapshot = StorageRepository.scanFullSnapshot(getApplication(), showHidden)
            val precomputedBytes = snapshot.categories.associate { it.category to it.totalBytes }
            val precomputedPct = (snapshot.stats.usedFraction * 100f).toInt().coerceIn(0, 100)
            val currentDir = _uiState.value.currentDirectory
            val dirEntries = StorageRepository.listDirectory(
                path = currentDir,
                showHidden = showHidden,
                sortOrder = _uiState.value.sortOrder,
                query = _uiState.value.searchQuery
            )
            _uiState.update {
                it.copy(
                    storageStats = snapshot.stats,
                    quickFolders = snapshot.quickFolders,
                    recentFiles = snapshot.recentFiles,
                    categories = snapshot.categories,
                    cleanCategoryBytes = precomputedBytes,
                    usedPercent = precomputedPct,
                    categorizedFiles = snapshot.categorizedFiles,
                    allIndexedFiles = snapshot.allIndexedFiles,
                    directoryFiles = dirEntries,
                    isScanning = false,
                    isRefreshing = false
                )
            }
        }
    }

    fun navigateToDirectory(path: String) {
        _uiState.update { it.copy(currentDirectory = path, selectedCategoryFilter = null) }
        reloadCurrentDirectory()
    }

    fun navigateUpDirectory(): Boolean {
        val root = StorageRepository.rootStoragePath()
        val current = _uiState.value.currentDirectory
        if (current == root) return false
        val parent = java.io.File(current).parent ?: return false
        val next = if (parent.length < root.length) root else parent
        navigateToDirectory(next)
        return true
    }

    fun openCategoryFilter(category: FileCategory) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun clearCategoryFilter() {
        _uiState.update { it.copy(selectedCategoryFilter = null) }
        reloadCurrentDirectory()
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        reloadCurrentDirectory()
    }

    fun setSortOrder(order: SortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
        reloadCurrentDirectory()
    }

    fun toggleGridView() {
        _uiState.update { it.copy(isGridView = !it.isGridView) }
    }

    private fun reloadCurrentDirectory() {
        if (!hasStoragePermission(getApplication())) return
        directoryJob?.cancel()
        directoryJob = viewModelScope.launch {
            val state = _uiState.value
            val entries = StorageRepository.listDirectory(
                path = state.currentDirectory,
                showHidden = state.settings.showHiddenFiles,
                sortOrder = state.sortOrder,
                query = state.searchQuery
            )
            _uiState.update { it.copy(directoryFiles = entries) }
        }
    }

    fun scanForJunk() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningJunk = true, showJunkSheet = true) }
            val result = StorageRepository.scanJunk(getApplication())
            _uiState.update { it.copy(junkScanResult = result, isScanningJunk = false) }
        }
    }

    fun confirmCleanJunk() {
        val result = _uiState.value.junkScanResult ?: return
        viewModelScope.launch {
            val (deletedCount, freedBytes) = StorageRepository.cleanJunk(result)
            _uiState.update {
                it.copy(
                    showJunkSheet = false,
                    junkScanResult = null,
                    snackbarMessage = if (deletedCount > 0) {
                        "Cleaned $deletedCount items (${formatBytes(freedBytes)} freed)"
                    } else {
                        "No junk items removed"
                    }
                )
            }
            refreshAll()
        }
    }

    fun dismissJunkSheet() {
        _uiState.update { it.copy(showJunkSheet = false) }
    }

    fun createFolder(name: String, parentPath: String = _uiState.value.currentDirectory) {
        viewModelScope.launch {
            val res = StorageRepository.createFolder(parentPath, name)
            res.onSuccess { created ->
                _uiState.update { it.copy(snackbarMessage = "Created folder \"${created.name}\"") }
                refreshAll()
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Could not create folder") }
            }
        }
    }

    fun renameFile(file: VaultFile, newName: String) {
        viewModelScope.launch {
            StorageRepository.renameFile(file, newName)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Renamed to \"$newName\"") }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Rename failed") }
                }
        }
    }

    fun deleteFile(file: VaultFile) {
        viewModelScope.launch {
            StorageRepository.deleteFile(file)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Deleted \"${file.name}\"") }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Delete failed") }
                }
        }
    }

    fun toggleSelection(path: String) {
        _selectedPaths.update { current ->
            if (path in current) current - path else current + path
        }
    }

    fun selectAll(paths: List<String>) {
        if (paths.isNotEmpty()) {
            _selectedPaths.value = paths.toSet()
        }
    }

    fun clearSelection() {
        _selectedPaths.value = emptySet()
    }

    fun deleteSelected() {
        val targets = _selectedPaths.value.toList()
        if (targets.isEmpty()) return
        viewModelScope.launch {
            val deletedPaths = withContext(Dispatchers.IO) {
                val removed = mutableListOf<String>()
                for (path in targets) {
                    val f = File(path)
                    if (!f.exists() || f.deleteRecursively()) {
                        removed += path
                    }
                }
                if (removed.isNotEmpty()) {
                    MediaScannerConnection.scanFile(
                        getApplication(),
                        removed.toTypedArray(),
                        null,
                        null
                    )
                }
                removed
            }
            _selectedPaths.value = emptySet()
            _uiState.update {
                it.copy(
                    snackbarMessage = if (deletedPaths.isNotEmpty()) {
                        "Deleted ${deletedPaths.size} ${if (deletedPaths.size == 1) "item" else "items"}"
                    } else {
                        "Could not delete selected items"
                    }
                )
            }
            refreshAll()
        }
    }

    fun openFileExternally(file: VaultFile) {
        StorageRepository.openFileExternally(getApplication(), file)
            .onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Unable to open file") }
            }
    }

    fun shareFile(file: VaultFile) {
        StorageRepository.shareFile(getApplication(), file)
            .onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Unable to share file") }
            }
    }

    fun setShowHiddenFiles(enabled: Boolean) {
        prefs.edit().putBoolean("show_hidden", enabled).apply()
        _uiState.update { it.copy(settings = it.settings.copy(showHiddenFiles = enabled)) }
        refreshAll()
    }

    fun setEnhancedGlassBlur(enabled: Boolean) {
        prefs.edit().putBoolean("enhanced_blur", enabled).apply()
        _uiState.update { it.copy(settings = it.settings.copy(enhancedGlassBlur = enabled)) }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _uiState.update { it.copy(settings = it.settings.copy(themeMode = mode)) }
    }

    fun setAppFont(font: AppFont) {
        prefs.edit().putString("app_font", font.name).apply()
        _uiState.update { it.copy(settings = it.settings.copy(appFont = font)) }
    }

    fun setUseColorfulAccents(enabled: Boolean) {
        prefs.edit().putBoolean("colorful_accents", enabled).apply()
        _uiState.update { it.copy(settings = it.settings.copy(useColorfulAccents = enabled)) }
    }

    fun toggleTheme(isCurrentlyDark: Boolean) {
        val next = if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
