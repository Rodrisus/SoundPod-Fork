package com.github.soundpod.ui.screens.player.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.github.core.ui.LocalDeviceProfile
import com.github.soundpod.R
import com.github.soundpod.ui.styling.GoogleSansFlexFont
import com.github.soundpod.utils.verticalFadingEdge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun UnsyncedLyricsList(
    text: String,
    player: Player?,
    modifier: Modifier = Modifier,
    durationMs: Long? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    textAlign: TextAlign = TextAlign.Center,
) {
    val profile = LocalDeviceProfile.current

    key(text) {
        val lines = remember(text) {
            text.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toList()
        }
        val lazyListState = rememberLazyListState()

        var positionMs by remember(player) {
            mutableLongStateOf(player?.currentPosition?.coerceAtLeast(0L) ?: 0L)
        }
        var resolvedDurationMs by remember(player, durationMs) {
            mutableLongStateOf(
                player?.duration?.takeIf { it > 0L }
                    ?: durationMs?.takeIf { it > 0L }
                    ?: 0L
            )
        }
        var discontinuitySignal by remember(player) { mutableIntStateOf(0) }

        LaunchedEffect(durationMs) {
            val paramDuration = durationMs?.takeIf { it > 0L }
            if (paramDuration != null && resolvedDurationMs <= 0L) {
                resolvedDurationMs = paramDuration
            }
        }

        DisposableEffect(player) {
            if (player == null) return@DisposableEffect onDispose {}
            positionMs = player.currentPosition.coerceAtLeast(0L)
            player.duration.takeIf { it > 0L }?.let { resolvedDurationMs = it }
            val listener = object : Player.Listener {
                override fun onPositionDiscontinuity(
                    oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo,
                    reason: Int
                ) {
                    positionMs = player.currentPosition.coerceAtLeast(0L)
                    player.duration.takeIf { it > 0L }?.let { resolvedDurationMs = it }
                    discontinuitySignal++
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    positionMs = player.currentPosition.coerceAtLeast(0L)
                    player.duration.takeIf { it > 0L }?.let { resolvedDurationMs = it }
                    discontinuitySignal++
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    positionMs = player.currentPosition.coerceAtLeast(0L)
                    player.duration.takeIf { it > 0L }?.let { resolvedDurationMs = it }
                    discontinuitySignal++
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    positionMs = player.currentPosition.coerceAtLeast(0L)
                    player.duration.takeIf { it > 0L }?.let { resolvedDurationMs = it }
                    discontinuitySignal++
                }

                override fun onEvents(player: Player, events: Player.Events) {
                    val updatedDuration = player.duration.takeIf { it > 0L }
                    if (updatedDuration != null && updatedDuration != resolvedDurationMs) {
                        resolvedDurationMs = updatedDuration
                    }
                }
            }
            player.addListener(listener)
            onDispose { player.removeListener(listener) }
        }

        LaunchedEffect(player, discontinuitySignal) {
            if (player == null) return@LaunchedEffect
            while (isActive) {
                positionMs = player.currentPosition.coerceAtLeast(0L)
                val updatedDuration = player.duration.takeIf { it > 0L }
                if (updatedDuration != null && updatedDuration != resolvedDurationMs) {
                    resolvedDurationMs = updatedDuration
                }
                delay(if (player.isPlaying) 120.milliseconds else 250.milliseconds)
            }
        }

        val estimatedActiveIndex by remember(lines) {
            derivedStateOf {
                if (lines.isEmpty() || resolvedDurationMs <= 0L) return@derivedStateOf 0
                val introMs = (resolvedDurationMs * 0.04f).toLong().coerceAtMost(7_000L)
                val outroMs = (resolvedDurationMs * 0.04f).toLong().coerceAtMost(6_000L)
                val activeMs = (resolvedDurationMs - introMs - outroMs).coerceAtLeast(1L)
                val progress = ((positionMs - introMs).toFloat() / activeMs.toFloat()).coerceIn(0f, 1f)
                (progress * lines.lastIndex).toInt().coerceIn(0, lines.lastIndex)
            }
        }

        var isUserDragging by remember { mutableStateOf(false) }
        var userScrolledRecently by remember { mutableStateOf(false) }
        var hasInitialPositioned by remember { mutableStateOf(false) }

        LaunchedEffect(lazyListState) {
            lazyListState.interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is DragInteraction.Start -> {
                        isUserDragging = true
                        userScrolledRecently = true
                    }
                    is DragInteraction.Stop, is DragInteraction.Cancel -> {
                        isUserDragging = false
                    }
                }
            }
        }

        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput && available.y != 0f) {
                        userScrolledRecently = true
                    }
                    return Offset.Zero
                }
            }
        }

        LaunchedEffect(userScrolledRecently, isUserDragging, lazyListState.isScrollInProgress) {
            if (userScrolledRecently && !isUserDragging && !lazyListState.isScrollInProgress) {
                delay(3000.milliseconds)
                userScrolledRecently = false
            }
        }

        val density = LocalDensity.current
        LaunchedEffect(estimatedActiveIndex, lines, userScrolledRecently, resolvedDurationMs, discontinuitySignal) {
            if (lines.isEmpty() || userScrolledRecently || resolvedDurationMs <= 0L) {
                return@LaunchedEffect
            }
            if (lazyListState.layoutInfo.viewportSize.height <= 0) {
                snapshotFlow { lazyListState.layoutInfo.viewportSize.height }.first { it > 0 }
            }

            val halfItemPx = with(density) { 24.dp.roundToPx() }
            fun computeCenterDelta(): Float? {
                val info = lazyListState.layoutInfo
                val item = info.visibleItemsInfo.firstOrNull { it.index == estimatedActiveIndex }
                    ?: return null
                val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
                val itemCenter = item.offset + (item.size / 2)
                return (itemCenter - viewportCenter).toFloat()
            }

            if (!hasInitialPositioned) {
                hasInitialPositioned = true
                val info = lazyListState.layoutInfo
                val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
                val initialDelta = computeCenterDelta()
                if (initialDelta != null) {
                    if (abs(initialDelta) > 1f) lazyListState.scrollBy(initialDelta)
                } else {
                    lazyListState.scrollToItem(
                        index = estimatedActiveIndex,
                        scrollOffset = halfItemPx - viewportCenter
                    )
                }
                return@LaunchedEffect
            }

            withFrameNanos {}
            val delta = computeCenterDelta()
            if (delta != null) {
                if (abs(delta) > 2f) {
                    lazyListState.animateScrollBy(
                        value = delta,
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                    )
                }
            } else {
                val info = lazyListState.layoutInfo
                val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
                lazyListState.animateScrollToItem(
                    index = estimatedActiveIndex,
                    scrollOffset = halfItemPx - viewportCenter
                )
            }
        }

        val activeBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.26f)
        val activeColor = MaterialTheme.colorScheme.onSurface
        val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
        val fontSize = if (profile.isCompactScreen) 18.sp else 20.sp
        val lineHeight = if (profile.isCompactScreen) 26.sp else 29.sp

        Column(modifier = modifier.fillMaxSize()) {
            Text(
                text = stringResource(R.string.lyrics_auto_scroll_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val halfViewportDp = (maxHeight / 2.2f).coerceAtLeast(48.dp)

                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(nestedScrollConnection)
                        .then(if (profile.isLowEndDevice) Modifier else Modifier.verticalFadingEdge()),
                    contentPadding = PaddingValues(
                        start = contentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                        end = contentPadding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                        top = halfViewportDp,
                        bottom = halfViewportDp
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (profile.isCompactScreen) 6.dp else 8.dp)
                ) {
                    itemsIndexed(
                        items = lines,
                        key = { index, _ -> index }
                    ) { index, line ->
                        val isActive = resolvedDurationMs > 0L && index == estimatedActiveIndex
                        val distance = abs(index - estimatedActiveIndex)
                        val color = when {
                            isActive -> activeColor
                            distance <= 2 -> inactiveColor.copy(alpha = 0.75f)
                            else -> inactiveColor.copy(alpha = 0.45f)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isActive) activeBg else Color.Transparent)
                                .clickable(enabled = player != null && resolvedDurationMs > 0L && lines.size > 1) {
                                    userScrolledRecently = false
                                    val introMs = (resolvedDurationMs * 0.04f).toLong().coerceAtMost(7_000L)
                                    val outroMs = (resolvedDurationMs * 0.04f).toLong().coerceAtMost(6_000L)
                                    val activeMs = (resolvedDurationMs - introMs - outroMs).coerceAtLeast(1L)
                                    val targetMs = introMs + ((index.toFloat() / lines.lastIndex) * activeMs).toLong()
                                    player?.seekTo(targetMs.coerceIn(0L, resolvedDurationMs))
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = line,
                                fontFamily = GoogleSansFlexFont,
                                color = color,
                                fontSize = fontSize,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                lineHeight = lineHeight,
                                textAlign = textAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = userScrolledRecently && resolvedDurationMs > 0L,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(200)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                ) {
                    Surface(
                        onClick = { userScrolledRecently = false },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        tonalElevation = if (profile.isLowEndDevice) 0.dp else 4.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.resync_lyrics),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
