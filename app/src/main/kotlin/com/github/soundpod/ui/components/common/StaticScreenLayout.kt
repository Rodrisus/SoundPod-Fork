package com.github.soundpod.ui.components.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.core.ui.LocalDeviceProfile
import com.github.soundpod.LocalPlayerPadding
import com.github.soundpod.R
import com.github.soundpod.ui.components.CustomDropdownMenu
import com.github.soundpod.ui.components.CustomDropdownMenuScope

@Composable
fun StaticScreenLayout(
    title: String,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    description: String? = null,
    onBackClick: () -> Unit,
    scrollable: Boolean = true,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    backIcon: Int = R.drawable.arrow_back,
    horizontalPadding: Dp? = null,
    actions: @Composable RowScope.() -> Unit = {},
    dropDownMenuContent: @Composable (CustomDropdownMenuScope.(dismissMenu: () -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    StaticScreenLayout(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        titleColor = titleColor,
        onBackClick = onBackClick,
        scrollable = scrollable,
        shape = shape,
        backIcon = backIcon,
        horizontalPadding = horizontalPadding,
        actions = actions,
        dropDownMenuContent = dropDownMenuContent,
        content = content
    )
}

@Composable
fun StaticScreenLayout(
    title: @Composable (() -> Unit)? = null,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    onBackClick: (() -> Unit)? = null,
    scrollable: Boolean = true,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    backIcon: Int = R.drawable.arrow_back,
    horizontalPadding: Dp? = null,
    actionsHorizontalPadding: Dp = 0.dp,
    actions: @Composable RowScope.() -> Unit = {},
    dropDownMenuContent: @Composable (CustomDropdownMenuScope.(dismissMenu: () -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val profile = LocalDeviceProfile.current
    val playerPadding = LocalPlayerPadding.current
    val resolvedHorizontalPadding = horizontalPadding ?: profile.horizontalPadding
    val scrollState = rememberScrollState()
    var showDropDown by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                expandedHeight = profile.topBarHeight,
                title = { title?.invoke() },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                painter = painterResource(backIcon),
                                contentDescription = stringResource(id = R.string.back),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(horizontal = actionsHorizontalPadding),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions()

                        if (dropDownMenuContent != null) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                IconButton(onClick = { showDropDown = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "More Options",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                CustomDropdownMenu(
                                    expanded = showDropDown,
                                    onDismissRequest = { showDropDown = false }
                                ) {
                                    dropDownMenuContent { showDropDown = false }
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = titleColor
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + if (scrollable) playerPadding else 0.dp
                )
                .padding(horizontal = resolvedHorizontalPadding)
                .clip(shape)
                .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier)
        ) {
            content()
        }
    }
}
