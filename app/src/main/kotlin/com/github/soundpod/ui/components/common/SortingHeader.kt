package com.github.soundpod.ui.components.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.soundpod.R
import com.github.soundpod.models.SortBy
import com.github.soundpod.ui.components.CustomDropdownMenu
import com.github.soundpod.ui.screens.settings.SettingRow

@Composable
fun <T : SortBy> SortingHeader(
    sortBy: T,
    changeSortBy: (T) -> Unit,
    sortByEntries: List<T>,
    onPlayClick: (() -> Unit)? = null,
    onShuffleClick: (() -> Unit)? = null
) {
    var isSorting by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingRow(
            icon = IconSource.Icon(painterResource(id = R.drawable.sorting)),
            title = stringResource(id = sortBy.text),
            onClick = { isSorting = true },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(shape = RoundedCornerShape(18.dp)),
            fillMaxWidth = false,
            padding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        )

        Spacer(modifier = Modifier.weight(1f))
        if (onPlayClick != null) {
            ActionButton(
                icon = Icons.Rounded.PlayArrow,
                contentDescription = stringResource(id = R.string.play_all),
                onClick = onPlayClick
            )
        }
        if (onPlayClick != null && onShuffleClick != null) {
            Spacer(modifier = Modifier.width(6.dp))
        }

        if (onShuffleClick != null) {
            ActionButton(
                icon = Icons.Rounded.Shuffle,
                contentDescription = stringResource(id = R.string.shuffle),
                onClick = onShuffleClick
            )
        }

        CustomDropdownMenu(
            expanded = isSorting,
            onDismissRequest = { isSorting = false },
            topPadding = 0.dp
        ) {
            sortByEntries.forEach { entry ->
                val isSelected = sortBy == entry
                val itemColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
                DropdownMenuItem(
                    text = {
                        Text(text = stringResource(id = entry.text))
                    },
                    colors = MenuDefaults.itemColors(
                        textColor = itemColor,
                        leadingIconColor = itemColor,
                        trailingContentColor = MaterialTheme.colorScheme.primary,
                    ),
                    onClick = {
                        isSorting = false
                        changeSortBy(entry)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = stringResource(id = entry.text)
                        )
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}