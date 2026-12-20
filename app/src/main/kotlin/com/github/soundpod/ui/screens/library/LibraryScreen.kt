package com.github.soundpod.ui.screens.library

import androidx.annotation.StringRes
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.github.core.ui.LocalDeviceProfile
import com.github.soundpod.LocalPlayerPadding
import com.github.soundpod.R
import com.github.soundpod.enums.BuiltInPlaylist
import com.github.soundpod.models.Playlist
import com.github.soundpod.ui.screens.home.HomeAlbums
import com.github.soundpod.ui.screens.home.HomeArtistList
import com.github.soundpod.ui.screens.home.HomePlaylists
import com.github.soundpod.ui.screens.home.HomeSongs

private enum class LibraryFilter(@StringRes val labelRes: Int) {
    All(R.string.library_all),
    Playlists(R.string.playlists),
    Songs(R.string.songs),
    Albums(R.string.albums),
    Artists(R.string.artists),
}

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalAnimationApi::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    onSettingsClick: () -> Unit,
    onFavoriteTracksClick: () -> Unit,
    onOfflineClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onAlbumClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    onBuiltInPlaylistClick: (Int) -> Unit,
    onLocalPlaylistClick: (Playlist) -> Unit,
) {
    val profile = LocalDeviceProfile.current
    val playerPadding = LocalPlayerPadding.current
    var selectedFilter by rememberSaveable { mutableStateOf(LibraryFilter.All) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Expressive header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(profile.topBarHeight)
                .padding(horizontal = profile.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.library),
                    style = if (profile.isCompactScreen) {
                        MaterialTheme.typography.headlineSmall
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("library_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Expressive pill filter chips (no heavy HorizontalPager!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = profile.horizontalPadding, vertical = if (profile.isCompactScreen) 4.dp else 6.dp),
            horizontalArrangement = Arrangement.spacedBy(if (profile.isCompactScreen) 6.dp else 8.dp)
        ) {
            LibraryFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = stringResource(filter.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = null,
                    modifier = Modifier.testTag("library_filter_${filter.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedFilter) {
                LibraryFilter.All -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = profile.horizontalPadding,
                            end = profile.horizontalPadding,
                            top = 8.dp,
                            bottom = playerPadding + 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(if (profile.isCompactScreen) 10.dp else 12.dp)
                    ) {
                        item(key = "header_subtitle") {
                            Text(
                                text = stringResource(R.string.library_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        item(key = "card_favorites") {
                            LibraryActionCard(
                                title = stringResource(R.string.favorites),
                                subtitle = stringResource(R.string.songs),
                                icon = Icons.Rounded.Favorite,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                compact = profile.isCompactScreen,
                                onClick = onFavoriteTracksClick,
                                testTag = "library_favorites_card"
                            )
                        }

                        item(key = "card_offline") {
                            LibraryActionCard(
                                title = stringResource(R.string.offline),
                                subtitle = stringResource(R.string.songs),
                                icon = Icons.Rounded.DownloadDone,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                compact = profile.isCompactScreen,
                                onClick = onOfflineClick,
                                testTag = "library_offline_card"
                            )
                        }

                        item(key = "card_history") {
                            LibraryActionCard(
                                title = stringResource(R.string.history),
                                subtitle = stringResource(R.string.songs),
                                icon = Icons.Rounded.History,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                compact = profile.isCompactScreen,
                                onClick = onHistoryClick,
                                testTag = "library_history_card"
                            )
                        }

                        item(key = "quick_grid") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (profile.isCompactScreen) 8.dp else 12.dp)
                            ) {
                                LibraryCompactTile(
                                    title = stringResource(R.string.songs),
                                    icon = Icons.Rounded.MusicNote,
                                    compact = profile.isCompactScreen,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedFilter = LibraryFilter.Songs }
                                )
                                LibraryCompactTile(
                                    title = stringResource(R.string.albums),
                                    icon = Icons.Rounded.Album,
                                    compact = profile.isCompactScreen,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedFilter = LibraryFilter.Albums }
                                )
                            }
                        }

                        item(key = "quick_grid_2") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (profile.isCompactScreen) 8.dp else 12.dp)
                            ) {
                                LibraryCompactTile(
                                    title = stringResource(R.string.artists),
                                    icon = Icons.Rounded.Person,
                                    compact = profile.isCompactScreen,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedFilter = LibraryFilter.Artists }
                                )
                                LibraryCompactTile(
                                    title = stringResource(R.string.playlists),
                                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                    compact = profile.isCompactScreen,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedFilter = LibraryFilter.Playlists }
                                )
                            }
                        }
                    }
                }

                LibraryFilter.Playlists -> HomePlaylists(
                    onBuiltInPlaylist = { index ->
                        if (index == BuiltInPlaylist.Favorites.ordinal) {
                            onFavoriteTracksClick()
                        } else {
                            onBuiltInPlaylistClick(index)
                        }
                    },
                    onPlaylistClick = onLocalPlaylistClick
                )

                LibraryFilter.Songs -> HomeSongs(
                    onGoToAlbum = onAlbumClick,
                    onGoToArtist = onArtistClick
                )

                LibraryFilter.Albums -> HomeAlbums(
                    onAlbumClick = { album -> onAlbumClick(album.id) }
                )

                LibraryFilter.Artists -> HomeArtistList(
                    onArtistClick = { artist -> onArtistClick(artist.id) }
                )
            }
        }
    }
}

@Composable
private fun LibraryActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    compact: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(if (compact) 20.dp else 26.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compact) 20.dp else 26.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 14.dp else 18.dp, vertical = if (compact) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 42.dp else 48.dp)
                    .clip(RoundedCornerShape(if (compact) 14.dp else 16.dp))
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(if (compact) 22.dp else 26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LibraryCompactTile(
    title: String,
    icon: ImageVector,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(if (compact) 18.dp else 24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 18.dp else 24.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 14.dp else 18.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(if (compact) 22.dp else 26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
