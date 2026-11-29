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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.launched
import androidx.compose.runtime.mutableStateListOf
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
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.domain.VirtualInstanceRecord
import com.multiclone.app.ui.components.AppIcon
import com.multiclone.app.ui.theme.GlyphAccent
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator
import com.multiclone.app.ui.theme.MaterialTheme
import com.multiclone.app.ui.theme.NothingElevation
import com.multiclone.app.ui.theme.NothingShapes
import com.multiclone.app.virtualization.VirtualSandboxEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ClonesScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val registry = remember { InstanceRegistryStore(context) }
    val engine = remember { VirtualSandboxEngine(context, registry) }

    val clones by remember { mutableStateListOf<VirtualInstanceRecord>() }
    val isLoading by remember { mutableStateOf(false) }
    val lastAction by remember { mutableStateOf<String?>(null) }
    val errorMessage by remember { mutableStateOf<String?>(null) }

    launched(key1 = Unit, block = {
        loadClones()
    })

    fun loadClones() {
        isLoading = true
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { registry.loadAll() }
                clones.clear()
                clones.addAll(result)
            } catch (e: Exception) {
                errorMessage = "Failed to load clones: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun launchClone(record: VirtualInstanceRecord) {
        lifecycleScope.launch {
            // We need to find the app info first - for now just show message
            lastAction = "Launching ${record.customLabel}..."
            // In real implementation, we'd need the app info
        }
    }

    fun deleteClone(record: VirtualInstanceRecord) {
        lifecycleScope.launch {
            val success = withContext(Dispatchers.IO) { registry.deleteInstance(record) }
            if (success) {
                lastAction = "Deleted: ${record.customLabel}"
                loadClones()
            } else {
                errorMessage = "Failed to delete clone"
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.filled.Build,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "My Clones",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (clones.isNotEmpty()) {
                            Badge(text = "${clones.size}")
                        }
                    }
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
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = androidx.compose.material.icons.filled.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )

            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading) {
                    LoadingState()
                } else if (errorMessage != null) {
                    ErrorState(message = errorMessage!!, onRetry = loadClones)
                } else if (clones.isEmpty()) {
                    EmptyState()
                } else {
                    CloneList(
                        clones = clones,
                        onLaunch = ::launchClone,
                        onDelete = ::deleteClone
                    )
                }
            }

            if (lastAction != null) {
                ActionToast(message = lastAction!!, onDismiss = { lastAction = null })
            }

            if (errorMessage != null) {
                ErrorToast(message = errorMessage!!, onDismiss = { errorMessage = null })
            }
        }
    }
}

@Composable
fun CloneList(
    clones: List<VirtualInstanceRecord>,
    onLaunch: (VirtualInstanceRecord) -> Unit,
    onDelete: (VirtualInstanceRecord) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(clones) { record ->
            CloneItem(
                record = record,
                onLaunch = { onLaunch(record) },
                onDelete = { onDelete(record) }
            )
        }
    }
}

@Composable
fun CloneItem(
    record: VirtualInstanceRecord,
    onLaunch: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    IosCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevationLevel = 1
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clone Icon / Slot indicator
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${record.slotIndex + 1}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onTertiaryContainer
                    )
                }
            }

            // Clone Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = record.customLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )

                Text(
                    text = "Package: ${record.targetPackageName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )

                Text(
                    text = "Created: ${formatDate(record.createdAtEpochMs)} • Status: ${record.lastLaunchStatus}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.7f)
                )

                // Data path
                Text(
                    text = record.dataRootPath,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
            }

            // Actions
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onLaunch,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.PlayArrow,
                        contentDescription = "Launch clone",
                        tint = colors.tertiary
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.Delete,
                        contentDescription = "Delete clone",
                        tint = colors.error
                    )
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .background(colors.tertiary, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onTertiary
        )
    }
}

@Composable
fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.tertiary,
                strokeWidth = 3.dp
            )
            Text(
                text = "Loading clones...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.filled.Build,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                )
            }
            Text(
                text = "No Clones Yet",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Text(
                text = "Create your first app clone from the Home screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.filled.Info,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = "Error",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
fun ActionToast(message: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .align(Alignment.BottomCenter),
        contentAlignment = Alignment.BottomCenter
    ) {
        androidx.compose.material3.Snackbar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            action = { Text("Dismiss", onClick = onDismiss) },
            dismissAction = { onDismiss() },
            backgroundColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            actionColor = MaterialTheme.colorScheme.tertiary
        ) {
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ErrorToast(message: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .align(Alignment.TopCenter),
        contentAlignment = Alignment.TopCenter
    ) {
        androidx.compose.material3.Snackbar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            action = { Text("Dismiss", onClick = onDismiss) },
            dismissAction = { onDismiss() },
            backgroundColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            actionColor = MaterialTheme.colorScheme.error
        ) {
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        .format(java.util.Date(timestamp))
}