package com.jellywave.presentation.ui.screen.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jellywave.presentation.ui.components.AlbumArt
import com.jellywave.presentation.ui.components.MorphingPlayPause
import com.jellywave.presentation.ui.components.SquigglyBars
import com.jellywave.presentation.viewmodel.PlayerViewModel

/**
 * Compact "Mini Player" bar shown above the bottom navigation.
 * Tap anywhere to expand to the full PlayerScreen.
 */
@Composable
fun MiniPlayer(
    playerViewModel: PlayerViewModel,
    onExpandPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by playerViewModel.uiState.collectAsState()
    val playbackState = uiState.playbackState
    val currentItem = playbackState.currentItem ?: return

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpandPlayer)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(56.dp)
        ) {
            AlbumArt(
                imageUrl = currentItem.primaryImageUrl,
                contentDescription = currentItem.name,
                modifier = Modifier.size(40.dp),
                cornerRadius = 6.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentItem.name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (currentItem.artistName != null) {
                    Text(
                        text = currentItem.artistName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Animated equalizer bars
            SquigglyBars(
                isPlaying = playbackState.isPlaying,
                modifier = Modifier.size(20.dp),
                barColor = MaterialTheme.colorScheme.primary
            )

            // Play/Pause
            MorphingPlayPause(
                isPlaying = playbackState.isPlaying,
                onClick = playerViewModel::togglePlayPause,
                size = 40.dp
            )

            // Skip next
            IconButton(onClick = playerViewModel::skipToNext) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Skip next")
            }
        }
    }
}
