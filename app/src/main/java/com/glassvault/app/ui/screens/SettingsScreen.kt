package com.glassvault.app.ui.screens

import android.os.Build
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.liquidGlassPress
import com.glassvault.app.ui.theme.staggeredGlassReveal

@Composable
fun SettingsScreen(
    state: VaultUiState,
    onOpenPermissionSettings: () -> Unit,
    onToggleShowHidden: (Boolean) -> Unit,
    onToggleEnhancedBlur: (Boolean) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Settings",
                color = VaultColors.TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            )
        }

        // Storage Permission Card
        item {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 0)
                    .liquidGlassPress(scaleDown = 0.97f, shape = RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenPermissionSettings),
                shape = RoundedCornerShape(24.dp),
                topColor = VaultColors.CardWhite,
                bottomColor = VaultColors.CardWhite,
                rimBright = Color.White,
                rimDim = VaultColors.CardHairline,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val permColor = if (state.hasPermission) VaultColors.AccentEmerald else VaultColors.CatDocuments
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(permColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Storage Permission",
                            color = VaultColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (state.hasPermission) {
                                "All local device files accessible • Tap to manage"
                            } else {
                                "Missing permission • Tap to grant access"
                            },
                            color = VaultColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(permColor.copy(alpha = 0.14f))
                            .border(1.dp, permColor.copy(alpha = 0.30f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (state.hasPermission) "Granted" else "Missing",
                            color = permColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Toggle Cards with hairline #EFEFF4 dividers
        item {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 1),
                shape = RoundedCornerShape(24.dp),
                topColor = VaultColors.CardWhite,
                bottomColor = VaultColors.CardWhite,
                rimBright = Color.White,
                rimDim = VaultColors.CardHairline,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Visibility,
                        iconBg = VaultColors.CatPhotos,
                        title = "Show Hidden Files",
                        subtitle = "Include dotfiles and hidden directories in scans",
                        checked = state.settings.showHiddenFiles,
                        enabled = true,
                        onCheckedChange = onToggleShowHidden
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = VaultColors.DividerHairline,
                        modifier = Modifier.padding(start = 70.dp, end = 18.dp)
                    )
                    SettingsToggleRow(
                        icon = Icons.Rounded.BlurOn,
                        iconBg = VaultColors.CatVideos,
                        title = "Enhanced Glass Blur",
                        subtitle = if (supportsRenderEffect) {
                            "Hardware RenderEffect diffusion on Android 12+"
                        } else {
                            "Uses crisp light frosted fallback on Android < 12"
                        },
                        checked = state.settings.enhancedGlassBlur && supportsRenderEffect,
                        enabled = supportsRenderEffect,
                        onCheckedChange = onToggleEnhancedBlur
                    )
                }
            }
        }

        // Compact App Info Card
        item {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 2),
                shape = RoundedCornerShape(24.dp),
                topColor = VaultColors.CardWhite,
                bottomColor = VaultColors.CardWhite,
                rimBright = Color.White,
                rimDim = VaultColors.CardHairline,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VaultColors.CatAudio),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "GlassVault v1.0",
                                color = VaultColors.TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "100% Local-Only • Zero Telemetry or Cloud Sync",
                                color = VaultColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = VaultColors.DividerHairline)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                uriHandler.openUri("https://github.com/Tarunbuilds0151")
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Developed by Tarun Kumar",
                                color = VaultColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "https://github.com/Tarunbuilds0151",
                                color = VaultColors.CatPhotos,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open GitHub",
                            tint = VaultColors.IconSilver,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = VaultColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = VaultColors.TextMuted,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = VaultColors.CatPhotos,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFDDE0E9),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
