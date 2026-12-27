package com.glassvault.app.model

import android.os.Build
import androidx.compose.runtime.Immutable
import com.glassvault.app.ui.theme.AppFont

enum class NavTab(val route: String, val label: String) {
    HOME("home", "Home"),
    FOLDERS("folders", "Folders"),
    CLEAN("clean", "Clean"),
    SETTINGS("settings", "Settings")
}

enum class FileCategory(val label: String) {
    DOCUMENTS("Documents"),
    PHOTOS("Photos"),
    VIDEOS("Videos"),
    AUDIO("Audio"),
    APKS_OTHER("APKs / Other")
}

enum class QuickFolderKey {
    DOWNLOADS,
    DOCUMENTS,
    PICTURES,
    VIDEOS
}

enum class SortOrder(val label: String) {
    NAME_ASC("Name"),
    DATE_DESC("Date"),
    SIZE_DESC("Size")
}

enum class ThemeMode(val label: String) {
    LIGHT("Grey"),
    DARK("Mono"),
    SYSTEM("System")
}

@Immutable
data class StorageStats(
    val totalBytes: Long = 0L,
    val availableBytes: Long = 0L,
    val usedBytes: Long = 0L
) {
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class FolderSummary(
    val name: String,
    val path: String,
    val fileCount: Int,
    val totalBytes: Long,
    val key: QuickFolderKey
)

@Immutable
data class CategorySummary(
    val category: FileCategory,
    val fileCount: Int,
    val totalBytes: Long
)

@Immutable
data class VaultFile(
    val id: Long,
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val isDirectory: Boolean,
    val mimeType: String,
    val category: FileCategory,
    val childCount: Int = 0,
    val mediaStoreId: Long? = null
) {
    val extension: String
        get() = name.substringAfterLast('.', "").lowercase()
}

@Immutable
data class JunkItem(
    val path: String,
    val name: String,
    val sizeBytes: Long,
    val reason: String
)

@Immutable
data class JunkScanResult(
    val items: List<JunkItem> = emptyList(),
    val emptyDirs: List<String> = emptyList(),
    val totalBytes: Long = 0L
) {
    val totalCount: Int
        get() = items.size + emptyDirs.size
}

@Immutable
data class AppSettings(
    val showHiddenFiles: Boolean = false,
    val enhancedGlassBlur: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appFont: AppFont = AppFont.SF_PRO_TEXT,
    val useColorfulAccents: Boolean = true
)
