package com.glassvault.app.model

import android.os.Build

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

data class StorageStats(
    val totalBytes: Long = 0L,
    val availableBytes: Long = 0L,
    val usedBytes: Long = 0L
) {
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

data class FolderSummary(
    val name: String,
    val path: String,
    val fileCount: Int,
    val totalBytes: Long,
    val key: QuickFolderKey
)

data class CategorySummary(
    val category: FileCategory,
    val fileCount: Int,
    val totalBytes: Long
)

data class VaultFile(
    val id: Long,
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val isDirectory: Boolean,
    val mimeType: String,
    val category: FileCategory,
    val childCount: Int = 0
) {
    val extension: String
        get() = name.substringAfterLast('.', "").lowercase()
}

data class JunkItem(
    val path: String,
    val name: String,
    val sizeBytes: Long,
    val reason: String
)

data class JunkScanResult(
    val items: List<JunkItem> = emptyList(),
    val emptyDirs: List<String> = emptyList(),
    val totalBytes: Long = 0L
) {
    val totalCount: Int
        get() = items.size + emptyDirs.size
}

data class AppSettings(
    val showHiddenFiles: Boolean = false,
    val enhancedGlassBlur: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
)
