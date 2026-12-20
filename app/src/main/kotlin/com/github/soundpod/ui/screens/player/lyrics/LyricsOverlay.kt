package com.github.soundpod.ui.screens.player.lyrics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.github.core.ui.LocalDeviceProfile
import com.github.soundpod.LocalPlayerServiceBinder
import com.github.soundpod.R
import com.github.soundpod.ui.animations.LoadingAnimation
import com.github.soundpod.utils.LyricsData
import com.github.soundpod.utils.cleanArtistSeparators
import com.github.soundpod.viewmodels.LyricsViewModel

@Composable
fun LyricsOverlay(
    modifier: Modifier = Modifier,
    mediaId: String?,
    mediaMetadata: MediaMetadata?,
    viewModel: LyricsViewModel = viewModel()
) {
    val binder = LocalPlayerServiceBinder.current
    val player = binder?.player
    val profile = LocalDeviceProfile.current

    val lyricsData by viewModel.lyricsData.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var knownDurationMs by remember(mediaId, player) {
        mutableStateOf(player?.duration?.takeIf { it > 0L })
    }

    DisposableEffect(mediaId, player) {
        if (player == null) return@DisposableEffect onDispose {}
        val current = player.duration.takeIf { it > 0L }
        if (current != null) knownDurationMs = current
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                val updated = player.duration.takeIf { it > 0L }
                if (updated != null && updated != knownDurationMs) {
                    knownDurationMs = updated
                }
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    val knownDurationSeconds = knownDurationMs?.let { ((it + 500L) / 1000L).toInt() }
    LaunchedEffect(mediaId, knownDurationSeconds) {
        viewModel.loadLyrics(
            mediaId = mediaId,
            mediaMetadata = mediaMetadata,
            durationMs = knownDurationMs
        )
    }

    val syncBadgeLabel = when (val data = lyricsData) {
        is LyricsData.Synced -> if (data.isWordSynced) {
            stringResource(R.string.word_synced_lyrics_badge)
        } else {
            stringResource(R.string.synced_lyrics_badge)
        }
        is LyricsData.Unsynced -> stringResource(R.string.unsynced_lyrics_badge)
        LyricsData.None -> null
    }

    val songTitle = mediaMetadata?.title?.toString()?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.lyrics)
    val artistName = mediaMetadata?.artist?.toString()?.cleanArtistSeparators()?.takeIf { it.isNotBlank() }

    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(if (profile.isCompactScreen) 20.dp else 26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(
            alpha = if (profile.isLowEndDevice) 0.96f else 0.90f
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = songTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (artistName != null) {
                        Text(
                            text = artistName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (syncBadgeLabel != null && !isLoading) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = syncBadgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            viewModel.retryLyrics(
                                mediaId = mediaId,
                                mediaMetadata = mediaMetadata,
                                durationMs = knownDurationMs
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.fetch_lyrics_again),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingAnimation(modifier = Modifier.size(50.dp))
                    }
                } else {
                    when (val currentLyrics = lyricsData) {
                        is LyricsData.Synced -> {
                            SyncedLyricsList(
                                lines = currentLyrics.lines,
                                isWordSynced = currentLyrics.isWordSynced,
                                player = player,
                                onLineClick = { startMs -> player?.seekTo(startMs) }
                            )
                        }

                        is LyricsData.Unsynced -> {
                            UnsyncedLyricsList(
                                text = currentLyrics.text,
                                player = player,
                                durationMs = knownDurationMs
                            )
                        }

                        LyricsData.None -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.no_lyrics_found),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                FilledTonalButton(
                                    onClick = {
                                        viewModel.retryLyrics(
                                            mediaId = mediaId,
                                            mediaMetadata = mediaMetadata,
                                            durationMs = knownDurationMs
                                        )
                                    }
                                ) {
                                    Text(text = stringResource(R.string.retry))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
