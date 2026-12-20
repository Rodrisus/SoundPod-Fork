package com.github.soundpod.ui.screens.artist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import com.github.soundpod.LocalPlayerPadding
import com.github.soundpod.R
import com.github.soundpod.ui.components.common.ParallaxScreenLayout
import com.github.soundpod.ui.navigation.LocalDeferHeavyContent
import com.github.soundpod.utils.ThumbnailCache
import com.github.soundpod.viewmodels.ArtistViewModel
import kotlinx.coroutines.launch

enum class ArtistTab {
    Overview, Songs, Albums, Singles
}
@UnstableApi
@Composable
fun ArtistScreen(
    browseId: String,
    onBack: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAlbumClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    viewModel: ArtistViewModel = viewModel(),
) {
    val playerPadding = LocalPlayerPadding.current
    val colorScheme = MaterialTheme.colorScheme
    val artist = viewModel.artist
    val artistPage = viewModel.artistPage

    BackHandler { onBack() }

    LaunchedEffect(browseId) {
        viewModel.loadArtist(browseId, 0)
    }

    val tabs = remember(artistPage, browseId) {
        if (browseId.startsWith("local_artist:")) {
            listOf(
                ArtistTab.Songs to R.string.tracks,
                ArtistTab.Albums to R.string.albums
            )
        } else {
            listOfNotNull(
                ArtistTab.Overview to R.string.overview,
                if (artistPage?.songs != null || artistPage?.songsEndpoint != null) ArtistTab.Songs to R.string.tracks else null,
                if (artistPage?.albums != null || artistPage?.albumsEndpoint != null) ArtistTab.Albums to R.string.albums else null,
                if (artistPage?.singles != null || artistPage?.singlesEndpoint != null) ArtistTab.Singles to R.string.singles else null
            )
        }
    }
    val pagerState = rememberPagerState { tabs.size }
    val coroutineScope = rememberCoroutineScope()

    ParallaxScreenLayout(
        title = {
            Text(
                text = artist?.name.orEmpty(),
                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        actions = {
            IconButton(onClick = { viewModel.toggleBookmark() }) {
                Icon(
                    imageVector = ImageVector.vectorResource(
                        if (artist?.bookmarkedAt != null) R.drawable.heart else R.drawable.heart_outline
                    ),
                    contentDescription = if (artist?.bookmarkedAt != null) "Unbookmark" else "Bookmark",
                    tint = if (artist?.bookmarkedAt != null) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(onClick = { viewModel.toggleFollow() }) {
                Icon(
                    imageVector = if (artist?.followedAt != null) Icons.Rounded.PersonRemove else Icons.Rounded.PersonAdd,
                    contentDescription = if (artist?.followedAt != null) stringResource(R.string.unfollow) else stringResource(R.string.follow),
                    tint = if (artist?.followedAt != null) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.search),
                    tint = colorScheme.onSurfaceVariant
                )
            }
        },
        dropDownMenuContent = { dismissMenu ->
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(id = R.string.settings),
                        color = colorScheme.onSurface,
                        style = typography.bodyLarge
                    )
                },
                onClick = {
                    onSettingsClick()
                    dismissMenu()
                }
            )
        },
        isLoading = artist?.timestamp == null,
        thumbnailUrl = artist?.thumbnailUrl,
        thumbnailCacheKey = ThumbnailCache.artistKey(browseId),
        headerTitle = artist?.name.orEmpty(),
        footerHeaderContent = {
            if (tabs.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    tabs.forEachIndexed { index, (_, titleRes) ->
                        val selected = pagerState.currentPage == index
                        FilterChip(
                            selected = selected,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(titleRes),
                                    style = typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colorScheme.primaryContainer,
                                selectedLabelColor = colorScheme.onPrimaryContainer,
                                containerColor = colorScheme.surfaceContainerHigh,
                                labelColor = colorScheme.onSurfaceVariant
                            ),
                            border = null
                        )
                    }
                }
            }
        },
        content = {
            val deferContent = LocalDeferHeavyContent.current
            AnimatedVisibility(
                visible = !deferContent && tabs.isNotEmpty(),
                enter = fadeIn(animationSpec = tween(durationMillis = 160)),
                exit = ExitTransition.None,
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = playerPadding),
                    verticalAlignment = Alignment.Top
                ) { pageIndex ->
                    val tab = tabs[pageIndex].first

                    when (tab) {
                        ArtistTab.Overview -> ArtistOverviewContent(
                            youtubeArtistPage = artistPage,
                            onAlbumClick = onAlbumClick,
                            playerPadding = playerPadding
                        )

                        ArtistTab.Songs -> if (browseId.startsWith("local_artist:")) {
                            LocalArtistSongs(
                                browseId = browseId,
                                onGoToAlbum = onAlbumClick
                            )
                        } else {
                            ArtistTracksPage(
                                browseId = artistPage?.songsEndpoint?.browseId ?: browseId,
                                params = artistPage?.songsEndpoint?.params,
                                onAlbumClick = onAlbumClick,
                                onArtistClick = onArtistClick,
                                initialItems = if (artistPage?.songsEndpoint == null) artistPage?.songs else null
                            )
                        }

                        ArtistTab.Albums -> if (browseId.startsWith("local_artist:")) {
                            LocalArtistAlbums(
                                browseId = browseId,
                                onAlbumClick = onAlbumClick
                            )
                        } else {
                            ArtistAlbumsPage(
                                browseId = artistPage?.albumsEndpoint?.browseId ?: browseId,
                                params = artistPage?.albumsEndpoint?.params,
                                onAlbumClick = onAlbumClick,
                                initialItems = if (artistPage?.albumsEndpoint == null) artistPage?.albums else null
                            )
                        }

                        ArtistTab.Singles -> ArtistAlbumsPage(
                            browseId = artistPage?.singlesEndpoint?.browseId ?: browseId,
                            params = artistPage?.singlesEndpoint?.params,
                            onAlbumClick = onAlbumClick,
                            initialItems = if (artistPage?.singlesEndpoint == null) artistPage?.singles else null
                        )
                    }
                }
            }
        },
        onBackClick = onBack,
    )
}