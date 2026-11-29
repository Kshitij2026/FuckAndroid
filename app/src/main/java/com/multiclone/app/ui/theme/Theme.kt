package com.multiclone.app.ui.theme

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

// Nothing Phone color palette inspired by Glyph interface
// iOS-inspired with Nothing OS 3.0 aesthetic

private val NothingLightColorScheme = lightColorScheme(
    primary = Color(0xFF000000),           // Pure black - Nothing primary
    onPrimary = Color(0xFFFFFFFF),         // White
    primaryContainer = Color(0xFFE8E8E8),  // Light gray container
    onPrimaryContainer = Color(0xFF1A1A1A), // Near black
    secondary = Color(0xFF1A1A2E),         // Deep navy - Nothing secondary
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0F0F5),
    onSecondaryContainer = Color(0xFF1A1A2E),
    tertiary = Color(0xFFFF6B35),          // Nothing orange accent (Glyph)
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE8DD),
    onTertiaryContainer = Color(0xFF3D1A0A),
    error = Color(0xFFFF3B30),             // iOS red
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFAFAFA),        // iOS-like off-white
    onBackground = Color(0xFF1C1C1E),      // iOS label color
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFF2F2F7),    // iOS secondary system background
    onSurfaceVariant = Color(0xFF6E6E73),  // iOS secondary label
    outline = Color(0xFFD1D1D6),           // iOS separator
    outlineVariant = Color(0xFFE5E5EA),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF1C1C1E),
    inverseOnSurface = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFFE8E8E8),
    surfaceTint = Color(0xFF000000),
)

private val NothingDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),           // Pure white - Nothing primary (inverted)
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1A1A1A),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFE8E8E8),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF2C2C2E), // iOS dark secondary
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFFFF9F6B),          // Nothing orange (brighter for dark)
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF3D1A0A),
    onTertiaryContainer = Color(0xFFFFE8DD),
    error = Color(0xFFFF453A),             // iOS red (dark)
    onError = Color(0xFF000000),
    errorContainer = Color(0xFF4C0000),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF000000),        // Pure black - Nothing OS / OLED
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),           // iOS dark surface
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF98989D),
    outline = Color(0xFF48484A),
    outlineVariant = Color(0xFF3A3A3C),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF000000),
    inversePrimary = Color(0xFF000000),
    surfaceTint = Color(0xFFFFFFFF),
)

// iOS-inspired typography
@Composable
fun NothingTypography() = androidx.compose.material3.Typography(
    displayLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W300,
        fontSize = 57.sp,
        letterSpacing = -0.8.sp,
        lineHeight = 64.sp,
    ),
    displayMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W300,
        fontSize = 45.sp,
        letterSpacing = -0.2.sp,
        lineHeight = 52.sp,
    ),
    displaySmall = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W400,
        fontSize = 36.sp,
        letterSpacing = 0.sp,
        lineHeight = 44.sp,
    ),
    headlineLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
        fontSize = 32.sp,
        letterSpacing = 0.sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
        fontSize = 28.sp,
        letterSpacing = 0.sp,
        lineHeight = 36.sp,
    ),
    headlineSmall = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
        fontSize = 24.sp,
        letterSpacing = 0.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
        fontSize = 22.sp,
        letterSpacing = 0.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
        fontSize = 16.sp,
        letterSpacing = 0.15.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
        fontSize = 14.sp,
        letterSpacing = 0.1.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W400,
        fontSize = 17.sp,
        letterSpacing = -0.41.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W400,
        fontSize = 15.sp,
        letterSpacing = -0.24.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W400,
        fontSize = 13.sp,
        letterSpacing = -0.08.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
        fontSize = 17.sp,
        letterSpacing = -0.41.sp,
        lineHeight = 22.sp,
    ),
    labelMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
        fontSize = 13.sp,
        letterSpacing = 0.1.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
        fontSize = 11.sp,
        letterSpacing = 0.5.sp,
        lineHeight = 16.sp,
    ),
)

// iOS-inspired shapes (rounded corners)
val NothingShapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLargeTop = androidx.compose.foundation.shape.RoundedCornerShape(
        topStart = 24.dp, topEnd = 24.dp, bottomStart = 0.dp, bottomEnd = 0.dp
    ),
)

// Nothing Phone / iOS elevation shadows
val NothingElevation = androidx.compose.material3.Elevation(
    level0 = androidx.compose.material3.ElevationLevel(
        shadow = Shadow(
            color = Color(0x0D000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 0f),
            blur = 0.dp
        )
    ),
    level1 = androidx.compose.material3.ElevationLevel(
        shadow = Shadow(
            color = Color(0x14000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 2f),
            blur = 8.dp
        )
    ),
    level2 = androidx.compose.material3.ElevationLevel(
        shadow = Shadow(
            color = Color(0x1A000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 4f),
            blur = 16.dp
        )
    ),
    level3 = androidx.compose.material3.ElevationLevel(
        shadow = Shadow(
            color = Color(0x1F000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 8f),
            blur = 24.dp
        )
    ),
    level4 = androidx.compose.material3.ElevationLevel(
        shadow = Shadow(
            color = Color(0x24000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 12f),
            blur = 32.dp
        )
    ),
    level5 = androidx.compose.material3.ElevationLevel(
        shadow = Shadow(
            color = Color(0x29000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 16f),
            blur = 40.dp
        )
    ),
)

@Composable
fun NothingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NothingDarkColorScheme else NothingLightColorScheme
    val view = LocalView.current
    val context = LocalContext.current

    // Set system bar colors for Nothing/iOS aesthetic
    androidx.compose.runtime.SideEffect {
        val activity = (context as? Activity) ?: return@SideEffect
        val window = activity.window
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
        window.statusBarColor = colorScheme.background.toArgb()
        window.navigationBarColor = colorScheme.background.toArgb()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NothingTypography(),
        shapes = NothingShapes,
        content = content
    )
}

// Helper for iOS-style card elevation
@Composable
fun IosCard(
    modifier: Modifier = Modifier,
    elevationLevel: Int = 1,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val elevations = NothingElevation
    val shape = MaterialTheme.shapes.large

    androidx.compose.material3.Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape),
        color = colors.surface,
        shadowElevation = elevations["level$elevationLevel"]?.shadow?.blur ?: 0.dp,
        tonalElevation = elevations["level$elevationLevel"]?.shadow?.blur ?: 0.dp,
        shape = shape,
        content = content
    )
}

// iOS-style separator
@Composable
fun IosSeparator(
    modifier: Modifier = Modifier,
    startIndent: androidx.compose.ui.unit.Dp = 16.dp,
    endIndent: androidx.compose.ui.unit.Dp = 16.dp
) {
    val colors = MaterialTheme.colorScheme
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .padding(start = startIndent, end = endIndent)
            .background(colors.outlineVariant)
    )
}

// Nothing Glyph-inspired accent indicator
@Composable
fun GlyphAccent(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 8.dp,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.tertiary
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .size(size)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(color)
    )
}

// Haptic feedback helper
fun androidx.compose.ui.Modifier.iosHapticFeedback(
    style: androidx.compose.ui.hapticfeedback.HapticFeedbackType = androidx.compose.ui.hapticfeedback.HapticFeedbackType.Light
) = this.combinedClickable(
    onClick = {},
    onLongClick = {},
    onDoubleClick = {},
    onPress = {
        it?.performHapticFeedback(style)
    }
)