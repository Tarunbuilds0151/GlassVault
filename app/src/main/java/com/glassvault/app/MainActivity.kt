package com.glassvault.app

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.glassvault.app.ui.GlassVaultApp
import com.glassvault.app.ui.StorageViewModel
import com.glassvault.app.ui.components.PermissionGateScreen
import com.glassvault.app.ui.theme.GlassVaultTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StorageViewModel by viewModels()

    private val legacyPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.recheckPermission()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        // Configure shared Coil ImageLoader once with video frame decoding and bounded caches
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .components { add(VideoFrameDecoder.Factory()) }
                .memoryCache {
                    MemoryCache.Builder(applicationContext)
                        .maxSizePercent(0.22)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(applicationContext.cacheDir.resolve("media_thumbs"))
                        .maxSizePercent(0.02)
                        .build()
                }
                .crossfade(true)
                .allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                .build()
        )

        setContent {
            val state by viewModel.uiState.collectAsState()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.recheckPermission()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            GlassVaultTheme(
                themeMode = state.settings.themeMode,
                enhancedBlur = state.settings.enhancedGlassBlur
            ) {
                if (state.hasPermission) {
                    GlassVaultApp(
                        viewModel = viewModel,
                        onOpenPermissionSettings = ::openAppPermissionSettings
                    )
                } else {
                    PermissionGateScreen(
                        isApi30Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R,
                        onGrantClick = ::requestStorageAccess,
                        onRecheckClick = viewModel::recheckPermission
                    )
                }
            }
        }
    }

    private fun requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } catch (_: Exception) {
                val fallback = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                startActivity(fallback)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            legacyPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        } else {
            viewModel.recheckPermission()
        }
    }

    private fun openAppPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            requestStorageAccess()
        } else {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }
}
