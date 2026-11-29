package com.multiclone.app.ui.components

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PorterDuffColorFilter
import androidx.compose.ui.graphics.PorterDuff
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.OriginalSize
import coil.transform.RoundedCornersTransformation

@Composable
fun AppIcon(
    packageName: String,
    modifier: Modifier = Modifier.size(60.dp),
    cornerRadius: androidx.compose.ui.unit.Dp = 16.dp,
    showBadge: Boolean = false,
    badgeText: String? = null
) {
    val context = LocalContext.current
    val painter = rememberAsyncImagePainter(
        request = ImageRequest.Builder(context)
            .data(packageName)
            .crossfade(true)
            .transformations(RoundedCornersTransformation(cornerRadius.value))
            .target(OriginalSize)
            .build(),
        fallback = { painterResource(id = androidx.compose.material.icons.R.drawable.ic_launcher_foreground) },
        error = { painterResource(id = androidx.compose.material.icons.R.drawable.ic_launcher_foreground) }
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = "App icon for $packageName",
            contentScale = androidx.compose.foundation.layout.ContentScale.Crop,
            modifier = Modifier.size(modifier.width, modifier.height)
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
    cornerRadius: androidx.compose.ui.unit.Dp = 16.dp,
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
            androidx.compose.ui.draw.ImageBitmap(
                bitmap = iconDrawable.toBitmap(),
                contentDescription = "App icon for $packageName",
                contentScale = androidx.compose.foundation.layout.ContentScale.Crop,
                modifier = Modifier.size(modifier.width, modifier.height)
            )
        } else {
            androidx.compose.material.icons.filled.Apps(
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Badge(text: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(4.dp)
            .background(colors.tertiary, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onTertiary
        )
    }
}

private fun Drawable.toBitmap(): android.graphics.Bitmap {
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