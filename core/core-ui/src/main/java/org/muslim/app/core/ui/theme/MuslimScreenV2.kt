@file:Suppress("LongParameterList")

package org.muslim.app.core.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import org.muslim.app.core.designsystem.IslamicLayout
import org.muslim.app.core.designsystem.IslamicSpacing

/**
 * Standard task-screen shell for UI/UX V2.
 *
 * It centralizes the app surface, scaffold slots and readable content width.
 * Immersive readers should use [MuslimReaderScaffold] instead.
 */
@Composable
fun MuslimScreen(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = IslamicLayout.ReadableContentMaxWidth,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    MuslimAppScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
    ) { innerPadding ->
        MuslimContentFrame(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            maxContentWidth = maxContentWidth,
            content = content,
        )
    }
}

/**
 * Shared top bar with an optional back action and caller-owned action slots.
 *
 * When [onNavigateBack] is supplied, callers must also supply a localized
 * [navigationContentDescription] for accessibility.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuslimTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationContentDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        modifier = modifier,
        title = { Text(title) },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = navigationContentDescription,
                    )
                }
            }
        },
        actions = actions,
    )
}

/**
 * Floating glass title card. It shares the 26dp corner, 16% fill, 28% border
 * and zero elevation of the content cards, plus the same restrained top sheen.
 * Status-bar insets are respected so the card floats below the system chrome.
 */
@Composable
fun MuslimGlassTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationContentDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = IslamicSpacing.PageHorizontal,
                vertical = IslamicSpacing.Small,
            ),
        shape = MaterialTheme.shapes.large,
        color = liquidGlassSurfaceFill(),
        contentColor = glassContent(),
        border = BorderStroke(1.dp, glassBorder()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(glassCardSheenBrush()),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = IslamicSpacing.XSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onNavigateBack != null) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = navigationContentDescription,
                        )
                    }
                }
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}

/**
 * Full-width reader shell for Quran, Hadith and other immersive reading surfaces.
 *
 * It intentionally skips [MuslimContentFrame] so each reader can own its text
 * measure and page geometry while still sharing the application scaffold.
 */
@Composable
fun MuslimReaderScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    MuslimAppScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            content = content,
        )
    }
}
