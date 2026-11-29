package com.multiclone.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multiclone.app.androidintegration.InstalledAppScanner
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.domain.CompatibilityTier
import com.multiclone.app.domain.InstalledAppInfo
import com.multiclone.app.domain.VirtualInstanceRecord
import com.multiclone.app.ui.components.AppIcon
import com.multiclone.app.ui.components.AppListItem
import com.multiclone.app.ui.components.ActionToast
import com.multiclone.app.ui.components.EmptyState
import com.multiclone.app.ui.components.ErrorState
import com.multiclone.app.ui.components.ErrorToast
import com.multiclone.app.ui.components.FabButton
import com.multiclone.app.ui.components.LoadingState
import com.multiclone.app.ui.theme.GlyphAccent
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator
import com.multiclone.app.virtualization.VirtualSandboxEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToClones: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val scanner = remember { InstalledAppScanner(context) }
    val registry = remember { InstanceRegistryStore(context) }
    val engine = remember { VirtualSandboxEngine(context, registry) }

    val apps = remember { mutableStateListOf<InstalledAppInfo>() }
    val clones = remember { mutableStateListOf<VirtualInstanceRecord>() }
    var isLoading by remember { mutableStateOf(false) }
    var selectedApp by remember { mutableStateOf<InstalledAppInfo?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastAction by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    fun loadApps() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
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
        coroutineScope.launch {
            val result = withContext(Dispatchers.IO) { registry.loadAll() }
            clones.clear()
            clones.addAll(result)
        }
    }

    // Load apps on first composition
    LaunchedEffect(Unit) {
        loadApps()
        loadClones()
    }

    fun createClone(app: InstalledAppInfo) {
        val nextSlot = clones
            .filter { it.targetPackageName == app.packageName }
            .maxByOrNull { it.slotIndex }?.slotIndex?.plus(1) ?: 0

        if (nextSlot > 4) {
            errorMessage = "Maximum 5 clones per app reached"
            return
        }

        coroutineScope.launch {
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
        coroutineScope.launch {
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
                            imageVector = Icons.Filled.Settings,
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
                                imageVector = Icons.Filled.Build,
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
                    LoadingState("Scanning installed apps...")
                } else if (errorMessage != null) {
                    ErrorState(message = errorMessage!!, onRetry = { loadApps() })
                } else if (apps.isEmpty()) {
                    EmptyState(onAction = { loadApps() }, actionLabel = "Scan Apps")
                } else {
                    AppList(
                        apps = apps,
                        clones = clones,
                        onCreateClone = { app -> createClone(app) },
                        onLaunchClone = { record -> launchClone(record) },
                        onAppClick = { app -> selectedApp = app }
                    )
                }

                // Floating Action Button
                FabButton(onClick = { loadApps() })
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
