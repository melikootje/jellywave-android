package com.jellywave.presentation.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jellywave.presentation.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Recommendation Service Selector ───────────────────────────
            SettingsSectionHeader("Recommendations")

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    "Select recommendation service:",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    listOf("BUILTIN", "MUSICSEERR", "SOULSYNC").forEach { service ->
                        FilterChip(
                            selected = uiState.recommendationService == service,
                            onClick = { viewModel.setRecommendationService(service) },
                            label = { Text(service.replace("_", " ")) },
                            modifier = Modifier.wrapContentWidth()
                        )
                    }
                }
            }

            // ── MusicSeerr section ───────────────────────────────────────
            if (uiState.recommendationService == "MUSICSEERR") {
                SettingsSectionHeader("MusicSeerr Configuration")

                SettingsToggleRow(
                    title = "Enable MusicSeerr",
                    subtitle = "Use a live MusicSeerr server for richer recommendations",
                    checked = uiState.musicSeerrEnabled,
                    onCheckedChange = viewModel::setMusicSeerrEnabled
                )

                if (uiState.musicSeerrEnabled) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        OutlinedTextField(
                            value = uiState.musicSeerrUrl,
                            onValueChange = viewModel::setMusicSeerrUrl,
                            label = { Text("MusicSeerr URL") },
                            placeholder = { Text("http://your-server:5055") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            trailingIcon = {
                                IconButton(onClick = viewModel::testMusicSeerr) {
                                    Icon(Icons.Filled.Check, contentDescription = "Test connection")
                                }
                            },
                            supportingText = uiState.musicSeerrStatus?.let { { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // ── SoulSync section ───────────────────────────────────────
            if (uiState.recommendationService == "SOULSYNC") {
                SettingsSectionHeader("SoulSync Configuration")

                SettingsToggleRow(
                    title = "Enable SoulSync",
                    subtitle = "Use a live SoulSync (Navidrome plugin) for music taste analysis",
                    checked = uiState.soulSyncEnabled,
                    onCheckedChange = viewModel::setSoulSyncEnabled
                )

                if (uiState.soulSyncEnabled) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        OutlinedTextField(
                            value = uiState.soulSyncUrl,
                            onValueChange = viewModel::setSoulSyncUrl,
                            label = { Text("SoulSync URL") },
                            placeholder = { Text("http://navidrome-server:4533") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            trailingIcon = {
                                IconButton(onClick = viewModel::testSoulSync) {
                                    Icon(Icons.Filled.Check, contentDescription = "Test connection")
                                }
                            },
                            supportingText = uiState.soulSyncStatus?.let { { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Divider()

            // ── Playback section ────────────────────────────────────────
            SettingsSectionHeader("Playback")

            SettingsToggleRow(
                title = "DAP / Rockbox Mode",
                subtitle = "Optimize for digital audio players with D-pad navigation",
                checked = uiState.isDapMode,
                onCheckedChange = viewModel::setDapMode
            )

            SettingsToggleRow(
                title = "Offline Mode",
                subtitle = "Only use downloaded content",
                checked = uiState.offlineModeEnabled,
                onCheckedChange = viewModel::setOfflineMode
            )

            Divider()

            // ── ListenBrainz ────────────────────────────────────────────
            SettingsSectionHeader("ListenBrainz")

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = uiState.listenBrainzToken,
                    onValueChange = viewModel::setListenBrainzToken,
                    label = { Text("ListenBrainz Token (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Divider()
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
