package com.github.soundpod.ui.styling

import android.content.Context
import android.util.LruCache
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.media3.common.MediaItem
import androidx.palette.graphics.Palette
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Scale
import coil3.toBitmap
import com.github.soundpod.utils.ThumbnailCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

object AlbumThemeController {
    private val cache = LruCache<String, Color>(48)

    private val _seedColor = MutableStateFlow<Color?>(null)
    val seedColor: StateFlow<Color?> = _seedColor.asStateFlow()

    private val _currentKey = MutableStateFlow<String?>(null)

    suspend fun updateFromMediaItem(context: Context, mediaItem: MediaItem?) {
        if (mediaItem == null) {
            _currentKey.value = null
            _seedColor.value = null
            return
        }

        val mediaId = mediaItem.mediaId
        val metadata = mediaItem.mediaMetadata
        val artworkUrl = metadata.artworkUri?.toString()?.takeIf { it.isNotBlank() }
            ?: metadata.extras?.getString("artwork_url")?.takeIf { it.isNotBlank() }

        if (artworkUrl.isNullOrBlank()) {
            _currentKey.value = mediaId
            _seedColor.value = null
            return
        }

        val cacheKey = "$mediaId|$artworkUrl"
        if (_currentKey.value == cacheKey && _seedColor.value != null) return
        _currentKey.value = cacheKey

        cache.get(cacheKey)?.let { cached ->
            _seedColor.value = cached
            return
        }

        val extracted = extractSeedColor(context, artworkUrl, mediaId)
        if (extracted != null) {
            cache.put(cacheKey, extracted)
        }
        if (_currentKey.value == cacheKey) {
            _seedColor.value = extracted
        }
    }

    private suspend fun extractSeedColor(
        context: Context,
        artworkUrl: String,
        mediaId: String
    ): Color? = withContext(Dispatchers.IO) {
        val songCacheKey = mediaId.takeIf { it.isNotBlank() }?.let(ThumbnailCache::songKey)
        val request = ImageRequest.Builder(context)
            .data(artworkUrl)
            .apply {
                if (!songCacheKey.isNullOrBlank() &&
                    (artworkUrl.startsWith("http://") || artworkUrl.startsWith("https://"))
                ) {
                    diskCacheKey(songCacheKey)
                    memoryCacheKey(songCacheKey)
                }
            }
            .size(96)
            .scale(Scale.FIT)
            .allowHardware(false)
            .build()

        val bitmap = runCatching {
            context.imageLoader.execute(request).image?.toBitmap()
        }.getOrNull() ?: return@withContext null

        withContext(Dispatchers.Default) {
            val palette = Palette.from(bitmap).maximumColorCount(12).generate()
            val swatches = listOfNotNull(
                palette.vibrantSwatch,
                palette.lightVibrantSwatch,
                palette.darkVibrantSwatch,
                palette.dominantSwatch,
                palette.mutedSwatch
            ) + palette.swatches

            val picked = swatches
                .filter { swatch ->
                    val hsl = swatch.hsl
                    hsl[1] >= 0.16f && hsl[2] in 0.18f..0.85f
                }
                .maxByOrNull { swatch ->
                    val hsl = swatch.hsl
                    (hsl[1] * 1.6f) + (swatch.population.toFloat() / 6000f).coerceAtMost(0.6f)
                }
                ?: palette.vibrantSwatch
                ?: palette.dominantSwatch
                ?: palette.swatches.firstOrNull()

            picked?.let { Color(it.rgb) }
        }
    }
}

private fun hslColor(hue: Float, saturation: Float, lightness: Float): Color {
    val hsl = floatArrayOf(
        ((hue % 360f) + 360f) % 360f,
        saturation.coerceIn(0f, 1f),
        lightness.coerceIn(0f, 1f)
    )
    return Color(ColorUtils.HSLToColor(hsl))
}

/**
 * Generates an M3 Expressive tonal ColorScheme with a **solid adapted background**
 * derived from [seedColor] (no gradients, high legibility in both light and dark modes).
 */
fun buildExpressiveDynamicColorScheme(
    seedColor: Color?,
    darkTheme: Boolean,
    usePureBlack: Boolean,
    neutralTint: Boolean = false
): ColorScheme {
    val rawHsl = FloatArray(3)
    val baseColor = seedColor ?: Color(0xFF5E45E0)
    ColorUtils.colorToHSL(baseColor.toArgb(), rawHsl)

    val hue = rawHsl[0]
    val rawSat = rawHsl[1]
    val accentSat = if (neutralTint) 0.10f else rawSat.coerceIn(0.45f, 0.84f)
    val surfaceSat = if (neutralTint) 0.04f else (rawSat * 0.42f).coerceIn(0.14f, 0.28f)
    val tertiaryHue = (hue + 38f) % 360f
    val secondaryHue = (hue + 14f) % 360f

    if (darkTheme) {
        val primary = hslColor(hue, accentSat.coerceIn(0.54f, 0.84f), 0.77f)
        val onPrimary = hslColor(hue, accentSat.coerceAtMost(0.68f), 0.13f)
        val primaryContainer = hslColor(hue, accentSat.coerceIn(0.44f, 0.70f), 0.27f)
        val onPrimaryContainer = hslColor(hue, accentSat.coerceAtMost(0.60f), 0.92f)

        val secondary = hslColor(secondaryHue, (surfaceSat * 1.4f).coerceIn(0.24f, 0.42f), 0.76f)
        val onSecondary = hslColor(secondaryHue, 0.30f, 0.16f)
        val secondaryContainer = hslColor(secondaryHue, (surfaceSat * 1.35f).coerceIn(0.22f, 0.40f), 0.24f)
        val onSecondaryContainer = hslColor(secondaryHue, 0.35f, 0.90f)

        val tertiary = hslColor(tertiaryHue, accentSat.coerceIn(0.45f, 0.75f), 0.79f)
        val onTertiary = hslColor(tertiaryHue, 0.50f, 0.14f)
        val tertiaryContainer = hslColor(tertiaryHue, accentSat.coerceIn(0.36f, 0.62f), 0.26f)
        val onTertiaryContainer = hslColor(tertiaryHue, 0.50f, 0.92f)

        val bg = if (usePureBlack) Color.Black else hslColor(hue, surfaceSat, 0.085f)
        val low = if (usePureBlack) hslColor(hue, surfaceSat * 0.6f, 0.055f) else hslColor(hue, surfaceSat, 0.115f)
        val container = hslColor(hue, surfaceSat * 1.05f, if (usePureBlack) 0.09f else 0.145f)
        val high = hslColor(hue, surfaceSat * 1.1f, if (usePureBlack) 0.13f else 0.185f)
        val highest = hslColor(hue, surfaceSat * 1.15f, if (usePureBlack) 0.17f else 0.23f)

        return darkColorScheme(
            primary = primary,
            onPrimary = if (primary.luminance() > 0.55f) onPrimary else Color.White,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = bg,
            onBackground = hslColor(hue, 0.14f, 0.93f),
            surface = bg,
            onSurface = hslColor(hue, 0.14f, 0.93f),
            surfaceVariant = hslColor(hue, surfaceSat, 0.18f),
            onSurfaceVariant = hslColor(hue, 0.16f, 0.74f),
            surfaceContainerLowest = if (usePureBlack) Color.Black else hslColor(hue, surfaceSat, 0.055f),
            surfaceContainerLow = low,
            surfaceContainer = container,
            surfaceContainerHigh = high,
            surfaceContainerHighest = highest,
            outline = hslColor(hue, surfaceSat, 0.42f),
            outlineVariant = hslColor(hue, surfaceSat, 0.25f),
        )
    } else {
        val primary = hslColor(hue, accentSat.coerceIn(0.56f, 0.84f), 0.39f)
        val onPrimary = Color.White
        val primaryContainer = hslColor(hue, accentSat.coerceIn(0.46f, 0.76f), 0.88f)
        val onPrimaryContainer = hslColor(hue, accentSat.coerceAtMost(0.72f), 0.14f)

        val secondary = hslColor(secondaryHue, (surfaceSat * 1.4f).coerceIn(0.24f, 0.44f), 0.42f)
        val onSecondary = Color.White
        val secondaryContainer = hslColor(secondaryHue, (surfaceSat * 1.3f).coerceIn(0.24f, 0.44f), 0.89f)
        val onSecondaryContainer = hslColor(secondaryHue, 0.34f, 0.16f)

        val tertiary = hslColor(tertiaryHue, accentSat.coerceIn(0.46f, 0.76f), 0.41f)
        val onTertiary = Color.White
        val tertiaryContainer = hslColor(tertiaryHue, accentSat.coerceIn(0.42f, 0.70f), 0.89f)
        val onTertiaryContainer = hslColor(tertiaryHue, 0.46f, 0.15f)

        val bg = hslColor(hue, surfaceSat.coerceIn(0.16f, 0.28f), 0.955f)
        val low = hslColor(hue, surfaceSat, 0.93f)
        val container = hslColor(hue, surfaceSat * 1.05f, 0.905f)
        val high = hslColor(hue, surfaceSat * 1.1f, 0.875f)
        val highest = hslColor(hue, surfaceSat * 1.15f, 0.845f)

        return lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = bg,
            onBackground = hslColor(hue, 0.18f, 0.11f),
            surface = bg,
            onSurface = hslColor(hue, 0.18f, 0.11f),
            surfaceVariant = hslColor(hue, surfaceSat, 0.89f),
            onSurfaceVariant = hslColor(hue, 0.16f, 0.36f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = low,
            surfaceContainer = container,
            surfaceContainerHigh = high,
            surfaceContainerHighest = highest,
            outline = hslColor(hue, surfaceSat, 0.54f),
            outlineVariant = hslColor(hue, surfaceSat, 0.80f),
        )
    }
}
