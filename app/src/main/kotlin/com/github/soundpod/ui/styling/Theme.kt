package com.github.soundpod.ui.styling

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.core.ui.BuiltInFontFamily.GoogleSansFlex
import com.github.core.ui.ColorMode
import com.github.core.ui.ColorSource
import com.github.core.ui.Darkness
import com.github.core.ui.DeviceProfile
import com.github.core.ui.LocalAppearance
import com.github.core.ui.LocalDeviceProfile
import com.github.core.ui.appearance
import com.github.soundpod.enums.AccentColorMode
import com.github.soundpod.utils.accentColorModeKey
import com.github.soundpod.utils.customAccentColorKey
import com.github.soundpod.utils.defaultAccentColorArgb
import com.github.soundpod.utils.rememberPreference

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val CompactExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
private fun animatedScheme(target: ColorScheme, animate: Boolean): ColorScheme {
    if (!animate) return target
    val spec = tween<Color>(durationMillis = 420)
    val primary by animateColorAsState(target.primary, spec, label = "primary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "onPrimary")
    val primaryContainer by animateColorAsState(target.primaryContainer, spec, label = "primaryContainer")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, spec, label = "onPrimaryContainer")
    val secondary by animateColorAsState(target.secondary, spec, label = "secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, spec, label = "secondaryContainer")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, spec, label = "onSecondaryContainer")
    val tertiary by animateColorAsState(target.tertiary, spec, label = "tertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, spec, label = "tertiaryContainer")
    val background by animateColorAsState(target.background, spec, label = "background")
    val onBackground by animateColorAsState(target.onBackground, spec, label = "onBackground")
    val surface by animateColorAsState(target.surface, spec, label = "surface")
    val onSurface by animateColorAsState(target.onSurface, spec, label = "onSurface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, spec, label = "surfaceVariant")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, spec, label = "onSurfaceVariant")
    val surfaceContainerLowest by animateColorAsState(target.surfaceContainerLowest, spec, label = "surfaceContainerLowest")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, spec, label = "surfaceContainerLow")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, spec, label = "surfaceContainer")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, spec, label = "surfaceContainerHigh")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, spec, label = "surfaceContainerHighest")
    val outlineVariant by animateColorAsState(target.outlineVariant, spec, label = "outlineVariant")

    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        tertiaryContainer = tertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outlineVariant = outlineVariant,
    )
}

@Composable
fun AppTheme(
    usePureBlack: Boolean = false,
    useMaterialNeutral: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val deviceProfile = remember(context) { DeviceProfile.detect(context) }

    val accentMode by rememberPreference(accentColorModeKey, AccentColorMode.Dynamic)
    val customAccentColor by rememberPreference(customAccentColorKey, defaultAccentColorArgb)
    val albumSeedColor by AlbumThemeController.seedColor.collectAsState()

    val effectiveMode = if (
        accentMode == AccentColorMode.System &&
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S
    ) {
        AccentColorMode.Dynamic
    } else {
        accentMode
    }

    val targetColorScheme = remember(
        effectiveMode,
        albumSeedColor,
        customAccentColor,
        darkTheme,
        usePureBlack,
        useMaterialNeutral,
        dynamicColor,
        context
    ) {
        when {
            effectiveMode == AccentColorMode.Dynamic -> buildExpressiveDynamicColorScheme(
                seedColor = albumSeedColor,
                darkTheme = darkTheme,
                usePureBlack = usePureBlack,
                neutralTint = useMaterialNeutral
            )

            effectiveMode == AccentColorMode.System && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            effectiveMode == AccentColorMode.Custom -> {
                val seed = if (customAccentColor == defaultAccentColorArgb) {
                    Color(0xFF5E45E0)
                } else {
                    Color(customAccentColor)
                }
                buildExpressiveDynamicColorScheme(
                    seedColor = seed,
                    darkTheme = darkTheme,
                    usePureBlack = usePureBlack,
                    neutralTint = useMaterialNeutral
                )
            }

            effectiveMode == AccentColorMode.Off -> buildExpressiveDynamicColorScheme(
                seedColor = null,
                darkTheme = darkTheme,
                usePureBlack = usePureBlack,
                neutralTint = true
            )

            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            else -> buildExpressiveDynamicColorScheme(
                seedColor = albumSeedColor,
                darkTheme = darkTheme,
                usePureBlack = usePureBlack,
                neutralTint = useMaterialNeutral
            )
        }
    }

    val resolvedColorScheme = animatedScheme(
        target = targetColorScheme,
        animate = !deviceProfile.isLowEndDevice
    )

    val baseAppearance = appearance(
        source = ColorSource.Default,
        mode = if (darkTheme) ColorMode.Dark else ColorMode.Light,
        darkness = if (usePureBlack && darkTheme) Darkness.AMOLED else Darkness.Normal,
        materialAccentColor = resolvedColorScheme.primary,
        sampleBitmap = null,
        fontFamily = GoogleSansFlex,
        applyFontPadding = false,
        thumbnailRoundness = deviceProfile.thumbnailCornerRadius
    )

    val appearance = remember(baseAppearance, resolvedColorScheme, effectiveMode) {
        val accentColor = if (effectiveMode == AccentColorMode.Off) {
            resolvedColorScheme.onBackground
        } else {
            resolvedColorScheme.primary
        }
        val onAccentColor = if (accentColor.luminance() > 0.52f) {
            Color(0xFF14121A)
        } else {
            Color.White
        }
        baseAppearance.copy(
            colorPalette = baseAppearance.colorPalette.copy(
                background0 = resolvedColorScheme.background,
                background1 = resolvedColorScheme.surfaceContainerLow,
                background2 = resolvedColorScheme.surfaceContainer,
                iconColor = resolvedColorScheme.onBackground,
                text = resolvedColorScheme.onBackground,
                textSecondary = resolvedColorScheme.onSurfaceVariant,
                textDisabled = resolvedColorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                accent = accentColor,
                onAccent = onAccentColor,
                isDefault = false,
                isDark = darkTheme
            )
        )
    }

    CompositionLocalProvider(
        LocalDeviceProfile provides deviceProfile,
        LocalAppearance provides appearance,
    ) {
        MaterialTheme(
            colorScheme = resolvedColorScheme,
            typography = Typography,
            shapes = if (deviceProfile.isCompactScreen) CompactExpressiveShapes else ExpressiveShapes,
            content = content
        )
    }
}
