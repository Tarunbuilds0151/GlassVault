package com.glassvault.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassvault.app.data.StorageRepository
import com.glassvault.app.model.SortOrder
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.FileIconTile
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassSearchBar
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.glassSurface
import com.glassvault.app.ui.theme.liquidGlassPress
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatCount
import com.glassvault.app.util.formatRelativeDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoldersScreen(
    state: VaultUiState,
    onNavigateToDirectory: (String) -> Unit,
    onNavigateUpDirectory: () -> Boolean,
    onClearCategoryFilter: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onToggleGridView: () -> Unit,
    onRefresh: () -> Unit,
    onFileClick: (VaultFile, List<VaultFile>) -> Unit,
    onFileMenuClick: (VaultFile) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val rootPath = remember { StorageRepository.rootStoragePath() }
    val breadcrumbState = rememberLazyListState()

    BackHandler(
        enabled = state.selectedCategoryFilter != null || state.currentDirectory != rootPath
    ) {
        if (state.selectedCategoryFilter != null) {
            onClearCategoryFilter()
        } else {
            onNavigateUpDirectory()
        }
    }

    val displayedFiles = remember(
        state.selectedCategoryFilter,
        state.categorizedFiles,
        state.directoryFiles,
        state.searchQuery,
        state.sortOrder
    ) {
        val cat = state.selectedCategoryFilter
        if (cat == null) {
            state.directoryFiles
        } else {
            val q = state.searchQuery.trim().lowercase()
            val list = state.categorizedFiles[cat].orEmpty()
                .filter { q.isEmpty() || it.name.lowercase().contains(q) }
            when (state.sortOrder) {
                SortOrder.NAME_ASC -> list.sortedBy { it.name.lowercase() }
                SortOrder.DATE_DESC -> list.sortedByDescending { it.lastModifiedMs }
                SortOrder.SIZE_DESC -> list.sortedByDescending { it.sizeBytes }
            }
        }
    }

    val breadcrumbs = remember(state.currentDirectory, rootPath) {
        val rel = state.currentDirectory.removePrefix(rootPath).trim('/')
        val list = mutableListOf("Internal" to rootPath)
        if (rel.isNotEmpty()) {
            var acc = rootPath
            rel.split('/').forEach { segment ->
                acc = "$acc/$segment"
                list += segment to acc
            }
        }
        list
    }

    LaunchedEffect(breadcrumbs.size) {
        if (breadcrumbs.isNotEmpty()) {
            breadcrumbState.animateScrollToItem(breadcrumbs.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.selectedCategoryFilter != null || state.currentDirectory != rootPath) {
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Up",
                        onClick = {
                            if (state.selectedCategoryFilter != null) onClearCategoryFilter()
                            else onNavigateUpDirectory()
                        },
                        size = 40.dp
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = state.selectedCategoryFilter?.label ?: "All Files",
                        color = VaultColors.TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "${formatCount(displayedFiles.size)} items",
                        color = VaultColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassCircleButton(
                    icon = if (state.isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                    contentDescription = "Toggle grid or list",
                    onClick = onToggleGridView,
                    size = 40.dp
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    onClick = onRefresh,
                    size = 40.dp
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Search Bar
        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            GlassSearchBar(
                query = state.searchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Filter current view..."
            )
        }

        Spacer(Modifier.height(12.dp))

        // Breadcrumb or Category Bar + Sort Pills
        if (state.selectedCategoryFilter != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .liquidGlassPress(scaleDown = 0.94f, shape = CircleShape)
                        .clip(CircleShape)
                        .background(VaultColors.ObsidianCtaBottom, CircleShape)
                        .clickable(onClick = onClearCategoryFilter)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = state.selectedCategoryFilter.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear category",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                SortRow(current = state.sortOrder, onSelect = onSortChange)
            }
        } else {
            LazyRow(
                state = breadcrumbState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(breadcrumbs, key = { _, item -> item.second }) { idx, (label, path) ->
                    val isCurrent = path == state.currentDirectory
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = tween(200),
                                fadeOutSpec = tween(140),
                                placementSpec = MotionTokens.snappySpec()
                            )
                            .staggeredGlassReveal(index = idx, key = path)
                    ) {
                        Box(
                            modifier = Modifier
                                .liquidGlassPress(scaleDown = 0.94f, shape = CircleShape)
                                .clip(CircleShape)
                                .then(
                                    if (isCurrent) {
                                        Modifier
                                            .background(VaultColors.CardWhite, CircleShape)
                                            .border(1.dp, VaultColors.CardHairline, CircleShape)
                                    } else {
                                        Modifier.glassSurface(shape = CircleShape)
                                    }
                                )
                                .clickable { onNavigateToDirectory(path) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isCurrent) VaultColors.TextPrimary else VaultColors.TextMuted,
                                fontSize = 12.sp,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                        if (!isCurrent) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = VaultColors.IconSilver,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                SortRow(current = state.sortOrder, onSelect = onSortChange)
            }
        }

        Spacer(Modifier.height(12.dp))

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            if (displayedFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 40.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    GlassSurfaceBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredGlassReveal(index = 0),
                        shape = RoundedCornerShape(20.dp),
                        topColor = VaultColors.CardWhite,
                        bottomColor = VaultColors.CardWhite
                    ) {
                        Text(
                            text = "This folder is empty",
                            color = VaultColors.TextMuted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(22.dp)
                        )
                    }
                }
            } else {
                AnimatedContent(
                    targetState = state.isGridView,
                    contentKey = { it },
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(150)).togetherWith(fadeOut(tween(120)))
                        } else {
                            (scaleIn(
                                initialScale = 0.97f,
                                animationSpec = MotionTokens.fluidSpec()
                            ) + fadeIn(tween(220)))
                                .togetherWith(
                                    scaleOut(
                                        targetScale = 0.98f,
                                        animationSpec = tween(150)
                                    ) + fadeOut(tween(150))
                                )
                        }
                    },
                    label = "foldersViewModeMorph"
                ) { isGrid ->
                    if (isGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 2.dp,
                                bottom = 124.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayedFiles, key = { it.path }) { file ->
                                FileGridGlassCard(
                                    file = file,
                                    onClick = {
                                        if (file.isDirectory) onNavigateToDirectory(file.path)
                                        else onFileClick(file, displayedFiles)
                                    },
                                    onMoreClick = { onFileMenuClick(file) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = MotionTokens.fluidSpec()
                                    )
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 2.dp,
                                bottom = 124.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayedFiles, key = { it.path }) { file ->
                                RecentFileGlassRow(
                                    file = file,
                                    onClick = {
                                        if (file.isDirectory) onNavigateToDirectory(file.path)
                                        else onFileClick(file, displayedFiles)
                                    },
                                    onMoreClick = { onFileMenuClick(file) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = MotionTokens.fluidSpec()
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortRow(
    current: SortOrder,
    onSelect: (SortOrder) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SortOrder.entries.forEach { order ->
            val selected = order == current
            Box(
                modifier = Modifier
                    .liquidGlassPress(scaleDown = 0.94f, shape = CircleShape)
                    .clip(CircleShape)
                    .then(
                        if (selected) {
                            Modifier
                                .background(VaultColors.CardWhite, CircleShape)
                                .border(1.dp, VaultColors.CardHairline, CircleShape)
                        } else {
                            Modifier.glassSurface(shape = CircleShape)
                        }
                    )
                    .clickable { onSelect(order) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = order.label,
                    color = if (selected) VaultColors.TextPrimary else VaultColors.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun FileGridGlassCard(
    file: VaultFile,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurfaceBox(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .liquidGlassPress(scaleDown = 0.96f, haptic = true, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        topColor = Color(0xF8FFFFFF),
        bottomColor = Color(0xEEFFFFFF),
        rimBright = Color.White,
        rimDim = VaultColors.CardHairline,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FileIconTile(file = file, size = 54.dp)
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Options",
                        tint = VaultColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = file.name,
                    color = VaultColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (file.isDirectory) {
                        "${file.childCount} items"
                    } else {
                        "${formatBytes(file.sizeBytes)} • ${formatRelativeDate(file.lastModifiedMs)}"
                    },
                    color = VaultColors.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
