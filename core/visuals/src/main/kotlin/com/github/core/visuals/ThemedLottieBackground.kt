@file:Suppress("DEPRECATION")

package com.github.core.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.github.core.ui.LocalAppearance
import com.github.core.ui.LocalDeviceProfile

@Composable
fun ThemedLottieBackground(
    animationNumber: Int,
    modifier: Modifier = Modifier
) {
    val (colorPalette) = LocalAppearance.current
    val profile = LocalDeviceProfile.current

    if (!profile.enableLottie) {
        // Lightweight static expressive backdrop for Huawei Y6 II / low-end hardware
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to colorPalette.accent.copy(alpha = if (colorPalette.isDark) 0.24f else 0.14f),
                        0.6f to colorPalette.background2,
                        1f to colorPalette.background0
                    )
                )
        )
        return
    }

    val compositionResult = rememberLottieComposition(
        LottieCompositionSpec.Asset("lottie/bg$animationNumber.lottie")
    )

    val progress = animateLottieCompositionAsState(
        composition = compositionResult.value,
        iterations = LottieConstants.IterateForever
    )

    compositionResult.value?.let { composition ->
        LottieAnimation(
            composition = composition,
            progress = { progress.value },
            modifier = modifier
                .background(colorPalette.background3)
                .alpha(0.5f),
            contentScale = ContentScale.Crop
        )
    }
}
