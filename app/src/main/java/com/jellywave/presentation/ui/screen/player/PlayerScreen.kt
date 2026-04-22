package com.jellywave.presentation.ui.screen.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jellywave.domain.model.RepeatMode
import com.jellywave.domain.model.ShuffleMode
import com.jellywave.presentation.ui.components.AlbumArt
import com.jellywave.presentation.ui.components.MorphingPlayPause
import com.jellywave.presentation.ui.components.WavyMusicSlider
import com.jellywave.presentation.viewmodel.PlayerViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    onDismiss: () -> Unit,
    playerViewModel: PlayerViewModel
) {
    val uiState by playerViewModel.uiState.collectAsState()
    val queueState by playerViewModel.queueState.collectAsState()
    val playbackState = uiState.playbackState
    val currentItem = playbackState.currentItem ?: return

    // Pager state synced with queue index for album art
    val pagerState = rememberPagerState(
        initialPage = queueState.currentIndex,
        pageCount = { queueState.items.size.coerceAtLeast(1) }
    )
    LaunchedEffect(queueState.currentIndex) {
        if (pagerState.currentPage != queueState.currentIndex) {
            pagerState.animateScrollToPage(queueState.currentIndex)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != queueState.currentIndex) {
            playerViewModel.queueState.value.let {
                if (pagerState.currentPage > queueState.currentIndex) {
                    playerViewModel.skipToNext()
                } else {
                    playerViewModel.skipToPrevious()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Dismiss handle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Collapse player")
            }
        }

        // Album art pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 32.dp)
        ) { page ->
            val item = queueState.items.getOrNull(page)?.mediaItem
            AlbumArt(
                imageUrl = item?.primaryImageUrl,
                contentDescription = item?.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                cornerRadius = 20.dp
            )
        }

        Spacer(Modifier.height(16.dp))

        // Track info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentItem.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (currentItem.artistName != null) {
                Text(
                    text = currentItem.artistName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Wavy slider
        val durationMs = playbackState.durationMs.coerceAtLeast(1L)
        val progress = (playbackState.positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
        WavyMusicSlider(
            progress = progress,
            isPlaying = playbackState.isPlaying,
            onSeek = { frac -> playerViewModel.seekTo((frac * durationMs).toLong()) },
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        // Time labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(playbackState.positionMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatDuration(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(16.dp))

        // Controls row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle
            IconButton(onClick = playerViewModel::toggleShuffle) {
                Icon(
                    Icons.Filled.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (playbackState.shuffleMode == ShuffleMode.SHUFFLED)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Previous
            IconButton(
                onClick = playerViewModel::skipToPrevious,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = "Previous",
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Play/Pause (large)
            MorphingPlayPause(
                isPlaying = playbackState.isPlaying,
                onClick = playerViewModel::togglePlayPause,
                size = 72.dp
            )
            // Next
            IconButton(
                onClick = playerViewModel::skipToNext,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = "Next",
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Repeat
            IconButton(onClick = playerViewModel::cycleRepeat) {
                Icon(
                    imageVector = when (playbackState.repeatMode) {
                        RepeatMode.ONE -> Icons.Filled.RepeatOne
                        else -> Icons.Filled.Repeat
                    },
                    contentDescription = "Repeat",
                    tint = if (playbackState.repeatMode != RepeatMode.NONE)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Lyrics / Queue toggle row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = playerViewModel::toggleLyrics) {
                Icon(
                    Icons.Filled.Lyrics,
                    contentDescription = "Lyrics",
                    tint = if (uiState.showLyrics)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = playerViewModel::toggleQueue) {
                Icon(
                    Icons.Filled.QueueMusic,
                    contentDescription = "Queue",
                    tint = if (uiState.showQueue)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Inline lyrics panel
        AnimatedVisibility(
            visible = uiState.showLyrics && uiState.lyrics != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LyricsPanel(
                lyrics = uiState.lyrics,
                currentLineIndex = uiState.currentLyricsLineIndex,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LyricsPanel(
    lyrics: com.jellywave.domain.model.JellyWaveLyrics?,
    currentLineIndex: Int,
    modifier: Modifier = Modifier
) {
    if (lyrics == null) return
    LazyColumn(modifier = modifier.padding(horizontal = 24.dp)) {
        itemsIndexed(lyrics.lines) { index, line ->
            Text(
                text = line.text,
                style = if (index == currentLineIndex)
                    MaterialTheme.typography.bodyLarge
                else MaterialTheme.typography.bodyMedium,
                color = if (index == currentLineIndex)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSecs = ms / 1_000
    val min = totalSecs / 60
    val sec = totalSecs % 60
    return "%d:%02d".format(min, sec)
}
