package com.glassvault.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.glassvault.app.model.JunkScanResult
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.theme.AmbientCanvasBackground
import com.glassvault.app.ui.theme.FileIconTile
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.glassSurface
import com.glassvault.app.ui.theme.liquidGlassPress
import com.glassvault.app.ui.theme.rubberBandOffset
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatCount
import com.glassvault.app.util.formatFullDate
import kotlinx.coroutines.launch

@Composable
fun PermissionGateScreen(
    isApi30Plus: Boolean,
    onGrantClick: () -> Unit,
    onRecheckClick: () -> Unit
) {
    AmbientCanvasBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 0),
                shape = RoundedCornerShape(28.dp),
                topColor = Color(0xD81B2340),
                bottomColor = Color(0xEE0D101B)
            ) {
                Column(
                    modifier = Modifier.padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .glassSurface(
                                shape = CircleShape,
                                topColor = VaultColors.HeroBlueMid.copy(alpha = 0.55f),
                                bottomColor = VaultColors.HeroBlueDeep
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = "Storage permission",
                            tint = VaultColors.TextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Unlock Local Storage",
                        color = VaultColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isApi30Plus) {
                            "GlassVault needs All Files Access to index real folders, inspect storage usage, and safely clean residual clutter entirely offline."
                        } else {
                            "GlassVault needs storage access to browse folders, preview photos, and manage files directly on your device."
                        },
                        color = VaultColors.TextIce,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .liquidGlassPress(scaleDown = 0.96f, shape = CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        VaultColors.AmberCtaStart,
                                        VaultColors.AmberCtaMid,
                                        VaultColors.AmberCtaEnd
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.45f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                ),
                                CircleShape
                            )
                            .clickable(onClick = onGrantClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isApi30Plus) "Allow All Files Access" else "Grant Storage Access",
                            color = VaultColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onRecheckClick) {
                        Text(
                            text = "I've already granted permission",
                            color = VaultColors.TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassInteractiveSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.(dismissSheet: () -> Unit) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val enterScale = remember { Animatable(if (reducedMotion) 1f else 0.93f) }
    val backdropAlpha = remember { Animatable(0f) }
    val sheetOffsetY = remember { Animatable(if (reducedMotion) 0f else 420f) }
    var rawDragY by remember { mutableFloatStateOf(0f) }
    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch { backdropAlpha.animateTo(1f, tween(220)) }
        launch {
            if (reducedMotion) {
                enterScale.snapTo(1f)
                sheetOffsetY.snapTo(0f)
            } else {
                launch { enterScale.animateTo(1f, MotionTokens.SpringFluid) }
                launch { sheetOffsetY.animateTo(0f, MotionTokens.SpringFluid) }
            }
        }
    }

    fun dismissFast() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            launch { backdropAlpha.animateTo(0f, tween(160)) }
            launch {
                if (reducedMotion) {
                    sheetOffsetY.snapTo(0f)
                } else {
                    launch { enterScale.animateTo(0.95f, tween(160)) }
                    launch { sheetOffsetY.animateTo(480f, tween(160)) }
                }
            }
        }.invokeOnCompletion { onDismiss() }
    }

    val nestedConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && rawDragY > 0f && available.y < 0f) {
                    val consumedY = maxOf(available.y, -rawDragY)
                    rawDragY = (rawDragY + consumedY).coerceAtLeast(0f)
                    scope.launch { sheetOffsetY.snapTo(rawDragY) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    rawDragY = (rawDragY + available.y).coerceAtLeast(0f)
                    scope.launch { sheetOffsetY.snapTo(rawDragY) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (rawDragY > 0f) {
                    val projected = rawDragY + (available.y / 1000f) * 0.992f / (1f - 0.992f)
                    if (projected > 220f || available.y > 850f || rawDragY > 170f) {
                        dismissFast()
                    } else {
                        rawDragY = 0f
                        sheetOffsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = if (reducedMotion) snap() else MotionTokens.SpringBouncy,
                            initialVelocity = available.y
                        )
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Dialog(
        onDismissRequest = ::dismissFast,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler { dismissFast() }

        val dragProgress = (sheetOffsetY.value / 500f).coerceIn(0f, 1f)
        val dimAlpha = (0.64f * backdropAlpha.value * (1f - dragProgress * 0.7f)).coerceIn(0f, 0.7f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::dismissFast
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = enterScale.value
                        scaleX = s
                        scaleY = s
                        translationY = sheetOffsetY.value
                        alpha = backdropAlpha.value
                    }
                    .nestedScroll(nestedConnection)
                    .pointerInput(Unit) {
                        val tracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = {
                                rawDragY = sheetOffsetY.value
                                tracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                tracker.addPosition(change.uptimeMillis, change.position)
                                rawDragY += dragAmount
                                val mapped = if (rawDragY < 0f) {
                                    rubberBandOffset(rawDragY, dimension = 140f)
                                } else {
                                    rawDragY
                                }
                                scope.launch { sheetOffsetY.snapTo(mapped) }
                            },
                            onDragCancel = {
                                rawDragY = 0f
                                scope.launch {
                                    sheetOffsetY.animateTo(
                                        0f,
                                        if (reducedMotion) snap() else MotionTokens.SpringBouncy
                                    )
                                }
                            },
                            onDragEnd = {
                                val velY = tracker.calculateVelocity().y
                                val projected = rawDragY + (velY / 1000f) * 0.992f / (1f - 0.992f)
                                if (rawDragY > 170f || (rawDragY > 40f && (projected > 220f || velY > 850f))) {
                                    dismissFast()
                                } else {
                                    rawDragY = 0f
                                    scope.launch {
                                        sheetOffsetY.animateTo(
                                            targetValue = 0f,
                                            animationSpec = if (reducedMotion) snap() else MotionTokens.SpringBouncy,
                                            initialVelocity = velY
                                        )
                                    }
                                }
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                topColor = Color(0xF0151A2D),
                bottomColor = Color(0xFA0C0F1A),
                rimBright = Color.White.copy(alpha = 0.28f),
                rimDim = Color.White.copy(alpha = 0.04f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 4.dp, bottom = 14.dp)
                            .size(width = 42.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                    content(::dismissFast)
                }
            }
        }
    }
}

@Composable
private fun AnimatedGlassDialog(
    onDismiss: () -> Unit,
    content: @Composable (dismissDialog: () -> Unit) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(if (reducedMotion) 1f else 0.93f) }
    val alpha = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, tween(200)) }
        launch {
            if (reducedMotion) scale.snapTo(1f) else scale.animateTo(1f, MotionTokens.SpringFluid)
        }
    }

    fun dismissSmooth() {
        if (closing) return
        closing = true
        scope.launch {
            launch { alpha.animateTo(0f, tween(160)) }
            if (!reducedMotion) {
                launch { scale.animateTo(0.95f, tween(160)) }
            }
        }.invokeOnCompletion { onDismiss() }
    }

    Dialog(
        onDismissRequest = ::dismissSmooth,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { dismissSmooth() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f * alpha.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::dismissSmooth
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(24.dp),
                topColor = Color(0xEC1B2238),
                bottomColor = Color(0xF50E121D)
            ) {
                content(::dismissSmooth)
            }
        }
    }
}

@Composable
fun FileActionsSheet(
    file: VaultFile,
    onDismiss: () -> Unit,
    onOpenWith: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDetails: () -> Unit,
    onDelete: () -> Unit
) {
    GlassInteractiveSheet(onDismiss = onDismiss) { dismissSheet ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            FileIconTile(file = file, size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    color = VaultColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (file.isDirectory) "${file.childCount} items" else formatBytes(file.sizeBytes),
                    color = VaultColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(Modifier.height(8.dp))

        SheetActionItem(
            icon = if (file.isDirectory) Icons.Rounded.FolderOpen else Icons.AutoMirrored.Rounded.OpenInNew,
            label = if (file.isDirectory) "Open Folder" else "Open With",
            onClick = {
                dismissSheet()
                onOpenWith()
            }
        )
        if (!file.isDirectory) {
            SheetActionItem(
                icon = Icons.Rounded.Share,
                label = "Share",
                onClick = {
                    dismissSheet()
                    onShare()
                }
            )
        }
        SheetActionItem(
            icon = Icons.Rounded.DriveFileRenameOutline,
            label = "Rename",
            onClick = {
                dismissSheet()
                onRename()
            }
        )
        SheetActionItem(
            icon = Icons.Rounded.Info,
            label = "Details",
            onClick = {
                dismissSheet()
                onDetails()
            }
        )
        SheetActionItem(
            icon = Icons.Rounded.DeleteOutline,
            label = "Delete",
            tint = VaultColors.AccentCoral,
            onClick = {
                dismissSheet()
                onDelete()
            }
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    label: String,
    tint: Color = VaultColors.TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassPress(scaleDown = 0.97f, haptic = true, shape = RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CreateFolderDialog(
    parentPath: String,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    GlassInputDialog(
        title = "New Folder",
        subtitle = "Create in ${parentPath.substringAfterLast('/').ifEmpty { "Internal Storage" }}",
        value = name,
        onValueChange = { name = it },
        placeholder = "Folder name",
        confirmLabel = "Create",
        onDismiss = onDismiss,
        onConfirm = { if (name.isNotBlank()) onCreate(name) }
    )
}

@Composable
fun RenameFileDialog(
    file: VaultFile,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit
) {
    var name by remember(file.path) { mutableStateOf(file.name) }
    GlassInputDialog(
        title = "Rename",
        subtitle = if (file.isDirectory) "Enter a new folder name" else "Enter a new file name",
        value = name,
        onValueChange = { name = it },
        placeholder = "Name",
        confirmLabel = "Save",
        onDismiss = onDismiss,
        onConfirm = { if (name.isNotBlank()) onRename(name) }
    )
}

@Composable
private fun GlassInputDialog(
    title: String,
    subtitle: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AnimatedGlassDialog(onDismiss = onDismiss) { dismissDialog ->
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = title,
                color = VaultColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = VaultColors.TextMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                placeholder = { Text(placeholder, color = VaultColors.TextMuted) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = VaultColors.TextPrimary,
                    unfocusedTextColor = VaultColors.TextPrimary,
                    focusedBorderColor = VaultColors.AccentBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.20f),
                    cursorColor = VaultColors.AccentBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = dismissDialog) {
                    Text("Cancel", color = VaultColors.TextMuted)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .liquidGlassPress(scaleDown = 0.94f, shape = CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(VaultColors.HeroBlueMid, VaultColors.HeroBlueDark)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                        .clickable {
                            onConfirm()
                            dismissDialog()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = confirmLabel,
                        color = VaultColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmDialog(
    file: VaultFile,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AnimatedGlassDialog(onDismiss = onDismiss) { dismissDialog ->
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = "Delete ${if (file.isDirectory) "Folder" else "File"}?",
                color = VaultColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "\"${file.name}\" will be permanently removed from your device storage.",
                color = VaultColors.TextIce,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = dismissDialog) {
                    Text("Cancel", color = VaultColors.TextMuted)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .liquidGlassPress(scaleDown = 0.94f, shape = CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(VaultColors.AmberCtaStart, VaultColors.AmberCtaMid)
                            )
                        )
                        .clickable {
                            onConfirm()
                            dismissDialog()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Delete",
                        color = VaultColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun FileDetailsDialog(
    file: VaultFile,
    dimensions: Pair<Int, Int>? = null,
    onDismiss: () -> Unit
) {
    AnimatedGlassDialog(onDismiss = onDismiss) { dismissDialog ->
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FileIconTile(file = file, size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = file.name,
                    color = VaultColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(Modifier.height(12.dp))
            DetailRow("Type", if (file.isDirectory) "Folder" else file.mimeType)
            DetailRow(
                "Size",
                if (file.isDirectory) "${file.childCount} items" else "${formatBytes(file.sizeBytes)} (${formatCount(file.sizeBytes.toInt().coerceAtLeast(0))} B)"
            )
            if (dimensions != null) {
                DetailRow("Resolution", "${dimensions.first} × ${dimensions.second}")
            }
            DetailRow("Modified", formatFullDate(file.lastModifiedMs))
            DetailRow("Location", file.path)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = dismissDialog) {
                    Text("Close", color = VaultColors.AccentBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(text = label, color = VaultColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(text = value, color = VaultColors.TextPrimary, fontSize = 13.sp)
    }
}

@Composable
fun JunkCleanSheet(
    isScanning: Boolean,
    result: JunkScanResult?,
    onDismiss: () -> Unit,
    onConfirmClean: () -> Unit
) {
    GlassInteractiveSheet(onDismiss = onDismiss) { dismissSheet ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .glassSurface(
                        shape = RoundedCornerShape(14.dp),
                        topColor = VaultColors.AmberCtaMid.copy(alpha = 0.35f),
                        bottomColor = VaultColors.AmberCtaEnd.copy(alpha = 0.45f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CleaningServices,
                    contentDescription = null,
                    tint = VaultColors.TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isScanning) "Scanning Junk..." else "Ready to Clean",
                    color = VaultColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isScanning) {
                        "Checking app cache, empty folders, .tmp, .log & 0-byte files"
                    } else {
                        "${formatCount(result?.totalCount ?: 0)} reclaimable items • ${formatBytes(result?.totalBytes ?: 0L)}"
                    },
                    color = VaultColors.TextMuted,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = VaultColors.AmberCtaMid)
            }
        } else if (result == null || result.totalCount == 0) {
            GlassSurfaceBox(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = VaultColors.AccentEmerald,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Your storage is clean! No residual cache, empty directories, or temp files found.",
                        color = VaultColors.TextIce,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(result.items.take(40), key = { it.path }) { item ->
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    color = VaultColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.reason,
                                    color = VaultColors.TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = formatBytes(item.sizeBytes),
                                color = VaultColors.TextIce,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                if (result.emptyDirs.isNotEmpty()) {
                    item {
                        GlassSurfaceBox(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${result.emptyDirs.size} empty directories",
                                    color = VaultColors.TextIce,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Safe remove",
                                    color = VaultColors.TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .liquidGlassPress(scaleDown = 0.96f, shape = CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                VaultColors.AmberCtaStart,
                                VaultColors.AmberCtaMid,
                                VaultColors.AmberCtaEnd
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .clickable {
                        onConfirmClean()
                        dismissSheet()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Clean ${formatBytes(result.totalBytes)} Now",
                    color = VaultColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
