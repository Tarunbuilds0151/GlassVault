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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassvault.app.model.CategorySummary
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.SortOrder
import com.glassvault.app.model.StorageStats
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassSearchBar
import com.glassvault.app.ui.theme.GlassShimmerBox
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.StackedGlassHeroCard
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.glassSurface
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatCount
import com.glassvault.app.util.formatWholeGb
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CleanScreen(
    state: VaultUiState,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onRescanStorage: () -> Unit,
    onScanJunkClick: () -> Unit,
    onCategoryClick: (FileCategory) -> Unit,
    onFileClick: (VaultFile, List<VaultFile>) -> Unit,
    onFileMenuClick: (VaultFile) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val filteredFiles = remember(state.searchQuery, state.allIndexedFiles, state.sortOrder) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else {
            val base = state.allIndexedFiles.filter { it.name.lowercase().contains(q) }
            when (state.sortOrder) {
                SortOrder.NAME_ASC -> base.sortedBy { it.name.lowercase() }
                SortOrder.DATE_DESC -> base.sortedByDescending { it.lastModifiedMs }
                SortOrder.SIZE_DESC -> base.sortedByDescending { it.sizeBytes }
            }.take(60)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 186.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (showBackButton) {
                        GlassCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBackClick,
                            size = 44.dp
                        )
                    }
                    GlassSearchBar(
                        query = state.searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = "Search Files...",
                        modifier = Modifier.weight(1f),
                        trailingActions = {
                            IconButton(
                                onClick = onCycleSort,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort: ${state.sortOrder.label}",
                                    tint = VaultColors.TextIce,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onScanJunkClick,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = "Quick scan",
                                    tint = VaultColors.TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )
                    Box {
                        GlassCircleButton(
                            icon = Icons.Rounded.MoreVert,
                            contentDescription = "More options",
                            onClick = { menuExpanded = true },
                            size = 44.dp
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = Color(0xFF13182A)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Rescan Storage", color = VaultColors.TextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onRescanStorage()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Quick Junk Scan", color = VaultColors.TextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onScanJunkClick()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Sort (${state.sortOrder.label})",
                                        color = VaultColors.TextIce
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onCycleSort()
                                }
                            )
                        }
                    }
                }
            }

            if (state.searchQuery.isNotBlank()) {
                if (filteredFiles.isEmpty()) {
                    item {
                        GlassSurfaceBox(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "No files match \"${state.searchQuery}\"",
                                color = VaultColors.TextMuted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredFiles, key = { it.path }) { file ->
                        RecentFileGlassRow(
                            file = file,
                            onClick = { onFileClick(file, filteredFiles) },
                            onMoreClick = { onFileMenuClick(file) }
                        )
                    }
                }
            } else {
                // 2. Hero "Manage Storage" Card with Radial Gauge
                item {
                    ManageStorageHeroCard(stats = state.storageStats)
                }

                // 3. Storage Optimization Banner (72.dp height)
                item {
                    GlassSurfaceBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clickable(onClick = onScanJunkClick),
                        shape = RoundedCornerShape(20.dp),
                        topColor = Color(0xCC1B223B),
                        bottomColor = Color(0xE00E121E)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .glassSurface(
                                        shape = RoundedCornerShape(12.dp),
                                        topColor = VaultColors.AmberCtaMid.copy(alpha = 0.25f),
                                        bottomColor = Color(0xAA141829)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = null,
                                    tint = VaultColors.AmberCtaMid,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Optimize storage to clear temporary clutter and free space.",
                                color = VaultColors.TextIce,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .glassSurface(shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Optimize",
                                    tint = VaultColors.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Category Breakdown Cards (84.dp height, 20.dp radius)
                if (state.isScanning && state.categories.isEmpty()) {
                    items(5) {
                        GlassShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                } else {
                    val totalMeasured = state.categories.sumOf { it.totalBytes }.coerceAtLeast(1L)
                    items(state.categories, key = { it.category.name }) { summary ->
                        CategoryBreakdownCard(
                            summary = summary,
                            fraction = (summary.totalBytes.toFloat() / totalMeasured.toFloat()).coerceIn(0.03f, 1f),
                            onClick = { onCategoryClick(summary.category) }
                        )
                    }
                }
            }
        }

        // 5. Floating "Clean Junk" Liquid-Glass Pill CTA
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 100.dp)
        ) {
            CleanJunkFloatingCta(onClick = onScanJunkClick)
        }
    }
}

@Composable
private fun ManageStorageHeroCard(stats: StorageStats) {
    val animatedRatio by animateFloatAsState(
        targetValue = stats.usedFraction.coerceIn(0.02f, 0.99f),
        animationSpec = tween(durationMillis = 850),
        label = "radialGauge"
    )

    StackedGlassHeroCard(cornerRadius = 28.dp) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Smoky sapphire liquid-glass canvas + 4x4 top-right dot matrix
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VaultColors.HeroBlueMid.copy(alpha = 0.55f),
                            VaultColors.HeroBlueDark.copy(alpha = 0.78f),
                            VaultColors.HeroBlueDeep.copy(alpha = 0.96f)
                        ),
                        center = Offset(w * 0.52f, h * 0.45f),
                        radius = w * 0.85f
                    )
                )

                val startX = w - 62.dp.toPx()
                val startY = 20.dp.toPx()
                val step = 11.dp.toPx()
                for (row in 0 until 4) {
                    for (col in 0 until 4) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.16f - row * 0.02f),
                            radius = 1.6.dp.toPx(),
                            center = Offset(startX + col * step, startY + row * step)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Manage Storage",
                        color = VaultColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 170.dp Radial Storage Gauge
                Box(
                    modifier = Modifier.size(170.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 16.dp.toPx()
                        val inset = strokeWidth / 2f + 5.dp.toPx()
                        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                        val topLeft = Offset(inset, inset)

                        // Dark-glass circular ring track
                        drawArc(
                            color = Color.White.copy(alpha = 0.09f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Glowing pearlescent white/silver sweep arc
                        val sweep = 360f * animatedRatio
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF9EB4FF),
                                    Color(0xFFE5ECFF),
                                    Color(0xFFFFFFFF),
                                    Color(0xFF8AA4F8)
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // 3D glossy circular glass knob (26.dp diameter) at exact arc endpoint
                        val endAngleRad = Math.toRadians((-90f + sweep).toDouble())
                        val radius = arcSize.width / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val knobCenter = Offset(
                            x = center.x + (radius * cos(endAngleRad)).toFloat(),
                            y = center.y + (radius * sin(endAngleRad)).toFloat()
                        )
                        val knobRadius = 13.dp.toPx()

                        // Soft drop shadow behind knob
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.45f),
                            radius = knobRadius + 3.dp.toPx(),
                            center = knobCenter.copy(y = knobCenter.y + 2.dp.toPx())
                        )
                        // Pearlescent glossy body
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFFFFF),
                                    Color(0xFFD5E1FF),
                                    Color(0xFF6B85D6)
                                ),
                                center = knobCenter.copy(
                                    x = knobCenter.x - knobRadius * 0.25f,
                                    y = knobCenter.y - knobRadius * 0.25f
                                ),
                                radius = knobRadius * 1.4f
                            ),
                            radius = knobRadius,
                            center = knobCenter
                        )
                        // Bright specular rim on knob
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = knobRadius,
                            center = knobCenter,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }

                    // Center 116.dp radial sapphire glowing glass orb
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF2B418F),
                                        Color(0xFF151E3F),
                                        Color(0xFF0C1124)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.34f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = VaultColors.TextIce,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatWholeGb(stats.availableBytes),
                                color = VaultColors.TextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Storage Available",
                                color = VaultColors.TextSubtleBlue,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Bottom 2-column footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StorageFooterStat(
                        label = "Total Storage",
                        value = formatBytes(stats.totalBytes, decimals = 1),
                        dotColor = Color.White.copy(alpha = 0.35f)
                    )
                    StorageFooterStat(
                        label = "Storage Used",
                        value = formatBytes(stats.usedBytes, decimals = 1),
                        dotColor = VaultColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageFooterStat(
    label: String,
    value: String,
    dotColor: Color
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = VaultColors.TextSubtleBlue,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            color = VaultColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CategoryBreakdownCard(
    summary: CategorySummary,
    fraction: Float,
    onClick: () -> Unit
) {
    val (icon, tint) = when (summary.category) {
        FileCategory.DOCUMENTS -> Icons.Rounded.Description to VaultColors.AccentBlue
        FileCategory.PHOTOS -> Icons.Rounded.PhotoLibrary to VaultColors.AccentViolet
        FileCategory.VIDEOS -> Icons.Rounded.Movie to VaultColors.AccentCoral
        FileCategory.AUDIO -> Icons.Rounded.MusicNote to VaultColors.AccentCyan
        FileCategory.APKS_OTHER -> Icons.Rounded.Android to VaultColors.AccentEmerald
    }
    val animatedFill by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 600),
        label = "catProgress"
    )

    GlassSurfaceBox(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .glassSurface(
                        shape = RoundedCornerShape(14.dp),
                        topColor = tint.copy(alpha = 0.22f),
                        bottomColor = Color(0xCC121625),
                        rimBright = tint.copy(alpha = 0.35f),
                        rimDim = Color.White.copy(alpha = 0.05f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = summary.category.label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summary.category.label,
                        color = VaultColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${formatCount(summary.fileCount)} files",
                        color = VaultColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = formatBytes(summary.totalBytes),
                    color = VaultColors.TextIce,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFill)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFB7CCFF),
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

@Composable
private fun CleanJunkFloatingCta(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(56.dp)
            .shadow(
                elevation = 24.dp,
                shape = CircleShape,
                ambientColor = VaultColors.AmberCtaMid.copy(alpha = 0.65f),
                spotColor = VaultColors.AmberCtaMid.copy(alpha = 0.75f)
            )
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        VaultColors.AmberCtaStart.copy(alpha = 0.94f),
                        VaultColors.AmberCtaMid.copy(alpha = 0.96f),
                        VaultColors.AmberCtaEnd.copy(alpha = 0.94f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.50f),
                        Color(0x33FF9B6A)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(start = 22.dp, end = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                tint = VaultColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Clean Junk",
                color = VaultColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Scan and clean",
                    tint = VaultColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
