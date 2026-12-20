@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.github.soundpod.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.github.soundpod.enums.BuiltInPlaylist
import com.github.soundpod.ui.screens.album.AlbumScreen
import com.github.soundpod.ui.screens.artist.ArtistScreen
import com.github.soundpod.ui.screens.favorites.FavoriteTracksScreen
import com.github.soundpod.ui.screens.home.style.SoundPodHome
import com.github.soundpod.ui.screens.library.LibraryScreen
import com.github.soundpod.ui.screens.offline.OfflineScreen
import com.github.soundpod.ui.screens.playlist.FavoritePlaylistScreen
import com.github.soundpod.ui.screens.playlist.OnlinePlaylistScreen
import com.github.soundpod.ui.screens.search.NewSearchLayout
import com.github.soundpod.ui.screens.search.SearchResult
import kotlinx.coroutines.launch
import kotlin.reflect.KClass

@OptIn(ExperimentalAnimationApi::class)
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun MainNavigation(
    navController: NavHostController,
    sheetState: SheetState,
    onNavigateToSettings: () -> Unit,
    onNavigateToFavoritesTracks: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToHistory: () -> Unit = { navController.navigate(route = Routes.History) },
) {
    val scope = rememberCoroutineScope()
    val cardExpandController = remember { CardExpandController() }
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(currentBackStackEntry?.id) {
        if (currentBackStackEntry?.destination?.hasRoute<Routes.Home>() != true) {
            cardExpandController.clearImmediate()
        }
    }

    val navigateToAlbum = { browseId: String ->
        navController.navigate(route = Routes.Album(id = browseId)) {
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToArtist = { browseId: String ->
        navController.navigate(route = Routes.Artist(id = browseId)) {
            launchSingleTop = true
            restoreState = true
        }
    }

    val popDestination = {
        if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
            navController.popBackStack()
        }
    }

    CompositionLocalProvider(LocalCardExpandController provides cardExpandController) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { cardExpandController.hostCoordinates = it }
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.Home,
                enterTransition = { Transitions.enter(this) },
                exitTransition = { Transitions.exit(this) },
                popEnterTransition = { Transitions.popEnter(this) },
                popExitTransition = { Transitions.popExit(this) },
            ) {
                fun <T : Any> NavGraphBuilder.playerComposable(
                    route: KClass<T>,
                    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
                ) {
                    composable(route = route) { navBackStackEntry ->
                        content(navBackStackEntry)

                        BackHandler(enabled = sheetState.currentValue == SheetValue.Expanded) {
                            scope.launch {
                                sheetState.partialExpand()
                            }
                        }
                    }
                }

                playerComposable(route = Routes.Home::class) {
                    SoundPodHome(
                        navController = navController,
                        onSettingsClick = onNavigateToSettings,
                        onFavoritesTracksClick = onNavigateToFavoritesTracks,
                        onFavoritesPlaylistClick = onNavigateToFavoritesTracks,
                        onSearchClick = onNavigateToSearch,
                        onHistoryClick = onNavigateToHistory
                    )
                }

                playerComposable(route = Routes.Search::class) {
                    NewSearchLayout(
                        initialTextInput = "",
                        focusWhenReady = false,
                        navController = navController,
                        onBack = {
                            navController.navigate(route = Routes.Home) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onAlbumClick = navigateToAlbum,
                        onArtistClick = navigateToArtist,
                        onPlaylistClick = { browseId ->
                            navController.navigate(route = Routes.Playlist(id = browseId)) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(
                    route = "${Routes.SearchResult}/{query}/{type}",
                    arguments = listOf(
                        navArgument("query") { type = NavType.StringType },
                        navArgument("type") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val query = backStackEntry.arguments?.getString("query") ?: ""
                    val type = backStackEntry.arguments?.getString("type")

                    SearchResult(
                        navController = navController,
                        query = query,
                        resultType = type
                    )

                    BackHandler(enabled = sheetState.currentValue == SheetValue.Expanded) {
                        scope.launch {
                            sheetState.partialExpand()
                        }
                    }
                }

                playerComposable(route = Routes.Library::class) {
                    LibraryScreen(
                        onSettingsClick = onNavigateToSettings,
                        onFavoriteTracksClick = onNavigateToFavoritesTracks,
                        onOfflineClick = {
                            navController.navigate(route = Routes.BuiltInPlaylist(index = BuiltInPlaylist.Offline.ordinal)) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onHistoryClick = onNavigateToHistory,
                        onAlbumClick = navigateToAlbum,
                        onArtistClick = navigateToArtist,
                        onBuiltInPlaylistClick = { index ->
                            navController.navigate(route = Routes.BuiltInPlaylist(index = index)) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onLocalPlaylistClick = { playlist ->
                            navController.navigate(route = Routes.LocalPlaylist(id = playlist.id)) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                playerComposable(route = Routes.FavoriteTracks::class) {
                    FavoriteTracksScreen(
                        onBackClick = popDestination,
                        onGoToAlbum = navigateToAlbum,
                        onGoToArtist = navigateToArtist
                    )
                }

                playerComposable(route = Routes.Artist::class) { navBackStackEntry ->
                    val route: Routes.Artist = navBackStackEntry.toRoute()

                    ArtistScreen(
                        browseId = route.id,
                        onBack = { navController.popBackStack() },
                        onSearchClick = onNavigateToSearch,
                        onSettingsClick = onNavigateToSettings,
                        onAlbumClick = navigateToAlbum,
                        onArtistClick = navigateToArtist
                    )
                }

                playerComposable(route = Routes.Album::class) { navBackStackEntry ->
                    val route: Routes.Album = navBackStackEntry.toRoute()

                    AlbumScreen(
                        browseId = route.id,
                        onGoToArtist = navigateToArtist,
                        onSearchClick = onNavigateToSearch,
                        onSettingsClick = onNavigateToSettings,
                        onBack = { navController.popBackStack() }
                    )
                }

                playerComposable(route = Routes.Playlist::class) { navBackStackEntry ->
                    val route: Routes.Playlist = navBackStackEntry.toRoute()

                    OnlinePlaylistScreen(
                        browseId = route.id,
                        onBack = popDestination,
                        onGoToAlbum = navigateToAlbum,
                        onGoToArtist = navigateToArtist
                    )
                }

                composable(route = Routes.BuiltInPlaylist::class) { navBackStackEntry ->
                    val route: Routes.BuiltInPlaylist = navBackStackEntry.toRoute()

                    OfflineScreen(
                        builtInPlaylist = BuiltInPlaylist.entries[route.index],
                        pop = popDestination,
                        onGoToAlbum = navigateToAlbum,
                        onGoToArtist = navigateToArtist,
                        onSearchClick = onNavigateToSearch,
                        onSettingsClick = onNavigateToSettings
                    )
                }

                composable(route = Routes.LocalPlaylist::class) { navBackStackEntry ->
                    val route: Routes.LocalPlaylist = navBackStackEntry.toRoute()

                    FavoritePlaylistScreen(
                        playlistId = route.id,
                        pop = popDestination,
                        onGoToAlbum = navigateToAlbum,
                        onGoToArtist = navigateToArtist,
                        onSearchClick = onNavigateToSearch,
                        onSettingsClick = onNavigateToSettings
                    )
                }
            }

            FavoriteCardExpandOverlay(
                controller = cardExpandController,
                isPlayerExpanded = sheetState.currentValue == SheetValue.Expanded,
                onGoToAlbum = navigateToAlbum,
                onGoToArtist = navigateToArtist,
                onSearchClick = onNavigateToSearch,
                onSettingsClick = onNavigateToSettings,
            )
        }
    }
}
