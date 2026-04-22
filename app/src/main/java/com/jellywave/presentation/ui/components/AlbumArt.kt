package com.jellywave.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage

/**
 * Album art image with a graceful Material You fallback.
 *
 * Shows:
 * - [imageUrl] via Coil AsyncImage when available
 * - Colored container with a MusicNote icon as fallback (Finamp-style)
 *
 * The container color is derived from the M3 scheme to blend with dynamic color.
 */
@Composable
fun AlbumArt(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    fallbackContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    fallbackIconColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
        loading = {
            AlbumArtFallback(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = cornerRadius,
                containerColor = fallbackContainerColor,
                iconColor = fallbackIconColor
            )
        },
        error = {
            AlbumArtFallback(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = cornerRadius,
                containerColor = fallbackContainerColor,
                iconColor = fallbackIconColor
            )
        }
    )
}

@Composable
private fun AlbumArtFallback(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    iconColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
    ) {
        Icon(
            imageVector = Icons.Filled.MusicNote,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(32.dp)
        )
    }
}
