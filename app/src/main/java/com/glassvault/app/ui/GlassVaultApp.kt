package com.glassvault.app.ui

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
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
import com.glassvault.app.ui.screens.VideoPlayerScreen
import com.glassvault.app.ui.theme.AmbientCanvasBackground
import com.glassvault.app.ui.theme.BottomDockFadeScrim
import com.glassvault.app.ui.theme.FloatingLiquidDock
import com.glassvault.app.ui.theme.GlassColors
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.util.isImageFile
import com.glassvault.app.util.isVideoFile
import kotlinx.coroutines.delay

@Composable
fun GlassVaultApp(
    viewModel: StorageViewModel,
    onOpenPermissionSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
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
    var showPhotoViewer by remember { mutableStateOf(false) }
    var activeVideoFile by remember { mutableStateOf<VaultFile?>(null) }
    var cleanOpenedFromHome by remember { mutableStateOf(false) }

    val isMediaOverlayOpen by remember {
        derivedStateOf { showPhotoViewer || activeVideoFile != null }
    }

    // Dynamic system bar icon contrast reacting to theme AND full-screen dark media viewers
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        val useLightBars = !palette.isDark && !isMediaOverlayOpen
        controller.isAppearanceLightStatusBars = useLightBars
        controller.isAppearanceLightNavigationBars = useLightBars
    }

    // Scroll-reactive dock compaction
    var scrollDownTrigger by remember { mutableStateOf(false) }
    var lastScrollDownAt by remember { mutableLongStateOf(0L) }
    val isDockCompacted by remember { derivedStateOf { scrollDownTrigger && !isMediaOverlayOpen } }

    LaunchedEffect(lastScrollDownAt) {
        if (lastScrollDownAt > 0L && scrollDownTrigger) {
            delay(900L)
            scrollDownTrigger = false
        }
    }

    LaunchedEffect(currentRoute) {
        scrollDownTrigger = false
    }

    val dockScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (consumed.y < -4f) {
                        if (!scrollDownTrigger) scrollDownTrigger = true
                        lastScrollDownAt = System.currentTimeMillis()
                    } else if (consumed.y > 4f && scrollDownTrigger) {
                        scrollDownTrigger = false
                    }
                }
                return Offset.Zero
            }
        }
    }

    val backdropScale by animateFloatAsState(
        targetValue = if (isMediaOverlayOpen && !reducedMotion) 0.94f else 1f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringFluid,
        label = "mediaBackdropScale"
    )
    val backdropDimAlpha by animateFloatAsState(
        targetValue = if (isMediaOverlayOpen) 0.65f else 1f,
        animationSpec = tween(220),
        label = "mediaBackdropAlpha"
    )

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
        when {
            file.isDirectory -> {
                viewModel.navigateToDirectory(file.path)
                navigateToTab(NavTab.FOLDERS)
            }
            isImageFile(file.name) -> {
                val images = contextList.filter { !it.isDirectory && isImageFile(it.name) }
                    .ifEmpty { listOf(file) }
                viewerImages = images
                viewerInitialIndex = images.indexOfFirst { it.path == file.path }.coerceAtLeast(0)
                showPhotoViewer = true
            }
            isVideoFile(file.name) -> {
                activeVideoFile = file
            }
            else -> {
                viewModel.openFileExternally(file)
            }
        }
    }

    AmbientCanvasBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(dockScrollConnection)
                    .graphicsLayer {
                        scaleX = backdropScale
                        scaleY = backdropScale
                        alpha = backdropDimAlpha
                    }
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavTab.HOME.route,
                    enterTransition = {
                        if (reducedMotion) {
                            fadeIn(tween(150))
                        } else if (
                            initialState.destination.route == NavTab.HOME.route &&
                            targetState.destination.route == NavTab.CLEAN.route &&
                            cleanOpenedFromHome
                        ) {
                            slideInHorizontally(initialOffsetX = { it }, animationSpec = MotionTokens.fluidSpec()) + fadeIn(tween(220))
                        } else {
                            scaleIn(initialScale = 0.985f, animationSpec = MotionTokens.dropletSpec()) + fadeIn(tween(190))
                        }
                    },
                    exitTransition = {
                        if (reducedMotion) {
                            fadeOut(tween(140))
                        } else if (
                            initialState.destination.route == NavTab.HOME.route &&
                            targetState.destination.route == NavTab.CLEAN.route &&
                            cleanOpenedFromHome
                        ) {
                            slideOutHorizontally(targetOffsetX = { -it / 5 }, animationSpec = MotionTokens.fluidSpec()) +
                                scaleOut(targetScale = 0.94f, animationSpec = MotionTokens.fluidSpec()) +
                                fadeOut(tween(220), targetAlpha = 0.65f)
                        } else {
                            fadeOut(tween(150))
                        }
                    },
                    popEnterTransition = {
                        if (reducedMotion) {
                            fadeIn(tween(150))
                        } else {
                            slideInHorizontally(initialOffsetX = { -it / 5 }, animationSpec = MotionTokens.fluidSpec()) +
                                scaleIn(initialScale = 0.94f, animationSpec = MotionTokens.fluidSpec()) +
                                fadeIn(tween(220), initialAlpha = 0.65f)
                        }
                    },
                    popExitTransition = {
                        if (reducedMotion) {
                            fadeOut(tween(140))
                        } else {
                            slideOutHorizontally(targetOffsetX = { it }, animationSpec = MotionTokens.fluidSpec()) + fadeOut(tween(180))
                        }
                    }
                ) {
                    composable(NavTab.HOME.route) {
                        HomeScreen(
                            state = state,
                            onToggleTheme = { viewModel.toggleTheme(palette.isDark) },
                            onSearchChange = viewModel::setSearchQuery,
                            onSettingsClick = { navigateToTab(NavTab.SETTINGS) },
                            onHeroSpaceClick = {
                                cleanOpenedFromHome = true
                                navController.navigate(NavTab.CLEAN.route) { launchSingleTop = true }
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
                            onThemeModeChange = viewModel::setThemeMode,
                            onColorfulAccentsChange = viewModel::setUseColorfulAccents,
                            onAppFontChange = viewModel::setAppFont,
                            onToggleShowHidden = viewModel::setShowHiddenFiles,
                            onToggleEnhancedBlur = viewModel::setEnhancedGlassBlur
                        )
                    }
                }
            }

            if (!isMediaOverlayOpen) {
                BottomDockFadeScrim(modifier = Modifier.align(Alignment.BottomCenter))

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
                    isCompacted = isDockCompacted,
                    isCreateFolderOpen = showCreateFolderDialog,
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
                        bottom = if (currentRoute == NavTab.CLEAN.route) 156.dp else 90.dp
                    )
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.ctaBgBottom,
                    contentColor = palette.ctaText
                )
            }

            AnimatedVisibility(
                visible = showPhotoViewer,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(160))
            ) {
                PhotoViewerScreen(
                    images = viewerImages,
                    initialIndex = viewerInitialIndex,
                    onBack = { showPhotoViewer = false },
                    onShare = viewModel::shareFile
                )
            }

            AnimatedVisibility(
                visible = activeVideoFile != null,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(160))
            ) {
                activeVideoFile?.let { video ->
                    VideoPlayerScreen(
                        video = video,
                        onBack = { activeVideoFile = null },
                        onOpenExternally = viewModel::openFileExternally
                    )
                }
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
