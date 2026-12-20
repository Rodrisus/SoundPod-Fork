package com.github.soundpod.ui.components.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.core.ui.LocalDeviceProfile

@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    elevation: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val profile = LocalDeviceProfile.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = color,
        shadowElevation = if (profile.isLowEndDevice) 0.dp else elevation
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}
