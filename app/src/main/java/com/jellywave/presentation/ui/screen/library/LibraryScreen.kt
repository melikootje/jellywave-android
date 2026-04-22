package com.jellywave.presentation.ui.screen.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.presentation.ui.components.AlbumArt
import com.jellywave.presentation.viewmodel.LibraryTab
import com.jellywave.presentation.viewmodel.LibraryUiState
import com.jellywave.presentation.viewmodel.LibraryViewModel
import com.jellywave.presentation.viewmodel.LibraryViewMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val tabs = LibraryTab.entries

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScrollableTabRow(
                selectedTabIndex = uiState.activeTab.ordinal,
                modifier = Modifier.weight(1f),
                edgePadding = 0.dp
            ) {
                tabs.forEach { tab ->
                    Tab(
                        selected = uiState.activeTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = { Text(tab.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
            IconButton(onClick = viewModel::toggleViewMode) {
                Icon(
                    imageVector = if (uiState.viewMode == LibraryViewMode.GRID)
                        Icons.Filled.ViewList else Icons.Filled.GridView,
                    contentDescription = "Toggle view mode"
                )
            }
        }

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val items = when (uiState.activeTab) {
                LibraryTab.SONGS -> uiState.songs
                LibraryTab.ALBUMS -> uiState.albums
                LibraryTab.ARTISTS -> uiState.artists
                LibraryTab.PLAYLISTS -> uiState.playlists
            }

            if (uiState.viewMode == LibraryViewMode.GRID) {
                LibraryGrid(items = items, onItemClick = { })
            } else {
                LibraryList(items = items, onItemClick = { })
            }
        }
    }
}

@Composable
private fun LibraryGrid(
    items: List<JellyWaveMediaItem>,
    onItemClick: (JellyWaveMediaItem) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 140.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items) { item ->
            Column(
                modifier = Modifier.clickable { onItemClick(item) },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AlbumArt(
                    imageUrl = item.primaryImageUrl,
                    contentDescription = item.name,
                    modifier = Modifier.size(140.dp)
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.artistName != null) {
                    Text(
                        text = item.artistName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryList(
    items: List<JellyWaveMediaItem>,
    onItemClick: (JellyWaveMediaItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items) { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onItemClick(item) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                AlbumArt(
                    imageUrl = item.primaryImageUrl,
                    contentDescription = item.name,
                    modifier = Modifier.size(48.dp),
                    cornerRadius = 6.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.artistName != null) {
                        Text(
                            text = item.artistName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
