package com.github.soundpod.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.soundpod.ui.components.ThemeSelectorDialog
import com.github.soundpod.ui.components.common.IconSource
import com.github.soundpod.ui.components.common.SettingsCard

@Composable
inline fun <reified T : Enum<T>> EnumValueSelectorSettingsEntry(
    title: String,
    selectedValue: T,
    crossinline onValueSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    icon: IconSource? = null,
    isEnabled: Boolean = true,
    crossinline valueText: @Composable (T) -> String = { it.name },
    noinline trailingContent: @Composable (() -> Unit)? = null,
) {
    ValueSelectorSettingsEntry(
        title = title,
        selectedValue = selectedValue,
        values = enumValues<T>().toList(),
        onValueSelected = onValueSelected,
        modifier = modifier,
        icon = icon,
        isEnabled = isEnabled,
        valueText = valueText,
        descriptionColor = MaterialTheme.colorScheme.primary,
        trailingContent = trailingContent,
    )
}
@Composable
inline fun <T> ValueSelectorSettingsEntry(
    title: String,
    selectedValue: T,
    values: List<T>,
    crossinline onValueSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    icon: IconSource? = null,
    isEnabled: Boolean = true,
    crossinline valueText: @Composable (T) -> String = { it.toString() },
    noinline trailingContent: @Composable (() -> Unit)? = null,
    descriptionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    var isShowingDialog by remember { mutableStateOf(false) }

    if (isShowingDialog) {
        ThemeSelectorDialog(
            title = title,
            selectedValue = selectedValue,
            values = values,
            onValueSelected = {
                onValueSelected(it)
            },
            onDismiss = { isShowingDialog = false },
            valueText = valueText
        )

    }

    SettingsColumn(
        modifier = modifier,
        icon = icon,
        title = title,
        description = valueText(selectedValue),
        descriptionColor = descriptionColor,
        onClick = { isShowingDialog = true },
        isEnabled = isEnabled,
        trailingContent = trailingContent,
    )
}

@Composable
inline fun <T> MultiSelectorSettingsEntry(
    title: String,
    selectedValues: Set<T>,
    values: List<T>,
    crossinline onConfirm: (Set<T>) -> Unit,
    icon: IconSource? = null,
    isEnabled: Boolean = true,
    crossinline valueText: @Composable (T) -> String = { it.toString() },
    noinline trailingContent: @Composable (() -> Unit)? = null,
    descriptionColor: Color = MaterialTheme.colorScheme.primary
) {
    var isShowingDialog by remember { mutableStateOf(false) }

    if (isShowingDialog) {
        com.github.soundpod.ui.components.MultiSelectorDialog(
            title = title,
            selectedValues = selectedValues,
            values = values,
            onConfirm = {
                onConfirm(it)
            },
            onDismiss = { isShowingDialog = false },
            valueText = valueText
        )
    }

    val description = StringBuilder()
    selectedValues.forEachIndexed { index, it ->
        description.append(valueText(it))
        if (index < selectedValues.size - 1) description.append(", ")
    }

    SettingsColumn(
        icon = icon,
        title = title,
        description = description.toString(),
        descriptionColor = descriptionColor,
        onClick = { isShowingDialog = true },
        isEnabled = isEnabled,
        trailingContent = trailingContent,
    )
}

@Composable
fun SettingsInformation(
    text: String,
) {
    Column(
        modifier = Modifier
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun SettingsProgress(
    text: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(CircleShape),
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}


@Composable
fun SettingRow(
    modifier: Modifier = Modifier,
    fillMaxWidth: Boolean = true,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(14.dp),
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    title: String,
    icon: IconSource? = null,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    showBadge: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .clickable(onClick = onClick)
            .padding(padding),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment
    ) {

        Box(contentAlignment = Alignment.TopEnd) {
            when (icon) {
                is IconSource.Vector -> Icon(
                    imageVector = icon.imageVector,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )

                is IconSource.Icon -> Icon(
                    painter = icon.painter,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )

                null -> {}
            }
            if (showBadge) {
                val badgeColor = MaterialTheme.colorScheme.tertiary
                androidx.compose.foundation.Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = badgeColor)
                }
            }
        }

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor
            )
        }
    }
}


@Composable
fun SettingsColumn(
    modifier: Modifier = Modifier,
    icon: IconSource? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    title: String,
    titleStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    titleAlignment: TextAlign = TextAlign.Start,
    description: String? = null,
    descriptionStyle: TextStyle = MaterialTheme.typography.bodySmall,
    descriptionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    descriptionAlignment: TextAlign = TextAlign.Start,
    onClick: (() -> Unit)? = null,
    onClickString: ((String) -> Unit)? = null,
    isEnabled: Boolean = true,
    trailingContent: @Composable (() -> Unit)? = null,
    showDivider: Boolean = false,
    verticalPadding: androidx.compose.ui.unit.Dp = 0.dp

) {
    val clickModifier = when {
        onClickString != null -> Modifier.clickable(
            enabled = isEnabled,
            onClick = { onClickString(title) }
        )
        onClick != null -> Modifier.clickable(
            enabled = isEnabled,
            onClick = onClick
        )
        else -> Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .padding(start = 16.dp, end = 16.dp)
            .padding(vertical = verticalPadding)
            .graphicsLayer { alpha = if (isEnabled) 1f else 0.5f },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(modifier = Modifier.width(14.dp))
        } else if (icon != null) {
            when (icon) {
                is IconSource.Vector -> Icon(
                    imageVector = icon.imageVector,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                is IconSource.Icon -> Icon(
                    painter = icon.painter,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = titleStyle,
                        color = titleColor,
                        textAlign = titleAlignment,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (description != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = descriptionStyle,
                            color = descriptionColor,
                            textAlign = descriptionAlignment,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                trailingContent?.invoke()
            }
            if (showDivider) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun SettingsAlertDialog(
    title: String,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
    alertMessage: String
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = alertMessage,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmClick
            ) {
                Text(
                    text = stringResource(android.R.string.ok),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text(
                    text = stringResource(android.R.string.cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}


@Composable
fun SettingsGroup(
    title: String? = null,
    content: @Composable () -> Unit = {}
) {
    if (title != null) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))

    SettingsCard {
        content()
    }
}