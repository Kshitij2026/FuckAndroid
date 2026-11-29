package com.multiclone.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PorterDuffColorFilter
import androidx.compose.ui.graphics.PorterDuff
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multiclone.app.ui.theme.GlyphAccent
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator
import com.multiclone.app.ui.theme.MaterialTheme
import com.multiclone.app.ui.theme.NothingElevation
import com.multiclone.app.ui.theme.NothingShapes

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit
) {
    val darkThemeEnabled by remember { mutableStateOf(false) }
    val hapticsEnabled by remember { mutableStateOf(true) }
    val autoScanEnabled by remember { mutableStateOf(false) }
    val maxClonesPerApp by remember { mutableStateOf(5) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = androidx.compose.material.icons.filled.ArrowForwardIos,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )

            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Appearance Section
                SettingsSection(title = "Appearance") {
                    SettingsRow(
                        title = "Dark Mode",
                        subtitle = "Use system dark theme",
                        trailing = {
                            Switch(
                                checked = darkThemeEnabled,
                                onCheckedChange = { darkThemeEnabled = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.tertiary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    )
                    IosSeparator()
                    SettingsRow(
                        title = "Haptic Feedback",
                        subtitle = "iOS-style haptics on interactions",
                        trailing = {
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = { hapticsEnabled = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.tertiary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    )
                }

                // Cloning Section
                SettingsSection(title = "Cloning") {
                    SettingsRow(
                        title = "Auto-scan on Launch",
                        subtitle = "Automatically refresh app list",
                        trailing = {
                            Switch(
                                checked = autoScanEnabled,
                                onCheckedChange = { autoScanEnabled = it },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.tertiary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    )
                    IosSeparator()
                    SettingsRow(
                        title = "Max Clones Per App",
                        subtitle = "Maximum virtual instances per application",
                        trailing = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$maxClonesPerApp",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = { if (maxClonesPerApp > 1) maxClonesPerApp-- }
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.filled.ContentCopy,
                                        contentDescription = "Decrease",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { if (maxClonesPerApp < 10) maxClonesPerApp++ }
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.filled.Add,
                                        contentDescription = "Increase",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    )
                }

                // Advanced Section
                SettingsSection(title = "Advanced") {
                    SettingsRow(
                        title = "Compatibility Mode",
                        subtitle = "Enable workarounds for complex apps",
                        trailing = {
                            Checkbox(
                                checked = false,
                                onCheckedChange = { },
                                colors = androidx.compose.material3.CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.tertiary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                )
                            )
                        }
                    )
                    IosSeparator()
                    SettingsRow(
                        title = "Debug Logging",
                        subtitle = "Verbose logs for troubleshooting",
                        trailing = {
                            Checkbox(
                                checked = false,
                                onCheckedChange = { },
                                colors = androidx.compose.material3.CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.tertiary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                )
                            )
                        }
                    )
                    IosSeparator()
                    SettingsRow(
                        title = "Clear All Data",
                        subtitle = "Remove all clones and reset app",
                        titleColor = MaterialTheme.colorScheme.error,
                        trailing = {
                            Button(
                                onClick = { /* Show confirmation dialog */ },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            ) {
                                Text("Reset")
                            }
                        }
                    )
                }

                // About Section
                SettingsSection(title = "About") {
                    SettingsRow(
                        title = "Version",
                        subtitle = "1.0.0 (Build 2)",
                        trailing = {
                            Text(
                                text = "1.0.0",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                    IosSeparator()
                    SettingsRow(
                        title = "Nothing OS Integration",
                        subtitle = "Optimized for Nothing Phone (3a)",
                        trailing = {
                            GlyphAccent(size = 12.dp)
                        }
                    )
                    IosSeparator()
                    SettingsRow(
                        title = "Open Source",
                        subtitle = "View on GitHub",
                        trailing = {
                            Icon(
                                imageVector = androidx.compose.material.icons.filled.ArrowForwardIos,
                                contentDescription = "GitHub",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
        )

        IosCard(elevationLevel = 1) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String? = null,
    titleColor: androidx.compose.ui.graphics.Color? = null,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor ?: MaterialTheme.colorScheme.onSurface
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing()
    }
}