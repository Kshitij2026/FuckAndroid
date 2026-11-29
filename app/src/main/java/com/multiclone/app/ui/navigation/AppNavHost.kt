package com.multiclone.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.multiclone.app.ui.screens.ClonesScreen
import com.multiclone.app.ui.screens.HomeScreen
import com.multiclone.app.ui.screens.SettingsScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(0) }

    NavHost(navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onNavigateToClones = { navController.navigate("clones") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
        composable("clones") {
            ClonesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

// Bottom navigation bar
@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        NavigationItem("home", "Home", androidx.compose.material.icons.filled.Apps),
        NavigationItem("clones", "Clones", androidx.compose.material.icons.filled.Build),
        NavigationItem("settings", "Settings", androidx.compose.material.icons.filled.Settings)
    )

    androidx.compose.material3.NavigationBar(
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth()
            .padding(bottom = androidx.compose.ui.unit.dp(0)),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    ) {
        items.forEachIndexed { index, item ->
            androidx.compose.material3.NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = androidx.compose.ui.Modifier.size(24.dp),
                        tint = if (selectedTab == index)
                            androidx.compose.material3.MaterialTheme.colorScheme.tertiary
                        else
                            androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = {
                    androidx.compose.material3.Text(
                        text = item.label,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = if (selectedTab == index)
                            androidx.compose.material3.MaterialTheme.colorScheme.tertiary
                        else
                            androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                alwaysShowLabel = true
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)