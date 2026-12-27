package com.glassvault.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassvault.app.model.CategorySummary
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.FileIconTile
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassColors
import com.glassvault.app.ui.theme.GlassSearchBar
import com.glassvault.app.ui.theme.GlassShimmerBox
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MacOsGlassFolderCard
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.StackedGlassHeroCard
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.contrastTintFor
import com.glassvault.app.ui.theme.glassSurface
import com.glassvault.app.ui.theme.liquidDropletPress
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatRelativeDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    state: VaultUiState,
    selectedPaths: Set<String> = emptySet(),
    onToggleSelection: (String) -> Unit = {},
    onVisiblePathsChange: (List<String>) -> Unit = {},
    onToggleTheme: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onHeroSpaceClick: () -> Unit,
    onSeeAllFoldersClick: () -> Unit,
    onSeeRecentClick: () -> Unit,
    onFolderClick: (String) -> Unit,
    onFileClick: (VaultFile, List<VaultFile>) -> Unit,
    onFileMenuClick: (VaultFile) -> Unit
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val listState = rememberLazyListState()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Collapsible search header driven by lightweight NestedScrollConnection + derivedStateOf
    var scrolledDown by remember { mutableStateOf(false) }
    var searchFocused by remember { mutableStateOf(false) }
    val isAtTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 8 }
    }
    val showSearch by remember(state.searchQuery) {
        derivedStateOf { isAtTop || !scrolledDown || state.searchQuery.isNotBlank() || searchFocused }
    }

    val searchNestedScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y < -8f && !scrolledDown) {
                        scrolledDown = true
                    } else if (available.y > 8f && scrolledDown) {
                        scrolledDown = false
                    }
                }
                return Offset.Zero
            }
        }
    }

    val searchHeight by animateDpAsState(
        targetValue = if (showSearch) 62.dp else 0.dp,
        animationSpec = if (reducedMotion) snap() else MotionTokens.fluidSpec(),
        label = "homeSearchCollapseHeight"
    )
    val searchAlpha by animateFloatAsState(
        targetValue = if (showSearch) 1f else 0f,
        animationSpec = tween(durationMillis = if (showSearch) 180 else 130),
        label = "homeSearchCollapseAlpha"
    )
    val searchSlideProgress by animateFloatAsState(
        targetValue = if (showSearch) 0f else -1f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringFluid,
        label = "homeSearchSlide"
    )

    val topRecentFiles = remember(state.recentFiles) {
        state.recentFiles.take(5)
    }

    val searchResults = remember(state.searchQuery, state.allIndexedFiles) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else state.allIndexedFiles.filter { it.name.lowercase().contains(q) }.take(60)
    }

    LaunchedEffect(state.searchQuery, searchResults, state.quickFolders, topRecentFiles) {
        val visible = if (state.searchQuery.isNotBlank()) {
            searchResults.map { it.path }
        } else {
            state.quickFolders.map { it.path } + topRecentFiles.map { it.path }
        }
        onVisiblePathsChange(visible)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .nestedScroll(searchNestedScroll)
    ) {
        // 1. Pinned Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp)
                .height(46.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "GlassVault.",
                color = palette.textPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassSurfaceBox(
                    modifier = Modifier
                        .size(42.dp)
                        .liquidDropletPress(haptic = true, shape = CircleShape)
                        .clickable(onClick = onToggleTheme),
                    shape = CircleShape,
                    topColor = palette.cardBg,
                    bottomColor = palette.glassBottomFill,
                    rimBright = palette.glassRimBright,
                    rimDim = palette.cardBorder,
                    shadowElevation = 8.dp
                ) {
                    AnimatedContent(
                        targetState = palette.isDark,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.6f, animationSpec = MotionTokens.dropletSpec()) + fadeIn(tween(180)))
                                .togetherWith(scaleOut(targetScale = 0.6f, animationSpec = tween(140)) + fadeOut(tween(140)))
                        },
                        modifier = Modifier.align(Alignment.Center),
                        label = "themeIconMorph"
                    ) { dark ->
                        Icon(
                            imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (dark) "Switch to Grey theme" else "Switch to Mono theme",
                            tint = palette.iconPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Storage info and settings",
                    onClick = onSettingsClick,
                    size = 42.dp
                )
            }
        }

        // 2. Collapsible Frosted Search Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(searchHeight)
                .padding(horizontal = 20.dp)
                .graphicsLayer {
                    alpha = searchAlpha
                    if (!reducedMotion) {
                        translationY = searchSlideProgress * 22.dp.toPx()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (searchHeight > 2.dp) {
                GlassSearchBar(
                    query = state.searchQuery,
                    onQueryChange = onSearchChange,
                    placeholder = "Search files...",
                    onFocusChange = { searchFocused = it }
                )
            }
        }

        // Scrollable Body
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 112.dp + navBottom
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.searchQuery.isNotBlank()) {
                item(key = "search_header", contentType = "section_header") {
                    SectionHeaderRow(
                        title = "Search Results (${searchResults.size})",
                        showMore = false,
                        onMoreClick = {}
                    )
                }
                if (searchResults.isEmpty()) {
                    item(key = "search_empty", contentType = "empty") {
                        GlassSurfaceBox(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            topColor = palette.cardBg,
                            bottomColor = palette.cardBg,
                            rimDim = palette.cardBorder
                        ) {
                            Text(
                                text = "No matching files found for \"${state.searchQuery}\"",
                                color = palette.textMuted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = searchResults,
                        key = { _, file -> file.path },
                        contentType = { _, _ -> "file_row" }
                    ) { idx, file ->
                        RecentFileGlassRow(
                            file = file,
                            isSelected = file.path in selectedPaths,
                            selectionMode = selectedPaths.isNotEmpty(),
                            onClick = {
                                if (selectedPaths.isNotEmpty()) onToggleSelection(file.path)
                                else onFileClick(file, searchResults)
                            },
                            onLongClick = { onToggleSelection(file.path) },
                            onMoreClick = { onFileMenuClick(file) },
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = tween(200),
                                    fadeOutSpec = tween(140),
                                    placementSpec = MotionTokens.fluidSpec()
                                )
                                .staggeredGlassReveal(index = idx, key = file.path)
                        )
                    }
                }
            } else {
                // 3. Hero "Available Space" Card (120.dp height)
                item(key = "hero_space", contentType = "hero") {
                    AvailableSpaceHeroCard(
                        usedBytes = state.storageStats.usedBytes,
                        totalBytes = state.storageStats.totalBytes,
                        usedFraction = state.storageStats.usedFraction,
                        categories = state.categories,
                        onClick = onHeroSpaceClick,
                        modifier = Modifier.graphicsLayer {
                            val rawScroll = if (listState.firstVisibleItemIndex == 0) {
                                listState.firstVisibleItemScrollOffset.toFloat()
                            } else {
                                (listState.firstVisibleItemIndex * 180f) + listState.firstVisibleItemScrollOffset
                            }
                            val clamped = rawScroll.coerceIn(0f, 400f)
                            val ratio = clamped / 400f
                            if (!reducedMotion) {
                                translationY = clamped * 0.14f
                                val scale = 1f - 0.035f * ratio
                                scaleX = scale
                                scaleY = scale
                            }
                            alpha = 1f - 0.14f * ratio
                        }
                    )
                }

                // 4. "My Folders" 2-column grid (compact neutral glass cards)
                item(key = "folders_header", contentType = "section_header") {
                    SectionHeaderRow(
                        title = "My Folders",
                        showMore = true,
                        onMoreClick = onSeeAllFoldersClick
                    )
                }

                item(key = "folders_grid", contentType = "folders_grid") {
                    if (state.isScanning && state.quickFolders.isEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GlassShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(138.dp),
                                shape = RoundedCornerShape(20.dp)
                            )
                            GlassShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(138.dp),
                                shape = RoundedCornerShape(20.dp)
                            )
                        }
                    } else {
                        val rows = state.quickFolders.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEachIndexed { rowIdx, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEachIndexed { colIdx, folder ->
                                        MacOsGlassFolderCard(
                                            folder = folder,
                                            index = rowIdx * 2 + colIdx,
                                            isSelected = folder.path in selectedPaths,
                                            selectionMode = selectedPaths.isNotEmpty(),
                                            onClick = {
                                                if (selectedPaths.isNotEmpty()) onToggleSelection(folder.path)
                                                else onFolderClick(folder.path)
                                            },
                                            onLongClick = { onToggleSelection(folder.path) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. "Recent Files" Section — Strictly top 5 items
                item(key = "recent_header", contentType = "section_header") {
                    Spacer(Modifier.height(2.dp))
                    SectionHeaderRow(
                        title = "Recent Files",
                        showMore = true,
                        onMoreClick = onSeeRecentClick
                    )
                }

                if (state.isScanning && topRecentFiles.isEmpty()) {
                    items(4, contentType = { "shimmer" }) {
                        GlassShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(74.dp),
                            shape = RoundedCornerShape(18.dp)
                        )
                    }
                } else if (topRecentFiles.isEmpty()) {
                    item(key = "recent_empty", contentType = "empty") {
                        GlassSurfaceBox(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            topColor = palette.cardBg,
                            bottomColor = palette.cardBg,
                            rimDim = palette.cardBorder
                        ) {
                            Text(
                                text = "No recent files detected on internal storage yet.",
                                color = palette.textMuted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = topRecentFiles,
                        key = { _, file -> file.path },
                        contentType = { _, _ -> "file_row" }
                    ) { idx, file ->
                        RecentFileGlassRow(
                            file = file,
                            isSelected = file.path in selectedPaths,
                            selectionMode = selectedPaths.isNotEmpty(),
                            onClick = {
                                if (selectedPaths.isNotEmpty()) onToggleSelection(file.path)
                                else onFileClick(file, state.recentFiles)
                            },
                            onLongClick = { onToggleSelection(file.path) },
                            onMoreClick = { onFileMenuClick(file) },
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = tween(200),
                                    fadeOutSpec = tween(140),
                                    placementSpec = MotionTokens.fluidSpec()
                                )
                                .staggeredGlassReveal(index = idx, key = file.path)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailableSpaceHeroCard(
    usedBytes: Long,
    totalBytes: Long,
    usedFraction: Float,
    categories: List<CategorySummary>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(usedFraction) {
        if (usedFraction > 0f) started = true
    }

    val animatedUsedFraction by animateFloatAsState(
        targetValue = if (started || reducedMotion) usedFraction.coerceIn(0f, 1f) else 0f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringFluid,
        label = "heroSegmentedProgress"
    )

    val driftPhase = if (reducedMotion) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "heroLightDrift")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "driftPhase"
        )
        phase
    }

    val orderedSegments = remember(
        categories,
        palette.catPhotos,
        palette.catAudio,
        palette.catVideos,
        palette.catDocuments,
        palette.catCache
    ) {
        val byCat = categories.associateBy { it.category }
        val specs = listOf(
            FileCategory.PHOTOS to palette.catPhotos,
            FileCategory.AUDIO to palette.catAudio,
            FileCategory.VIDEOS to palette.catVideos,
            FileCategory.DOCUMENTS to palette.catDocuments,
            FileCategory.APKS_OTHER to palette.catCache
        )
        val totalMeasured = specs.sumOf { (cat, _) -> byCat[cat]?.totalBytes ?: 0L }.coerceAtLeast(1L)
        specs.mapNotNull { (cat, color) ->
            val bytes = byCat[cat]?.totalBytes ?: 0L
            if (bytes > 0L) (bytes.toFloat() / totalMeasured.toFloat()) to color else null
        }
    }

    val orbColorPrimary = palette.heroGlow
    val orbColorSecondary = palette.catAudio.copy(alpha = if (palette.isDark) 0.12f else 0.08f)

    StackedGlassHeroCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val orbCenter = Offset(
                    x = w * (0.80f + 0.05f * cos(driftPhase)),
                    y = h * (0.30f + 0.08f * sin(driftPhase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbColorPrimary, orbColorSecondary, Color.Transparent),
                        center = orbCenter,
                        radius = w * 0.44f
                    ),
                    radius = w * 0.44f,
                    center = orbCenter
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (palette.isDark) Color(0xFF1A1A1A) else Color(0xFFE4E7EC))
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(7.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.accentPrimary)
                            .border(1.dp, if (palette.isDark) Color(0xFF0A0A0A) else Color.White, CircleShape)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Available Space",
                        color = palette.textPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (totalBytes > 0L) {
                            "${formatBytes(usedBytes)} of ${formatBytes(totalBytes, decimals = 0)} Used"
                        } else {
                            "Calculating local storage..."
                        },
                        color = palette.textMuted,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(palette.progressTrack)
                    ) {
                        if (animatedUsedFraction > 0.01f) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(animatedUsedFraction.coerceIn(0.04f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (orderedSegments.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(palette.accentPrimary, CircleShape)
                                    )
                                } else {
                                    orderedSegments.forEach { (weight, color) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(weight.coerceAtLeast(0.06f))
                                                .fillMaxHeight()
                                                .background(color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    showMore: Boolean,
    onMoreClick: () -> Unit
) {
    val palette = GlassColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = palette.textPrimary,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (showMore) {
            Box(
                modifier = Modifier
                    .liquidDropletPress(haptic = true, shape = CircleShape)
                    .clip(CircleShape)
                    .glassSurface(
                        shape = CircleShape,
                        topColor = palette.cardBg,
                        bottomColor = palette.glassBottomFill,
                        rimBright = palette.glassRimBright,
                        rimDim = palette.cardBorder
                    )
                    .clickable(onClick = onMoreClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "View all",
                    tint = palette.iconPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecentFileGlassRow(
    file: VaultFile,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    selectionMode: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val palette = GlassColors
    val haptic = LocalHapticFeedback.current
    val rowShape = remember { RoundedCornerShape(18.dp) }
    GlassSurfaceBox(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .then(
                if (isSelected) Modifier.border(2.dp, palette.accentPrimary, rowShape) else Modifier
            )
            .liquidDropletPress(haptic = true, shape = rowShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = if (onLongClick != null) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                } else {
                    null
                }
            ),
        shape = rowShape,
        topColor = palette.cardBg,
        bottomColor = palette.cardBg,
        rimBright = if (isSelected) palette.accentPrimary else palette.glassRimBright,
        rimDim = if (isSelected) palette.accentPrimary.copy(alpha = 0.65f) else palette.cardBorder,
        shadowElevation = if (palette.isDark) 6.dp else 7.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 13.dp, end = if (selectionMode) 16.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileIconTile(file = file, size = 46.dp)
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (file.isDirectory) {
                        "${file.childCount} items • ${formatRelativeDate(file.lastModifiedMs)}"
                    } else {
                        "${formatBytes(file.sizeBytes)} • ${formatRelativeDate(file.lastModifiedMs)}"
                    },
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectionMode) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) palette.accentPrimary else Color.Transparent, CircleShape)
                        .border(
                            width = if (isSelected) 0.dp else 1.5.dp,
                            color = if (isSelected) Color.Transparent else palette.textMuted.copy(alpha = 0.6f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = contrastTintFor(palette.accentPrimary),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            } else {
                IconButton(onClick = onMoreClick) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "File options",
                        tint = palette.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
