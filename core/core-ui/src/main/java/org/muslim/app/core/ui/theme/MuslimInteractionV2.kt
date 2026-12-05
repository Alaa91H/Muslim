@file:Suppress("LongParameterList")

package org.muslim.app.core.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.designsystem.MuslimSemanticTypography

/** Short option set for a single-choice segmented decision. */
@Composable
fun MuslimSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSegmentedControl(
        options = options,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Shared search field with one predictable clear affordance. */
@Composable
fun MuslimSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        shape = LiquidGlassShape(LiquidGlassTokens.SmallRadius),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = liquidGlassSurfaceFill(),
            unfocusedContainerColor = liquidGlassSurfaceFill(),
            focusedBorderColor = glassContent(),
            unfocusedBorderColor = glassControlBorder(),
            cursorColor = glassAccent(),
            focusedTextColor = glassContent(),
            unfocusedTextColor = glassContent(),
            focusedPlaceholderColor = glassMutedContent(),
            unfocusedPlaceholderColor = glassMutedContent(),
        ),
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = clearContentDescription,
                    )
                }
            }
        } else {
            null
        },
    )
}

data class MuslimFilterOption(
    val id: String,
    val label: String,
)

/** Horizontally scrollable filter row for longer optional filter sets. */
@Composable
fun MuslimFilterBar(
    options: List<MuslimFilterOption>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.ControlGap),
    ) {
        items(options, key = { it.id }) { option ->
            LiquidGlassChip(
                label = option.label,
                selected = option.id in selectedIds,
                onSelectedChange = { onToggle(option.id) },
            )
        }
    }
}

/**
 * The single dialog chrome: 26dp glass shape, an opaque popup fill and a
 * stronger control border. Dialogs sit above moving content, so they must not
 * inherit the 16% content-surface fill. Call sites own only their content and
 * actions.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    titleContentColor: Color = MaterialTheme.colorScheme.onSurface,
    textContentColor: Color = MaterialTheme.colorScheme.onSurface,
    iconContentColor: Color = MaterialTheme.colorScheme.onSurface,
    properties: DialogProperties = DialogProperties(),
) {
    val shape = RoundedCornerShape(LiquidGlassTokens.LargeRadius)
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier.border(1.dp, glassControlBorder(), shape),
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = shape,
        containerColor = liquidGlassPopupFill(),
        tonalElevation = 0.dp,
        titleContentColor = titleContentColor,
        textContentColor = textContentColor,
        iconContentColor = iconContentColor,
        properties = properties,
    )
}

/**
 * Glass chrome for an [ExposedDropdownMenuBoxScope] menu, so pickers share the
 * same popup fill, 26dp shape and 28% border as every other menu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExposedDropdownMenuBoxScope.GlassExposedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = RoundedCornerShape(LiquidGlassTokens.LargeRadius),
        containerColor = liquidGlassPopupFill(),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, glassBorder()),
        content = content,
    )
}

/** Shared modal sheet for secondary or advanced configuration. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuslimBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    scrollable: Boolean = false,
    fillHeight: Boolean = false,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.border(
            1.dp,
            glassBorder(),
            RoundedCornerShape(LiquidGlassTokens.LargeRadius),
        ),
        sheetState = sheetState,
        containerColor = liquidGlassPopupFill(),
        contentColor = glassContent(),
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(LiquidGlassTokens.LargeRadius),
        scrimColor = glassScrim(),
        dragHandle = { BottomSheetDefaults.DragHandle(color = glassMutedContent()) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight(0.92f) else Modifier)
                .navigationBarsPadding()
                .padding(
                    start = IslamicSpacing.PageHorizontal,
                    end = IslamicSpacing.PageHorizontal,
                    bottom = IslamicSpacing.Large,
                ),
            verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
        ) {
            title?.takeIf(String::isNotBlank)?.let { text ->
                Text(
                    text = text,
                    style = MuslimSemanticTypography.SectionTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (footer != null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        content()
                    }
                }
                footer()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                    verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
                ) {
                    content()
                }
            }
        }
    }
}

data class MuslimActionItem(
    val id: String,
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** Contextual action list used instead of permanently exposing secondary actions. */
@Composable
fun MuslimActionSheet(
    actions: List<MuslimActionItem>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    MuslimBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
        title = title,
        scrollable = true,
    ) {
        actions.forEach { action ->
            MuslimSettingsItem(
                title = action.label,
                icon = action.icon,
                enabled = action.enabled,
                onClick = {
                    onDismiss()
                    action.onClick()
                },
            )
        }
    }
}

data class MuslimMenuAction(
    val id: String,
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** Standard overflow trigger and menu for low-frequency screen actions. */
@Composable
fun MuslimOverflowMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    contentDescription: String,
    actions: List<MuslimMenuAction>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        IconButton(onClick = { onExpandedChange(true) }) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = contentDescription,
            )
        }
        DropdownMenu(
            expanded = expanded,
            modifier = Modifier.border(
                1.dp,
                glassBorder(),
                RoundedCornerShape(LiquidGlassTokens.SmallRadius),
            ),
            onDismissRequest = { onExpandedChange(false) },
            containerColor = liquidGlassPopupFill(),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius),
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = { Text(action.label) },
                    leadingIcon = action.icon?.let { icon ->
                        {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                            )
                        }
                    },
                    enabled = action.enabled,
                    onClick = {
                        onExpandedChange(false)
                        action.onClick()
                    },
                )
            }
        }
    }
}
