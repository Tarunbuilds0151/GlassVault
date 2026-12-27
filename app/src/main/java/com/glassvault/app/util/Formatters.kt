package com.glassvault.app.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import com.glassvault.app.model.FileCategory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.pow

fun formatBytes(bytes: Long, decimals: Int = 1): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val base = 1000.0
    var value = bytes.toDouble()
    var unitIndex = 0
    while (value >= base && unitIndex < units.lastIndex) {
        value /= base
        unitIndex++
    }
    return if (unitIndex == 0) {
        "${bytes} B"
    } else {
        val factor = 10.0.pow(decimals)
        val rounded = kotlin.math.round(value * factor) / factor
        val text = if (rounded % 1.0 == 0.0 && decimals == 0) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.US, "%.${decimals}f", rounded)
        }
        "$text ${units[unitIndex]}"
    }
}

fun formatWholeGb(bytes: Long): String {
    if (bytes <= 0L) return "0 GB"
    val gb = bytes / 1_000_000_000.0
    return if (gb >= 1.0) {
        "${kotlin.math.round(gb).toLong()} GB"
    } else {
        formatBytes(bytes, decimals = 1)
    }
}

fun formatCount(count: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(count)

fun formatRelativeDate(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Unknown"
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestampMs }

    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)

    return when {
        sameYear && dayDiff == 0 -> "Today"
        sameYear && dayDiff == 1 -> "Yesterday"
        timestampMs > System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L && dayDiff in 2..6 -> "${dayDiff}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timestampMs))
    }
}

fun formatFullDate(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Unknown"
    return SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US).format(Date(timestampMs))
}

fun hasStoragePermission(context: Context): Boolean {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> Environment.isExternalStorageManager()
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
            val read = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
            val write = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            read == PackageManager.PERMISSION_GRANTED && write == PackageManager.PERMISSION_GRANTED
        }
        else -> true
    }
}

private val explicitMimeTypes = mapOf(
    "pdf" to "application/pdf",
    "doc" to "application/msword",
    "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "xls" to "application/vnd.ms-excel",
    "xlsx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    "ppt" to "application/vnd.ms-powerpoint",
    "pptx" to "application/vnd.openxmlformats-officedocument.presentationml.presentation",
    "txt" to "text/plain",
    "log" to "text/plain",
    "md" to "text/markdown",
    "csv" to "text/csv",
    "json" to "application/json",
    "xml" to "application/xml",
    "html" to "text/html",
    "htm" to "text/html",
    "rtf" to "application/rtf",
    "odt" to "application/vnd.oasis.opendocument.text",
    "zip" to "application/zip",
    "rar" to "application/vnd.rar",
    "7z" to "application/x-7z-compressed",
    "tar" to "application/x-tar",
    "gz" to "application/gzip",
    "apk" to "application/vnd.android.package-archive",
    "jpg" to "image/jpeg",
    "jpeg" to "image/jpeg",
    "png" to "image/png",
    "webp" to "image/webp",
    "gif" to "image/gif",
    "bmp" to "image/bmp",
    "heic" to "image/heic",
    "heif" to "image/heif",
    "mp4" to "video/mp4",
    "mkv" to "video/x-matroska",
    "webm" to "video/webm",
    "avi" to "video/x-msvideo",
    "mov" to "video/quicktime",
    "3gp" to "video/3gpp",
    "m4v" to "video/x-m4v",
    "mp3" to "audio/mpeg",
    "wav" to "audio/wav",
    "aac" to "audio/aac",
    "flac" to "audio/flac",
    "ogg" to "audio/ogg",
    "opus" to "audio/opus",
    "m4a" to "audio/mp4"
)

private val imageExtensions = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif")
private val videoExtensions = setOf("mp4", "mkv", "webm", "avi", "mov", "3gp", "m4v", "flv", "wmv")
private val audioExtensions = setOf("mp3", "wav", "aac", "flac", "ogg", "opus", "m4a", "wma", "amr")
private val documentExtensions = setOf(
    "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "csv",
    "json", "xml", "rtf", "odt", "ods", "odp", "epub", "html", "htm"
)

fun resolveMimeType(fileName: String): String {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    if (ext.isEmpty()) return "*/*"
    explicitMimeTypes[ext]?.let { return it }
    return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
}

fun isImageFile(fileName: String): Boolean {
    return fileName.substringAfterLast('.', "").lowercase() in imageExtensions
}

private val playableVideoExtensions = setOf("mp4", "mkv", "webm", "mov", "3gp", "m4v", "avi")

fun isVideoFile(fileName: String): Boolean {
    return fileName.substringAfterLast('.', "").lowercase() in playableVideoExtensions
}

fun formatDurationMs(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

fun classifyFileCategory(fileName: String, mimeType: String?): FileCategory {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    val mime = mimeType?.lowercase().orEmpty()
    return when {
        ext in imageExtensions || mime.startsWith("image/") -> FileCategory.PHOTOS
        ext in videoExtensions || mime.startsWith("video/") -> FileCategory.VIDEOS
        ext in audioExtensions || mime.startsWith("audio/") -> FileCategory.AUDIO
        ext in documentExtensions || mime.startsWith("text/") || mime == "application/pdf" ||
            mime.contains("word") || mime.contains("excel") || mime.contains("powerpoint") ||
            mime.contains("spreadsheet") || mime.contains("presentation") || mime.contains("document") -> {
            FileCategory.DOCUMENTS
        }
        else -> FileCategory.APKS_OTHER
    }
}
