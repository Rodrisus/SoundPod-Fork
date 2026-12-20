package com.github.soundpod.ui.animations

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.github.core.ui.LocalAppearance
import com.github.core.ui.LocalDeviceProfile
import com.github.core.visuals.BlurredBackground
import com.github.core.visuals.ThemedLottieBackground
import com.github.soundpod.ui.styling.AlbumThemeController
import com.github.soundpod.utils.rememberPreference

const val PLAYER_BACKGROUND_STYLE_KEY = "player_background_style"

object BackgroundStyles {
    const val OFF = -1
    const val SOLID_DYNAMIC = 0
    const val CROSS_FADE = SOLID_DYNAMIC
    const val ABSTRACT_1 = 1
    const val ABSTRACT_2 = 2
    const val ABSTRACT_3 = 3
    const val ABSTRACT_4 = 4
    const val BLURRED = 5
}

@Composable
fun PlayerBackground(
    thumbnailUrl: String?,
    modifier: Modifier = Modifier,
    thumbnailCacheKey: String? = null,
    isPlaying: Boolean = false,
    expandProgress: Float = 0f,
    content: @Composable () -> Unit
) {
    val currentStyle by rememberPreference(PLAYER_BACKGROUND_STYLE_KEY, BackgroundStyles.SOLID_DYNAMIC)
    val (colorPalette) = LocalAppearance.current
    val profile = LocalDeviceProfile.current
    val albumSeed by AlbumThemeController.seedColor.collectAsState()

    val isDark = colorPalette.isDark
    val baseBackground = MaterialTheme.colorScheme.background
    val containerSurface = MaterialTheme.colorScheme.surfaceContainerLow
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    // Rich, calm solid background adapted to the active album theme (zero gradient).
    val targetSolidColor = remember(
        currentStyle,
        baseBackground,
        containerSurface,
        primaryContainer,
        albumSeed,
        isDark,
        expandProgress
    ) {
        when (currentStyle) {
            BackgroundStyles.OFF -> baseBackground
            BackgroundStyles.SOLID_DYNAMIC -> {
                val expandedSurface = if (albumSeed != null) {
                    lerp(
                        containerSurface,
                        primaryContainer,
                        if (isDark) 0.24f else 0.14f
                    )
                } else {
                    containerSurface
                }
                lerp(baseBackground, expandedSurface, expandProgress.coerceIn(0f, 1f))
            }
            else -> containerSurface
        }
    }

    val resolvedSolidColor = if (profile.isLowEndDevice) {
        targetSolidColor
    } else {
        val animated by animateColorAsState(
            targetValue = targetSolidColor,
            animationSpec = tween(420),
            label = "solidPlayerBackground"
        )
        animated
    }

    if (profile.isLowEndDevice ||
        currentStyle == BackgroundStyles.OFF ||
        currentStyle == BackgroundStyles.SOLID_DYNAMIC
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(resolvedSolidColor)
        ) {
            content()
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(resolvedSolidColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(expandProgress)
        ) {
            when (currentStyle) {
                BackgroundStyles.BLURRED -> {
                    BlurredBackground(
                        thumbnailUrl = thumbnailUrl,
                        cacheKey = thumbnailCacheKey,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    ThemedLottieBackground(
                        animationNumber = currentStyle,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        content()
    }
}
