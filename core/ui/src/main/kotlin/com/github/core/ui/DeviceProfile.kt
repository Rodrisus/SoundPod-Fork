package com.github.core.ui

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class DeviceProfile(
    val isHuaweiY6II: Boolean,
    val isLowEndDevice: Boolean,
    val isCompactScreen: Boolean,
    val horizontalPadding: Dp,
    val sectionSpacing: Dp,
    val topBarHeight: Dp,
    val bottomBarHeight: Dp,
    val miniPlayerHeight: Dp,
    val cardCornerRadius: Dp,
    val pillCornerRadius: Dp,
    val thumbnailCornerRadius: Dp,
    val playerArtMaxFraction: Float,
    val enableBlur: Boolean,
    val enableLottie: Boolean,
    val enableShimmer: Boolean,
    val enableHeavyAnimations: Boolean,
    val enableImageCrossfade: Boolean,
    val imageMemoryCachePercent: Double,
    val imageDiskCacheBytes: Long,
    val maxBitmapDecodePx: Int,
) {
    companion object {
        val Standard = DeviceProfile(
            isHuaweiY6II = false,
            isLowEndDevice = false,
            isCompactScreen = false,
            horizontalPadding = 16.dp,
            sectionSpacing = 18.dp,
            topBarHeight = 64.dp,
            bottomBarHeight = 76.dp,
            miniPlayerHeight = 64.dp,
            cardCornerRadius = 28.dp,
            pillCornerRadius = 50.dp,
            thumbnailCornerRadius = 18.dp,
            playerArtMaxFraction = 0.44f,
            enableBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            enableLottie = true,
            enableShimmer = true,
            enableHeavyAnimations = true,
            enableImageCrossfade = true,
            imageMemoryCachePercent = 0.22,
            imageDiskCacheBytes = 128L * 1024L * 1024L,
            maxBitmapDecodePx = 1024,
        )

        val HuaweiY6II = DeviceProfile(
            isHuaweiY6II = true,
            isLowEndDevice = true,
            isCompactScreen = true,
            horizontalPadding = 10.dp,
            sectionSpacing = 12.dp,
            topBarHeight = 52.dp,
            bottomBarHeight = 60.dp,
            miniPlayerHeight = 56.dp,
            cardCornerRadius = 20.dp,
            pillCornerRadius = 48.dp,
            thumbnailCornerRadius = 14.dp,
            playerArtMaxFraction = 0.34f,
            enableBlur = false,
            enableLottie = false,
            enableShimmer = false,
            enableHeavyAnimations = false,
            enableImageCrossfade = false,
            imageMemoryCachePercent = 0.12,
            imageDiskCacheBytes = 64L * 1024L * 1024L,
            maxBitmapDecodePx = 480,
        )

        @Volatile
        private var cached: DeviceProfile? = null

        fun detect(context: Context): DeviceProfile {
            cached?.let { return it }

            val manufacturer = Build.MANUFACTURER.orEmpty().uppercase()
            val brand = Build.BRAND.orEmpty().uppercase()
            val model = Build.MODEL.orEmpty().uppercase()
            val device = Build.DEVICE.orEmpty().uppercase()
            val product = Build.PRODUCT.orEmpty().uppercase()
            val hardware = Build.HARDWARE.orEmpty().uppercase()

            val y6iiTokens = listOf(
                "CAM-L21", "CAM-L23", "CAM-L03", "CAM-L32",
                "CAM-AL00", "CAM-TL00", "CAM-UL00",
                "Y6 II", "Y6II", "HWCAM", "HW-CAM", "HONOR 5A"
            )

            val combined = "$manufacturer $brand $model $device $product $hardware"
            val isHuaweiBrand = manufacturer.contains("HUAWEI") || brand.contains("HUAWEI") || brand.contains("HONOR")
            val isY6IIModel = y6iiTokens.any { combined.contains(it) } ||
                (isHuaweiBrand && (device.startsWith("CAM") || model.startsWith("CAM-")))

            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(memInfo)

            val totalMem = memInfo.totalMem
            val isLowRamFlag = activityManager?.isLowRamDevice == true
            val isLowMem = totalMem in 1L..2_700_000_000L
            val isOldSdk = Build.VERSION.SDK_INT <= Build.VERSION_CODES.N

            val metrics = context.resources.displayMetrics
            val widthPx = minOf(metrics.widthPixels, metrics.heightPixels)
            val heightPx = maxOf(metrics.widthPixels, metrics.heightPixels)
            val isHd720p = widthPx <= 720 && heightPx <= 1280
            val isY6IIHeuristic = isHuaweiBrand && isHd720p && isOldSdk && isLowMem

            val isExactY6II = isY6IIModel || isY6IIHeuristic
            val isLowEnd = isExactY6II || isLowRamFlag || isLowMem || isOldSdk

            val profile = when {
                isExactY6II -> HuaweiY6II
                isLowEnd -> HuaweiY6II.copy(
                    isHuaweiY6II = false,
                    isCompactScreen = isHd720p,
                    horizontalPadding = if (isHd720p) 12.dp else 14.dp,
                    topBarHeight = if (isHd720p) 56.dp else 60.dp,
                    bottomBarHeight = if (isHd720p) 64.dp else 70.dp,
                    miniPlayerHeight = if (isHd720p) 56.dp else 60.dp,
                )
                else -> Standard
            }

            cached = profile
            return profile
        }
    }
}

val LocalDeviceProfile = staticCompositionLocalOf { DeviceProfile.Standard }
