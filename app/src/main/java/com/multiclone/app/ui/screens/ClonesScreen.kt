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
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.domain.VirtualInstanceRecord
import com.multiclone.app.ui.components.AppIcon
import com.multiclone.app.ui.components.LoadingState
import com.multiclone.app.ui.components.EmptyState
import com.multiclone.app.ui.components.ErrorState
import com.multiclone.app.ui.components.ActionToast
import com.multiclone.app.ui.components.ErrorToast
import com.multiclone.app.ui.components.Badge
import com.multiclone.app.ui.theme.GlyphAccent
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator
import com.multiclone.app.virtualization.VirtualSandboxEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClonesScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val registry = remember { InstanceRegistryStore(context) }
    val engine = remember { VirtualSandboxEngine(context, registry) }
    val scanner = remember { com.multiclone.app.androidintegration.InstalledAppScanner(context) }

    val clones = remember { mutableStateListOf<VirtualInstanceRecord>() }
    val apps = remember { mutableStateListOf<com.multiclone.app.domain.InstalledAppInfo>() }
    var isLoading by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadClones() {
        isLoading = true
        scope.launch {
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

    fun loadApps() {
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) { scanner.scanLaunchableApps() }
                apps.clear()
                apps.addAll(result)
            } catch (e: Exception) {
                // Silently ignore - we just won't have app info for launching
            }
        }
    }

    fun launchClone(record: VirtualInstanceRecord) {
        val app = apps.firstOrNull { it.packageName == record.targetPackageName }
        if (app == null) {
            // Try to load apps first
            loadApps()
            errorMessage = "App info not loaded yet, please try again in a moment"
            return
        }
        scope.launch {
            lastAction = "Launching ${record.customLabel}..."
            val result = withContext(Dispatchers.IO) { engine.launchInStubProcess(app, record) }
            result.onSuccess { msg ->
                lastAction = msg
            }.onFailure { err ->
                errorMessage = "Launch failed: ${err.message}"
            }
        }
    }

    fun deleteClone(record: VirtualInstanceRecord) {
        scope.launch {
            val success = withContext(Dispatchers.IO) { registry.deleteInstance(record) }
            if (success) {
                lastAction = "Deleted: ${record.customLabel}"
                loadClones()
            } else {
                errorMessage = "Failed to delete clone"
            }
        }
    }

    // Load clones and apps on first composition
    LaunchedEffect(Unit) {
        loadClones()
        loadApps()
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
                            imageVector = Icons.Filled.Build,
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
                            imageVector = Icons.Filled.ArrowForwardIos,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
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
                    LoadingState("Loading clones...")
                } else if (errorMessage != null) {
                    ErrorState(message = errorMessage!!, onRetry = { loadClones() })
                } else if (clones.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.Build,
                        title = "No Clones Yet",
                        message = "Create your first app clone from the Home screen.",
                        onAction = {},
                        actionLabel = ""
                    )
                } else {
                    CloneList(
                        clones = clones,
                        onLaunch = { record -> launchClone(record) },
                        onDelete = { record -> deleteClone(record) }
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
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Package: ${record.targetPackageName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                    overflow = TextOverflow.Ellipsis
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
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Launch clone",
                        tint = colors.tertiary
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete clone",
                        tint = colors.error
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        .format(java.util.Date(timestamp))
}