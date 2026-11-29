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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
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
import com.multiclone.app.androidintegration.InstalledAppScanner
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.domain.CompatibilityTier
import com.multiclone.app.domain.InstalledAppInfo
import com.multiclone.app.domain.VirtualInstanceRecord
import com.multiclone.app.ui.components.AppIcon
import com.multiclone.app.ui.components.AppListItem
import com.multiclone.app.ui.theme.GlyphAccent
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator
import com.multiclone.app.ui.theme.MaterialTheme
import com.multiclone.app.ui.theme.NothingTheme
import com.multiclone.app.virtualization.VirtualSandboxEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    onNavigateToClones: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val scanner = remember { InstalledAppScanner(context) }
    val registry = remember { InstanceRegistryStore(context) }
    val engine = remember { VirtualSandboxEngine(context, registry) }

    val apps by remember { mutableStateListOf<InstalledAppInfo>() }
    val clones by remember { mutableStateListOf<VirtualInstanceRecord>() }
    val isLoading by remember { mutableStateOf(false) }
    val selectedApp by remember { mutableStateOf<InstalledAppInfo?>(null) }
    val errorMessage by remember { mutableStateOf<String?>(null) }
    val lastAction by remember { mutableStateOf<String?>(null) }

    // Load apps on first composition
    launched(key1 = Unit, block = {
        loadApps()
        loadClones()
    })

    fun loadApps() {
        isLoading = true
        errorMessage = null
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { scanner.scanLaunchableApps() }
                apps.clear()
                apps.addAll(result)
            } catch (e: Exception) {
                errorMessage = "Failed to scan apps: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadClones() {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { registry.loadAll() }
            clones.clear()
            clones.addAll(result)
        }
    }

    fun createClone(app: InstalledAppInfo) {
        val nextSlot = clones
            .filter { it.targetPackageName == app.packageName }
            .maxByOrNull { it.slotIndex }?.slotIndex?.plus(1) ?: 0

        if (nextSlot > 4) {
            errorMessage = "Maximum 5 clones per app reached"
            return
        }

        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                engine.createVirtualInstance(
                    app = app,
                    customLabel = "${app.label} Clone ${nextSlot + 1}",
                    slotIndex = nextSlot
                )
            }
            result.onSuccess { record ->
                lastAction = "Created: ${record.customLabel}"
                loadClones()
            }.onFailure { err ->
                errorMessage = "Failed to create clone: ${err.message}"
            }
        }
    }

    fun launchClone(record: VirtualInstanceRecord) {
        val app = apps.firstOrNull { it.packageName == record.targetPackageName }
        if (app == null) {
            errorMessage = "Target app not found"
            return
        }
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { engine.launchInStubProcess(app, record) }
            result.onSuccess { msg ->
                lastAction = msg
            }.onFailure { err ->
                errorMessage = "Launch failed: ${err.message}"
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MultiClone",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        GlyphAccent(size = 10.dp)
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
                    IconButton(onClick = onNavigateToClones) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .padding(end = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.filled.Build,
                                contentDescription = "My Clones",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                            if (clones.isNotEmpty()) {
                                GlyphAccent(
                                    size = 6.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = -4.dp)
                                )
                            }
                        }
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )

            // Content
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading) {
                    LoadingState()
                } else if (errorMessage != null) {
                    ErrorState(message = errorMessage!!, onRetry = loadApps)
                } else if (apps.isEmpty()) {
                    EmptyState(onScan = loadApps)
                } else {
                    AppList(
                        apps = apps,
                        clones = clones,
                        onCreateClone = ::createClone,
                        onLaunchClone = ::launchClone,
                        onAppClick = { app -> selectedApp = app }
                    )
                }

                // Floating Action Button
                FabButton(onClick = loadApps)
            }

            // Toast-like feedback
            if (lastAction != null) {
                ActionToast(message = lastAction!!, onDismiss = { lastAction = null })
            }

            // Error toast
            if (errorMessage != null) {
                ErrorToast(message = errorMessage!!, onDismiss = { errorMessage = null })
            }
        }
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
                text = "Scanning installed apps...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyState(onScan: () -> Unit) {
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
                    imageVector = androidx.compose.material.icons.filled.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                )
            }
            Text(
                text = "No Apps Found",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Text(
                text = "Pull to refresh or tap the button below to scan for installed applications.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Button(
                onClick = onScan,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            ) {
                Text("Scan Apps")
            }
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
                text = "Something went wrong",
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
fun AppList(
    apps: List<InstalledAppInfo>,
    clones: List<VirtualInstanceRecord>,
    onCreateClone: (InstalledAppInfo) -> Unit,
    onLaunchClone: (VirtualInstanceRecord) -> Unit,
    onAppClick: (InstalledAppInfo) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 100.dp), // Space for FAB
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(apps) { app ->
            val appClones = clones.filter { it.targetPackageName == app.packageName }
            AppListItem(
                app = app,
                cloneCount = appClones.size,
                onClick = { onAppClick(app) },
                onCloneClick = { onCreateClone(app) },
                onLongClick = {
                    // Show app details dialog
                }
            )
        }
    }
}

@Composable
fun FabButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        androidx.compose.material3.FloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            shape = RoundedCornerShape(28.dp),
            elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                defaultElevation = 8.dp,
                pressedElevation = 12.dp,
                focusedElevation = 12.dp,
                hoveredElevation = 12.dp,
                disabledElevation = 0.dp
            )
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.filled.Refresh,
                contentDescription = "Refresh apps",
                modifier = Modifier.size(24.dp)
            )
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