package com.multiclone.app.ui.components

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

@Composable
fun AppIcon(
    packageName: String,
    modifier: Modifier = Modifier.size(60.dp),
    cornerRadius: Dp = 16.dp,
    showBadge: Boolean = false,
    badgeText: String? = null
) {
    val painter = rememberAsyncImagePainter(model = packageName)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = "App icon for $packageName",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )

        if (showBadge && badgeText != null) {
            Badge(text = badgeText)
        }
    }
}

// Custom icon loader for installed apps
@Composable
fun InstalledAppIcon(
    packageName: String,
    modifier: Modifier = Modifier.size(60.dp),
    cornerRadius: Dp = 16.dp,
    packageManager: PackageManager? = null
) {
    val context = LocalContext.current
    val pm = packageManager ?: context.packageManager

    val iconDrawable = remember(packageName) {
        try {
            pm.getApplicationIcon(packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (iconDrawable != null) {
            val bitmap = remember(iconDrawable) { iconDrawable.toImageBitmap() }
            Image(
                bitmap = bitmap,
                contentDescription = "App icon for $packageName",
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = "App icon placeholder",
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun Drawable.toImageBitmap(): ImageBitmap {
    val bitmap = Bitmap.createBitmap(
        if (intrinsicWidth > 0) intrinsicWidth else 1,
        if (intrinsicHeight > 0) intrinsicHeight else 1,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap.asImageBitmap()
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
