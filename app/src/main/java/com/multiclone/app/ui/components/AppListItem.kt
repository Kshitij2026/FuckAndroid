package com.multiclone.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multiclone.app.domain.CompatibilityTier
import com.multiclone.app.domain.InstalledAppInfo
import com.multiclone.app.ui.theme.IosCard
import com.multiclone.app.ui.theme.IosSeparator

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
            .padding(16.dp),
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
                        overflow = TextOverflow.Ellipsis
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
                    overflow = TextOverflow.Ellipsis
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
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Compatibility info",
                            modifier = Modifier
                                .size(14.dp)
                                .padding(start = 4.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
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
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Create clone",
                        tint = colors.primary
                    )
                }

                Icon(
                    imageVector = Icons.Filled.ArrowForwardIos,
                    contentDescription = "Navigate",
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 4.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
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
            color = if (color.luminance() > 0.5f) Color.Black else Color.White
        )
    }
}

// Helper extension to get luminance
private fun Color.luminance(): Float {
    val r = red * 0.2126f
    val g = green * 0.7152f
    val b = blue * 0.0722f
    return r + g + b
}

// Extension for bitmap conversion
private fun android.graphics.drawable.Drawable.toBitmap(): android.graphics.Bitmap {
    val bitmap = android.graphics.Bitmap.createBitmap(
        if (intrinsicWidth > 0) intrinsicWidth else 1,
        if (intrinsicHeight > 0) intrinsicHeight else 1,
        android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}
