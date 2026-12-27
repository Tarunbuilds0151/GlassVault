package com.glassvault.app.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.glassvault.app.model.CategorySummary
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.FolderSummary
import com.glassvault.app.model.JunkItem
import com.glassvault.app.model.JunkScanResult
import com.glassvault.app.model.QuickFolderKey
import com.glassvault.app.model.SortOrder
import com.glassvault.app.model.StorageStats
import com.glassvault.app.model.VaultFile
import com.glassvault.app.util.classifyFileCategory
import com.glassvault.app.util.resolveMimeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class StorageScanSnapshot(
    val stats: StorageStats,
    val quickFolders: List<FolderSummary>,
    val recentFiles: List<VaultFile>,
    val categories: List<CategorySummary>,
    val categorizedFiles: Map<FileCategory, List<VaultFile>>,
    val allIndexedFiles: List<VaultFile>
)

object StorageRepository {

    private val protectedFolderNames = setOf(
        "android", "dcim", "download", "downloads", "documents",
        "pictures", "movies", "music", "ringtones", "notifications",
        "alarms", "podcasts", "audiobooks"
    )

    private val junkExtensions = setOf("tmp", "temp", "log", "bak", "dmp", "chk")

    fun rootStoragePath(): String = Environment.getExternalStorageDirectory().absolutePath

    suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        try {
            val root = Environment.getExternalStorageDirectory()
            val stat = StatFs(root.path)
            val total = stat.totalBytes
            val available = stat.availableBytes
            val used = (total - available).coerceAtLeast(0L)
            StorageStats(
                totalBytes = total,
                availableBytes = available,
                usedBytes = used
            )
        } catch (_: Exception) {
            StorageStats()
        }
    }

    suspend fun scanFullSnapshot(context: Context, showHidden: Boolean): StorageScanSnapshot =
        withContext(Dispatchers.IO) {
            val stats = getStorageStats()
            val quickFolders = scanQuickFolders(showHidden)

            val fileMap = LinkedHashMap<String, VaultFile>(512)
            collectFromMediaStore(context, showHidden, fileMap)
            collectFromFilesystem(
                root = Environment.getExternalStorageDirectory(),
                showHidden = showHidden,
                sink = fileMap
            )

            val allSorted = fileMap.values.sortedByDescending { it.lastModifiedMs }
            val recent = allSorted.take(25)

            val grouped = EnumMapCompat.groupedByCategory(allSorted)
            val categories = FileCategory.entries.map { cat ->
                val list = grouped[cat].orEmpty()
                CategorySummary(
                    category = cat,
                    fileCount = list.size,
                    totalBytes = list.sumOf { it.sizeBytes }
                )
            }

            StorageScanSnapshot(
                stats = stats,
                quickFolders = quickFolders,
                recentFiles = recent,
                categories = categories,
                categorizedFiles = grouped,
                allIndexedFiles = allSorted
            )
        }

    private fun scanQuickFolders(showHidden: Boolean): List<FolderSummary> {
        val root = Environment.getExternalStorageDirectory()
        val specs = listOf(
            Triple("Downloads", Environment.DIRECTORY_DOWNLOADS, QuickFolderKey.DOWNLOADS),
            Triple("Documents", Environment.DIRECTORY_DOCUMENTS, QuickFolderKey.DOCUMENTS),
            Triple("Pictures", Environment.DIRECTORY_PICTURES, QuickFolderKey.PICTURES),
            Triple("Videos", Environment.DIRECTORY_MOVIES, QuickFolderKey.VIDEOS)
        )
        return specs.map { (title, dirType, key) ->
            val dir = File(root, dirType)
            val (count, bytes) = if (dir.exists() && dir.isDirectory && dir.canRead()) {
                measureDirectory(dir, showHidden)
            } else {
                0 to 0L
            }
            FolderSummary(
                name = title,
                path = dir.absolutePath,
                fileCount = count,
                totalBytes = bytes,
                key = key
            )
        }
    }

    private fun measureDirectory(dir: File, showHidden: Boolean): Pair<Int, Long> {
        var count = 0
        var total = 0L
        val stack = ArrayDeque<Pair<File, Int>>()
        val visited = HashSet<String>()
        stack.addLast(dir to 0)
        while (stack.isNotEmpty()) {
            val (current, depth) = stack.removeLast()
            val canonical = try {
                current.canonicalPath
            } catch (_: Exception) {
                current.absolutePath
            }
            if (!visited.add(canonical)) continue
            val children = current.listFiles() ?: continue
            for (child in children) {
                val name = child.name
                if (!showHidden && name.startsWith(".")) continue
                if (child.isDirectory) {
                    if (depth < 8 && child.canRead()) {
                        stack.addLast(child to (depth + 1))
                    }
                } else if (child.isFile) {
                    count++
                    total += child.length().coerceAtLeast(0L)
                }
            }
        }
        return count to total
    }

    private fun collectFromMediaStore(
        context: Context,
        showHidden: Boolean,
        sink: MutableMap<String, VaultFile>
    ) {
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Files.getContentUri("external")
        }

        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE
        )

        val sortOrder = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"

        try {
            context.contentResolver.query(uri, projection, null, null, sortOrder)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID)
                val dataIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                val nameIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val dateIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)
                val mimeIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val path = if (dataIdx >= 0) cursor.getString(dataIdx) else null
                    if (path.isNullOrBlank()) continue
                    val file = File(path)
                    if (!file.exists() || !file.isFile) continue
                    val name = (if (nameIdx >= 0) cursor.getString(nameIdx) else null)
                        ?.takeIf { it.isNotBlank() } ?: file.name
                    if (!showHidden && (name.startsWith(".") || hasHiddenSegment(path))) continue

                    val size = file.length().takeIf { it > 0L }
                        ?: (if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L).coerceAtLeast(0L)
                    val modifiedSec = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    val modifiedMs = file.lastModified().takeIf { it > 0L } ?: (modifiedSec * 1000L)
                    val rawMime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else null
                    val mime = rawMime?.takeIf { it.isNotBlank() } ?: resolveMimeType(name)
                    val rawStoreId = if (idIdx >= 0) cursor.getLong(idIdx) else null
                    val id = rawStoreId ?: path.hashCode().toLong()

                    sink[path] = VaultFile(
                        id = id,
                        name = name,
                        path = path,
                        sizeBytes = size,
                        lastModifiedMs = modifiedMs,
                        isDirectory = false,
                        mimeType = mime,
                        category = classifyFileCategory(name, mime),
                        mediaStoreId = rawStoreId
                    )
                }
            }
        } catch (_: Exception) {
            // Fall through cleanly to direct filesystem traversal
        }
    }

    private fun collectFromFilesystem(
        root: File,
        showHidden: Boolean,
        sink: MutableMap<String, VaultFile>
    ) {
        if (!root.exists() || !root.canRead()) return
        val stack = ArrayDeque<Pair<File, Int>>()
        val visited = HashSet<String>()
        stack.addLast(root to 0)
        val rootPath = root.absolutePath

        while (stack.isNotEmpty()) {
            val (dir, depth) = stack.removeLast()
            val canonical = try {
                dir.canonicalPath
            } catch (_: Exception) {
                dir.absolutePath
            }
            if (!visited.add(canonical)) continue
            val children = dir.listFiles() ?: continue
            for (child in children) {
                val name = child.name
                if (!showHidden && name.startsWith(".")) continue
                val childPath = child.absolutePath
                if (child.isDirectory) {
                    val rel = childPath.removePrefix(rootPath).trimStart('/')
                    if (rel.equals("Android/data", ignoreCase = true) ||
                        rel.equals("Android/obb", ignoreCase = true)
                    ) {
                        continue
                    }
                    if (depth < 8 && child.canRead()) {
                        stack.addLast(child to (depth + 1))
                    }
                } else if (child.isFile) {
                    if (!sink.containsKey(childPath)) {
                        val mime = resolveMimeType(name)
                        sink[childPath] = VaultFile(
                            id = childPath.hashCode().toLong(),
                            name = name,
                            path = childPath,
                            sizeBytes = child.length().coerceAtLeast(0L),
                            lastModifiedMs = child.lastModified(),
                            isDirectory = false,
                            mimeType = mime,
                            category = classifyFileCategory(name, mime)
                        )
                    }
                }
            }
        }
    }

    private fun hasHiddenSegment(path: String): Boolean {
        val root = Environment.getExternalStorageDirectory().absolutePath
        val relative = path.removePrefix(root)
        return relative.split('/').any { it.startsWith(".") && it.length > 1 }
    }

    suspend fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortOrder: SortOrder,
        query: String
    ): List<VaultFile> = withContext(Dispatchers.IO) {
        val dir = File(path)
        if (!dir.exists() || !dir.isDirectory || !dir.canRead()) return@withContext emptyList()
        val raw = dir.listFiles() ?: return@withContext emptyList()
        val trimmedQuery = query.trim().lowercase()

        val items = raw.mapNotNull { file ->
            val name = file.name
            if (!showHidden && name.startsWith(".")) return@mapNotNull null
            if (trimmedQuery.isNotEmpty() && !name.lowercase().contains(trimmedQuery)) {
                return@mapNotNull null
            }
            val isDir = file.isDirectory
            val mime = if (isDir) "resource/folder" else resolveMimeType(name)
            val children = if (isDir && file.canRead()) {
                file.listFiles()?.count { showHidden || !it.name.startsWith(".") } ?: 0
            } else {
                0
            }
            VaultFile(
                id = file.absolutePath.hashCode().toLong(),
                name = name,
                path = file.absolutePath,
                sizeBytes = if (isDir) 0L else file.length().coerceAtLeast(0L),
                lastModifiedMs = file.lastModified(),
                isDirectory = isDir,
                mimeType = mime,
                category = classifyFileCategory(name, mime),
                childCount = children
            )
        }

        val comparator = when (sortOrder) {
            SortOrder.NAME_ASC -> compareBy<VaultFile>({ !it.isDirectory }, { it.name.lowercase() })
            SortOrder.DATE_DESC -> compareBy<VaultFile>({ !it.isDirectory }, { -it.lastModifiedMs }, { it.name.lowercase() })
            SortOrder.SIZE_DESC -> compareBy<VaultFile>({ !it.isDirectory }, { -it.sizeBytes }, { it.name.lowercase() })
        }
        items.sortedWith(comparator)
    }

    suspend fun scanJunk(context: Context): JunkScanResult = withContext(Dispatchers.IO) {
        val items = mutableListOf<JunkItem>()
        val emptyDirs = mutableListOf<String>()
        val seenPaths = HashSet<String>()

        fun addCacheFiles(cacheRoot: File?, label: String) {
            if (cacheRoot == null || !cacheRoot.exists() || !cacheRoot.canRead()) return
            val stack = ArrayDeque<File>()
            stack.addLast(cacheRoot)
            while (stack.isNotEmpty()) {
                val cur = stack.removeLast()
                val children = cur.listFiles() ?: continue
                for (child in children) {
                    if (child.isDirectory) {
                        stack.addLast(child)
                    } else if (child.isFile && seenPaths.add(child.absolutePath)) {
                        items += JunkItem(
                            path = child.absolutePath,
                            name = child.name,
                            sizeBytes = child.length().coerceAtLeast(0L),
                            reason = label
                        )
                    }
                }
            }
        }

        addCacheFiles(context.cacheDir, "App Cache")
        addCacheFiles(context.externalCacheDir, "External Cache")

        val extRoot = Environment.getExternalStorageDirectory()
        val extRootPath = extRoot.absolutePath
        val now = System.currentTimeMillis()
        val stack = ArrayDeque<Pair<File, Int>>()
        val visited = HashSet<String>()
        if (extRoot.exists() && extRoot.canRead()) {
            stack.addLast(extRoot to 0)
        }

        while (stack.isNotEmpty()) {
            val (dir, depth) = stack.removeLast()
            val canonical = try {
                dir.canonicalPath
            } catch (_: Exception) {
                dir.absolutePath
            }
            if (!visited.add(canonical)) continue
            val children = dir.listFiles() ?: continue

            if (children.isEmpty() && dir.absolutePath != extRootPath) {
                val dirNameLower = dir.name.lowercase()
                if (dirNameLower !in protectedFolderNames && !dirNameLower.startsWith(".")) {
                    emptyDirs += dir.absolutePath
                }
                continue
            }

            for (child in children) {
                val name = child.name
                val childPath = child.absolutePath
                if (child.isDirectory) {
                    val rel = childPath.removePrefix(extRootPath).trimStart('/')
                    if (rel.equals("Android", ignoreCase = true) ||
                        rel.startsWith("Android/", ignoreCase = true)
                    ) {
                        continue
                    }
                    if (depth < 7 && child.canRead()) {
                        stack.addLast(child to (depth + 1))
                    }
                } else if (child.isFile && seenPaths.add(childPath)) {
                    val ext = name.substringAfterLast('.', "").lowercase()
                    val size = child.length().coerceAtLeast(0L)
                    val ageMs = now - child.lastModified()
                    when {
                        ext in junkExtensions || name.endsWith("~") -> {
                            items += JunkItem(
                                path = childPath,
                                name = name,
                                sizeBytes = size,
                                reason = "Temporary File"
                            )
                        }
                        size == 0L && ageMs > 60_000L && !name.startsWith(".nomedia") -> {
                            items += JunkItem(
                                path = childPath,
                                name = name,
                                sizeBytes = 0L,
                                reason = "Empty Residual File"
                            )
                        }
                    }
                }
            }
        }

        val sortedItems = items.sortedByDescending { it.sizeBytes }
        JunkScanResult(
            items = sortedItems,
            emptyDirs = emptyDirs,
            totalBytes = sortedItems.sumOf { it.sizeBytes }
        )
    }

    suspend fun cleanJunk(result: JunkScanResult): Pair<Int, Long> = withContext(Dispatchers.IO) {
        var deletedCount = 0
        var freedBytes = 0L
        for (item in result.items) {
            val f = File(item.path)
            if (f.exists() && f.delete()) {
                deletedCount++
                freedBytes += item.sizeBytes
            }
        }
        for (dirPath in result.emptyDirs.sortedByDescending { it.length }) {
            val d = File(dirPath)
            if (d.exists() && d.isDirectory && (d.listFiles()?.isEmpty() == true) && d.delete()) {
                deletedCount++
            }
        }
        deletedCount to freedBytes
    }

    suspend fun createFolder(parentPath: String, name: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = name.trim()
                require(trimmed.isNotEmpty()) { "Folder name cannot be empty" }
                require(!trimmed.contains('/')) { "Folder name cannot contain '/'" }
                val target = File(parentPath, trimmed)
                check(!target.exists()) { "A file or folder named \"$trimmed\" already exists" }
                check(target.mkdirs()) { "Unable to create folder in this location" }
                target
            }
        }

    suspend fun renameFile(file: VaultFile, newName: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = newName.trim()
                require(trimmed.isNotEmpty()) { "Name cannot be empty" }
                require(!trimmed.contains('/')) { "Name cannot contain '/'" }
                val src = File(file.path)
                val parent = src.parentFile ?: error("Invalid parent directory")
                val dest = File(parent, trimmed)
                check(!dest.exists()) { "\"$trimmed\" already exists" }
                check(src.renameTo(dest)) { "Rename failed" }
                dest
            }
        }

    suspend fun deleteFile(file: VaultFile): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(file.path)
            if (target.exists()) {
                val deleted = if (target.isDirectory) target.deleteRecursively() else target.delete()
                check(deleted) { "Could not delete \"${file.name}\"" }
            }
        }
    }

    suspend fun getImageDimensions(path: String): Pair<Int, Int>? = withContext(Dispatchers.IO) {
        try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
        } catch (_: Exception) {
            null
        }
    }

    fun openFileExternally(context: Context, file: VaultFile): Result<Unit> {
        return runCatching {
            val target = File(file.path)
            require(target.exists()) { "File no longer exists" }
            val mime = resolveMimeType(file.name)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                target
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            val chooser = Intent.createChooser(intent, "Open with").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(chooser)
            } catch (e: ActivityNotFoundException) {
                throw IllegalStateException("No installed app can open ${file.name}")
            }
        }
    }

    fun shareFile(context: Context, file: VaultFile): Result<Unit> {
        return runCatching {
            val target = File(file.path)
            require(target.exists() && target.isFile) { "Only files can be shared" }
            val mime = resolveMimeType(file.name)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                target
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share ${file.name}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}

private object EnumMapCompat {
    fun groupedByCategory(files: List<VaultFile>): Map<FileCategory, List<VaultFile>> {
        val map = LinkedHashMap<FileCategory, MutableList<VaultFile>>()
        for (cat in FileCategory.entries) {
            map[cat] = mutableListOf()
        }
        for (file in files) {
            map[file.category]?.add(file)
        }
        return map
    }
}
