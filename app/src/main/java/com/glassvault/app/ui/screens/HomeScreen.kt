package com.glassvault.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.FileIconTile
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassSearchBar
import com.glassvault.app.ui.theme.GlassShimmerBox
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.MacOsGlassFolderCard
import com.glassvault.app.ui.theme.StackedGlassHeroCard
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.glassSurface
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatRelativeDate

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
    val searchResults = remember(state.searchQuery, state.allIndexedFiles) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else state.allIndexedFiles.filter { it.name.lowercase().contains(q) }.take(60)
    }

    LazyColumn(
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
        item {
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
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Storage info and settings",
                    onClick = onSettingsClick,
                    size = 44.dp
                )
            }
        }

        // 2. Search Bar
        item {
            GlassSearchBar(
                query = state.searchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Search files..."
            )
        }

        if (state.searchQuery.isNotBlank()) {
            item {
                SectionHeaderRow(
                    title = "Search Results (${searchResults.size})",
                    showMore = false,
                    onMoreClick = {}
                )
            }
            if (searchResults.isEmpty()) {
                item {
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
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
                items(searchResults, key = { it.path }) { file ->
                    RecentFileGlassRow(
                        file = file,
                        onClick = { onFileClick(file, searchResults) },
                        onMoreClick = { onFileMenuClick(file) }
                    )
                }
            }
        } else {
            // 3. Hero "Available Space" Card
            item {
                AvailableSpaceHeroCard(
                    usedBytes = state.storageStats.usedBytes,
                    totalBytes = state.storageStats.totalBytes,
                    usedFraction = state.storageStats.usedFraction,
                    onClick = onHeroSpaceClick
                )
            }

            // 4. "My Folders" 2-column grid
            item {
                SectionHeaderRow(
                    title = "My Folders",
                    showMore = true,
                    onMoreClick = onSeeAllFoldersClick
                )
            }

            item {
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
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { folder ->
                                    MacOsGlassFolderCard(
                                        folder = folder,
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
            item {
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
                item {
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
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
                items(state.recentFiles, key = { it.path }) { file ->
                    RecentFileGlassRow(
                        file = file,
                        onClick = { onFileClick(file, state.recentFiles) },
                        onMoreClick = { onFileMenuClick(file) }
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
    onClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = usedFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "heroProgress"
    )

    StackedGlassHeroCard(
        cornerRadius = 24.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            // Organic liquid-glass cloudy waves + 4x4 top-right dot matrix
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Deep sapphire diagonal wash
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            VaultColors.HeroBlueDark.copy(alpha = 0.85f),
                            VaultColors.HeroBlueMid.copy(alpha = 0.55f),
                            VaultColors.HeroBlueDeep.copy(alpha = 0.92f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )

                // Organic cloudy wave highlight 1
                val wave1 = Path().apply {
                    moveTo(0f, h * 0.68f)
                    cubicTo(w * 0.25f, h * 0.35f, w * 0.55f, h * 0.95f, w * 0.88f, h * 0.25f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = wave1,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0x385E7CE2),
                            Color(0x0A1B2754)
                        )
                    )
                )

                // Soft glowing ambient orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x4D7EA1FF),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.78f, h * 0.28f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(w * 0.78f, h * 0.28f)
                )

                // Faint 4x4 dot matrix in top-right corner
                val startX = w - 58.dp.toPx()
                val startY = 18.dp.toPx()
                val step = 11.dp.toPx()
                for (row in 0 until 4) {
                    for (col in 0 until 4) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.16f - (row * 0.02f)),
                            radius = 1.6.dp.toPx(),
                            center = Offset(startX + col * step, startY + row * step)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left 52.dp frosted folder icon with tiny bright status dot
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .glassSurface(
                            shape = RoundedCornerShape(16.dp),
                            topColor = Color.White.copy(alpha = 0.22f),
                            bottomColor = Color(0x881A2447),
                            rimBright = Color.White.copy(alpha = 0.42f),
                            rimDim = Color.White.copy(alpha = 0.08f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = VaultColors.TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(VaultColors.AccentCyan)
                            .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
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
                        color = VaultColors.TextIce,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(14.dp))

                    // 6.dp rounded horizontal progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color(0x660B1024))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFA7C1FF),
                                            VaultColors.TextPrimary
                                        )
                                    )
                                )
                        )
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
                    .clip(CircleShape)
                    .glassSurface(shape = CircleShape)
                    .clickable(onClick = onMoreClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "View all",
                    tint = VaultColors.TextIce,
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
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp)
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
