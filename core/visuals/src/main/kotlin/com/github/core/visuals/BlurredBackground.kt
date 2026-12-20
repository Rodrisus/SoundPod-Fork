package com.github.core.visuals

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.github.core.ui.LocalAppearance
import com.github.core.ui.LocalDeviceProfile

@Composable
fun BlurredBackground(
    thumbnailUrl: String?,
    modifier: Modifier = Modifier,
    cacheKey: String? = null,
) {
    val profile = LocalDeviceProfile.current
    val (colorPalette) = LocalAppearance.current

    if (!profile.enableBlur) {
        // Lightweight M3 Expressive tonal wash for Android 6.0 / Huawei Y6 II (0 GPU blur cost)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to colorPalette.accent.copy(alpha = if (colorPalette.isDark) 0.28f else 0.18f),
                        0.55f to colorPalette.background1,
                        1f to colorPalette.background0
                    )
                )
        )
        return
    }

    AnimatedContent(
        targetState = thumbnailUrl to cacheKey,
        transitionSpec = {
            fadeIn(animationSpec = tween(700)) togetherWith
                fadeOut(animationSpec = tween(700))
        },
        label = "BlurredBackgroundTransition",
        modifier = modifier.fillMaxSize()
    ) { state ->
        val targetUrl = state.first
        val targetCacheKey = state.second
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(targetUrl)
                .apply {
                    if (!targetCacheKey.isNullOrBlank() &&
                        targetUrl != null &&
                        (targetUrl.startsWith("http://") || targetUrl.startsWith("https://"))
                    ) {
                        diskCacheKey(targetCacheKey)
                        memoryCacheKey(targetCacheKey)
                    }
                }
                .size(128)
                .crossfade(profile.enableImageCrossfade)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(80.dp)
                .alpha(0.45f),
            contentScale = ContentScale.Crop
        )
    }
}
