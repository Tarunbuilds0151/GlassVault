package com.glassvault.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.glassvault.app.ui.theme.GlassSearchBar
import com.glassvault.app.ui.theme.GlassShimmerBox
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MacOsGlassFolderCard
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.StackedGlassHeroCard
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.glassSurface
import com.glassvault.app.ui.theme.liquidGlassPress
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatRelativeDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    state: VaultUiState,
    onSearchChange: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onHeroSpaceClick: () -> Unit,
    onSeeAllFoldersClick: () -> Unit,
    onSeeRecentClick: () -> Unit,
    onFolderClick: (String) -> Unit,
    onFileClick: (VaultFile, List<VaultFile>) -> Unit,
    onFileMenuClick: (VaultFile) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val listState = rememberLazyListState()

    val searchResults = remember(state.searchQuery, state.allIndexedFiles) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else state.allIndexedFiles.filter { it.name.lowercase().contains(q) }.take(60)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 124.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "GlassVault.",
                    color = VaultColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Storage info and settings",
                    onClick = onSettingsClick,
                    size = 44.dp
                )
            }
        }

        // 2. Light Frosted Search Bar
        item(key = "search") {
            GlassSearchBar(
                query = state.searchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Search files..."
            )
        }

        if (state.searchQuery.isNotBlank()) {
            item(key = "search_header") {
                SectionHeaderRow(
                    title = "Search Results (${searchResults.size})",
                    showMore = false,
                    onMoreClick = {}
                )
            }
            if (searchResults.isEmpty()) {
                item(key = "search_empty") {
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        topColor = VaultColors.CardWhite,
                        bottomColor = VaultColors.CardWhite
                    ) {
                        Text(
                            text = "No matching files found for \"${state.searchQuery}\"",
                            color = VaultColors.TextMuted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(searchResults, key = { _, file -> file.path }) { idx, file ->
                    RecentFileGlassRow(
                        file = file,
                        onClick = { onFileClick(file, searchResults) },
                        onMoreClick = { onFileMenuClick(file) },
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = tween(220),
                                fadeOutSpec = tween(160),
                                placementSpec = MotionTokens.fluidSpec()
                            )
                            .staggeredGlassReveal(index = idx, key = file.path)
                    )
                }
            }
        } else {
            // 3. Light-Glass Hero "Available Space" Card with Multi-Color Segmented Bar
            item(key = "hero_space") {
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
                        val clamped = rawScroll.coerceIn(0f, 440f)
                        val ratio = clamped / 440f
                        if (!reducedMotion) {
                            translationY = clamped * 0.16f
                            val scale = 1f - 0.04f * ratio
                            scaleX = scale
                            scaleY = scale
                        }
                        alpha = 1f - 0.16f * ratio
                    }
                )
            }

            // 4. "My Folders" 2-column grid
            item(key = "folders_header") {
                SectionHeaderRow(
                    title = "My Folders",
                    showMore = true,
                    onMoreClick = onSeeAllFoldersClick
                )
            }

            item(key = "folders_grid") {
                if (state.isScanning && state.quickFolders.isEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GlassShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(150.dp),
                                shape = RoundedCornerShape(22.dp)
                            )
                            GlassShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(150.dp),
                                shape = RoundedCornerShape(22.dp)
                            )
                        }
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
                                        onClick = { onFolderClick(folder.path) },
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

            // 5. "Recent Files" Section
            item(key = "recent_header") {
                Spacer(Modifier.height(2.dp))
                SectionHeaderRow(
                    title = "Recent Files",
                    showMore = true,
                    onMoreClick = onSeeRecentClick
                )
            }

            if (state.isScanning && state.recentFiles.isEmpty()) {
                items(4) {
                    GlassShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            } else if (state.recentFiles.isEmpty()) {
                item(key = "recent_empty") {
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        topColor = VaultColors.CardWhite,
                        bottomColor = VaultColors.CardWhite
                    ) {
                        Text(
                            text = "No recent files detected on internal storage yet.",
                            color = VaultColors.TextMuted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(state.recentFiles, key = { _, file -> file.path }) { idx, file ->
                    RecentFileGlassRow(
                        file = file,
                        onClick = { onFileClick(file, state.recentFiles) },
                        onMoreClick = { onFileMenuClick(file) },
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = tween(220),
                                fadeOutSpec = tween(160),
                                placementSpec = MotionTokens.fluidSpec()
                            )
                            .staggeredGlassReveal(index = idx, key = file.path)
                    )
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
        val infinite = rememberInfiniteTransition(label = "pearlLightDrift")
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

    val orderedSegments = remember(categories) {
        val byCat = categories.associateBy { it.category }
        val specs = listOf(
            FileCategory.PHOTOS to VaultColors.CatPhotos,
            FileCategory.AUDIO to VaultColors.CatAudio,
            FileCategory.VIDEOS to VaultColors.CatVideos,
            FileCategory.DOCUMENTS to VaultColors.CatDocuments,
            FileCategory.APKS_OTHER to VaultColors.CatCache
        )
        val totalMeasured = specs.sumOf { (cat, _) -> byCat[cat]?.totalBytes ?: 0L }.coerceAtLeast(1L)
        specs.mapNotNull { (cat, color) ->
            val bytes = byCat[cat]?.totalBytes ?: 0L
            if (bytes > 0L) (bytes.toFloat() / totalMeasured.toFloat()) to color else null
        }
    }

    StackedGlassHeroCard(
        modifier = modifier,
        cornerRadius = 24.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            // Subtle luminous light-studio refraction + soft azure-pearl orb drift
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val orbCenter = Offset(
                    x = w * (0.78f + 0.05f * cos(driftPhase)),
                    y = h * (0.28f + 0.07f * sin(driftPhase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VaultColors.CatPhotos.copy(alpha = 0.14f),
                            VaultColors.CatAudio.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = orbCenter,
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = orbCenter
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(VaultColors.CatPhotos.copy(alpha = 0.12f))
                        .border(1.dp, VaultColors.CatPhotos.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = VaultColors.CatPhotos,
                        modifier = Modifier.size(26.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(VaultColors.CatPhotos)
                            .border(1.dp, Color.White, CircleShape)
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Available Space",
                        color = VaultColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (totalBytes > 0L) {
                            "${formatBytes(usedBytes)} of ${formatBytes(totalBytes, decimals = 0)} Used"
                        } else {
                            "Calculating local storage..."
                        },
                        color = VaultColors.TextMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(14.dp))

                    // Multi-color segmented bar matching the 5 category colors
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEAECEF))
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
                                            .background(VaultColors.CatPhotos, CircleShape)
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = VaultColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (showMore) {
            Box(
                modifier = Modifier
                    .liquidGlassPress(scaleDown = 0.92f, shape = CircleShape)
                    .clip(CircleShape)
                    .glassSurface(shape = CircleShape)
                    .clickable(onClick = onMoreClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "View all",
                    tint = VaultColors.IconCharcoal,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun RecentFileGlassRow(
    file: VaultFile,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurfaceBox(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
            .liquidGlassPress(scaleDown = 0.97f, haptic = true, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        topColor = Color(0xF5FFFFFF),
        bottomColor = Color(0xEBFFFFFF),
        rimBright = Color.White,
        rimDim = VaultColors.CardHairline,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileIconTile(file = file, size = 48.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    color = VaultColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (file.isDirectory) {
                        "${file.childCount} items • ${formatRelativeDate(file.lastModifiedMs)}"
                    } else {
                        "${formatBytes(file.sizeBytes)} • ${formatRelativeDate(file.lastModifiedMs)}"
                    },
                    color = VaultColors.TextMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onMoreClick) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "File options",
                    tint = VaultColors.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
