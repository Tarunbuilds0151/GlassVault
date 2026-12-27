package com.glassvault.app.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.glassvault.app.data.StorageRepository
import com.glassvault.app.model.NavTab
import com.glassvault.app.model.SortOrder
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.components.CreateFolderDialog
import com.glassvault.app.ui.components.DeleteConfirmDialog
import com.glassvault.app.ui.components.FileActionsSheet
import com.glassvault.app.ui.components.FileDetailsDialog
import com.glassvault.app.ui.components.JunkCleanSheet
import com.glassvault.app.ui.components.RenameFileDialog
import com.glassvault.app.ui.screens.CleanScreen
import com.glassvault.app.ui.screens.FoldersScreen
import com.glassvault.app.ui.screens.HomeScreen
import com.glassvault.app.ui.screens.PhotoViewerScreen
import com.glassvault.app.ui.screens.SettingsScreen
import com.glassvault.app.ui.theme.AmbientCanvasBackground
import com.glassvault.app.ui.theme.FloatingLiquidDock
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.util.isImageFile

private const val ROUTE_PHOTO_VIEWER = "photo_viewer"

@Composable
fun GlassVaultApp(
    viewModel: StorageViewModel,
    onOpenPermissionSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavTab.HOME.route

    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var createFolderTargetPath by remember { mutableStateOf(StorageRepository.rootStoragePath()) }
    var activeActionFile by remember { mutableStateOf<VaultFile?>(null) }
    var renameTargetFile by remember { mutableStateOf<VaultFile?>(null) }
    var deleteTargetFile by remember { mutableStateOf<VaultFile?>(null) }
    var detailsTargetFile by remember { mutableStateOf<VaultFile?>(null) }
    var detailsImageDims by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    var viewerImages by remember { mutableStateOf<List<VaultFile>>(emptyList()) }
    var viewerInitialIndex by remember { mutableIntStateOf(0) }
    var cleanOpenedFromHome by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    LaunchedEffect(detailsTargetFile) {
        val target = detailsTargetFile
        detailsImageDims = if (target != null && !target.isDirectory && isImageFile(target.name)) {
            StorageRepository.getImageDimensions(target.path)
        } else {
            null
        }
    }

    fun navigateToTab(tab: NavTab) {
        cleanOpenedFromHome = false
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openFileItem(file: VaultFile, contextList: List<VaultFile>) {
        if (file.isDirectory) {
            viewModel.navigateToDirectory(file.path)
            navigateToTab(NavTab.FOLDERS)
        } else if (isImageFile(file.name)) {
            val images = contextList.filter { !it.isDirectory && isImageFile(it.name) }
                .ifEmpty { listOf(file) }
            val idx = images.indexOfFirst { it.path == file.path }.coerceAtLeast(0)
            viewerImages = images
            viewerInitialIndex = idx
            navController.navigate(ROUTE_PHOTO_VIEWER)
        } else {
            viewModel.openFileExternally(file)
        }
    }

    AmbientCanvasBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = NavTab.HOME.route,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(NavTab.HOME.route) {
                    HomeScreen(
                        state = state,
                        onSearchChange = viewModel::setSearchQuery,
                        onSettingsClick = { navigateToTab(NavTab.SETTINGS) },
                        onHeroSpaceClick = {
                            cleanOpenedFromHome = true
                            navController.navigate(NavTab.CLEAN.route) {
                                launchSingleTop = true
                            }
                        },
                        onSeeAllFoldersClick = {
                            viewModel.clearCategoryFilter()
                            viewModel.navigateToDirectory(StorageRepository.rootStoragePath())
                            navigateToTab(NavTab.FOLDERS)
                        },
                        onSeeRecentClick = {
                            viewModel.clearCategoryFilter()
                            viewModel.setSortOrder(SortOrder.DATE_DESC)
                            viewModel.navigateToDirectory(StorageRepository.rootStoragePath())
                            navigateToTab(NavTab.FOLDERS)
                        },
                        onFolderClick = { path ->
                            viewModel.navigateToDirectory(path)
                            navigateToTab(NavTab.FOLDERS)
                        },
                        onFileClick = { file, list -> openFileItem(file, list) },
                        onFileMenuClick = { activeActionFile = it }
                    )
                }

                composable(NavTab.FOLDERS.route) {
                    FoldersScreen(
                        state = state,
                        onNavigateToDirectory = viewModel::navigateToDirectory,
                        onNavigateUpDirectory = viewModel::navigateUpDirectory,
                        onClearCategoryFilter = viewModel::clearCategoryFilter,
                        onSearchChange = viewModel::setSearchQuery,
                        onSortChange = viewModel::setSortOrder,
                        onToggleGridView = viewModel::toggleGridView,
                        onRefresh = { viewModel.refreshAll(pullToRefresh = true) },
                        onFileClick = { file, list -> openFileItem(file, list) },
                        onFileMenuClick = { activeActionFile = it }
                    )
                }

                composable(NavTab.CLEAN.route) {
                    CleanScreen(
                        state = state,
                        showBackButton = cleanOpenedFromHome,
                        onBackClick = {
                            cleanOpenedFromHome = false
                            navController.popBackStack()
                        },
                        onSearchChange = viewModel::setSearchQuery,
                        onCycleSort = {
                            val entries = SortOrder.entries
                            val next = entries[(entries.indexOf(state.sortOrder) + 1) % entries.size]
                            viewModel.setSortOrder(next)
                        },
                        onRescanStorage = { viewModel.refreshAll(pullToRefresh = true) },
                        onScanJunkClick = viewModel::scanForJunk,
                        onCategoryClick = { category ->
                            viewModel.setSearchQuery("")
                            viewModel.openCategoryFilter(category)
                            navigateToTab(NavTab.FOLDERS)
                        },
                        onFileClick = { file, list -> openFileItem(file, list) },
                        onFileMenuClick = { activeActionFile = it }
                    )
                }

                composable(NavTab.SETTINGS.route) {
                    SettingsScreen(
                        state = state,
                        onOpenPermissionSettings = onOpenPermissionSettings,
                        onToggleShowHidden = viewModel::setShowHiddenFiles,
                        onToggleEnhancedBlur = viewModel::setEnhancedGlassBlur
                    )
                }

                composable(ROUTE_PHOTO_VIEWER) {
                    PhotoViewerScreen(
                        images = viewerImages,
                        initialIndex = viewerInitialIndex,
                        onBack = { navController.popBackStack() },
                        onShare = viewModel::shareFile
                    )
                }
            }

            if (currentRoute != ROUTE_PHOTO_VIEWER) {
                val activeTab = NavTab.entries.firstOrNull { it.route == currentRoute } ?: NavTab.HOME
                FloatingLiquidDock(
                    currentTab = activeTab,
                    onSelectTab = ::navigateToTab,
                    onAddClick = {
                        createFolderTargetPath = if (currentRoute == NavTab.FOLDERS.route && state.selectedCategoryFilter == null) {
                            state.currentDirectory
                        } else {
                            StorageRepository.rootStoragePath()
                        }
                        showCreateFolderDialog = true
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = if (currentRoute == NavTab.CLEAN.route) 166.dp else 96.dp
                    )
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Color(0xEE181F36),
                    contentColor = VaultColors.TextPrimary
                )
            }
        }
    }

    activeActionFile?.let { file ->
        FileActionsSheet(
            file = file,
            onDismiss = { activeActionFile = null },
            onOpenWith = {
                if (file.isDirectory) {
                    viewModel.navigateToDirectory(file.path)
                    navigateToTab(NavTab.FOLDERS)
                } else {
                    viewModel.openFileExternally(file)
                }
            },
            onShare = { viewModel.shareFile(file) },
            onRename = { renameTargetFile = file },
            onDetails = { detailsTargetFile = file },
            onDelete = { deleteTargetFile = file }
        )
    }

    if (showCreateFolderDialog) {
        CreateFolderDialog(
            parentPath = createFolderTargetPath,
            onDismiss = { showCreateFolderDialog = false },
            onCreate = { name ->
                showCreateFolderDialog = false
                viewModel.createFolder(name, createFolderTargetPath)
            }
        )
    }

    renameTargetFile?.let { file ->
        RenameFileDialog(
            file = file,
            onDismiss = { renameTargetFile = null },
            onRename = { newName ->
                renameTargetFile = null
                viewModel.renameFile(file, newName)
            }
        )
    }

    deleteTargetFile?.let { file ->
        DeleteConfirmDialog(
            file = file,
            onDismiss = { deleteTargetFile = null },
            onConfirm = {
                deleteTargetFile = null
                viewModel.deleteFile(file)
            }
        )
    }

    detailsTargetFile?.let { file ->
        FileDetailsDialog(
            file = file,
            dimensions = detailsImageDims,
            onDismiss = { detailsTargetFile = null }
        )
    }

    if (state.showJunkSheet) {
        JunkCleanSheet(
            isScanning = state.isScanningJunk,
            result = state.junkScanResult,
            onDismiss = viewModel::dismissJunkSheet,
            onConfirmClean = viewModel::confirmCleanJunk
        )
    }
}
