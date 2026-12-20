@file:OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)

package com.github.soundpod.ui.screens.home.style

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun SamsungHome(
    navController: NavController,
    onSettingsClick: () -> Unit,
    onFavoritesTracksClick: () -> Unit,
    onFavoritesClick: () -> Unit = onFavoritesTracksClick,
    onSearchClick: () -> Unit,
    onHistoryClick: () -> Unit = {},
) {
    // Unified Material Design 3 Expressive Home without heavy HorizontalPager or Following/Favorites tabs
    SoundPodHome(
        navController = navController,
        onSettingsClick = onSettingsClick,
        onFavoritesTracksClick = onFavoritesTracksClick,
        onFavoritesPlaylistClick = onFavoritesClick,
        onSearchClick = onSearchClick,
        onHistoryClick = onHistoryClick,
    )
}