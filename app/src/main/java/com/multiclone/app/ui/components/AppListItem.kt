package com.multiclone.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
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
import com.multiclone.app.domain.CompatibilityTier
import com.multiclone.app.domain.InstalledAppInfo
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator
import com.multiclone.app.ui.theme.MaterialTheme
import com.multiclone.app.ui.theme.NothingElevation
import com.multiclone.app.ui.theme.NothingShapes

@Composable
fun AppListItem(
    app: InstalledAppInfo,
    isSelected: Boolean = false,
    cloneCount: Int = 0,
    onClick: () -> Unit,
    onCloneClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    val tierColor = when (app.compatibilityTier) {
        CompatibilityTier.LIKELY_COMPATIBLE -> colors.tertiary
        CompatibilityTier.CAUTION_COMPLEX_APP -> Color(0xFFFF9F0A) // Amber
        CompatibilityTier.HIGH_RISK_INTEGRITY_OR_GMS -> colors.error
    }

    val tierIcon = when (app.compatibilityTier) {
        CompatibilityTier.LIKELY_COMPATIBLE -> "✓"
        CompatibilityTier.CAUTION_COMPLEX_APP -> "⚠"
        CompatibilityTier.HIGH_RISK_INTEGRITY_OR_GMS -> "✕"
    }

    IosCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .animateSelection(isSelected)
            .clickable(onClick = onClick)
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick,
                onDoubleClick = {},
                onPress = { pressed ->
                    // Scale animation on press
                }
            ),
        elevationLevel = if (isSelected) 2 else 1
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Icon
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center
            ) {
                try {
                    val iconDrawable = context.packageManager.getApplicationIcon(app.packageName)
                    val bitmap = iconDrawable.toBitmap()
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } catch (e: Exception) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.Apps,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = colors.onSurfaceVariant
                    )
                }
            }

            // App Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )
                    if (cloneCount > 0) {
                        Badge(text = "$cloneCount", color = colors.tertiary)
                    }
                }

                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )

                // Compatibility tier indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(tierColor)
                    )
                    Text(
                        text = app.compatibilityTier.name.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        color = tierColor
                    )

                    if (!app.compatibilityNotes.isNullOrBlank()) {
                        Icon(
                            imageVector = androidx.compose.material.icons.filled.Info,
                            contentDescription = "Compatibility info",
                            modifier = Modifier
                                .size(14.dp)
                                .padding(start = 4.dp),
                            tint = colors.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // Actions
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onCloneClick,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.ContentCopy,
                        contentDescription = "Create clone",
                        tint = colors.primary
                    )
                }

                Icon(
                    imageVector = androidx.compose.material.icons.filled.ArrowForwardIos,
                    contentDescription = "Navigate",
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 4.dp),
                    tint = colors.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
private fun Badge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .background(color, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 1f).let { c ->
                // Calculate contrasting color
                if (color.luminance() > 0.5) Color.Black else Color.White
            }
        )
    }
}

// Extension for bitmap conversion
private fun android.graphics.drawable.Drawable.toBitmap(): android.graphics.Bitmap {
    val bitmap = android.graphics.Bitmap.createBitmap(
        intrinsicWidth,
        intrinsicHeight,
        android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}

// Selection animation modifier
fun Modifier.animateSelection(isSelected: Boolean) = this
    .graphicsLayer {
        scaleX = if (isSelected) 0.98f else 1f
        scaleY = if (isSelected) 0.98f else 1f
    }
    .animateContentSize()