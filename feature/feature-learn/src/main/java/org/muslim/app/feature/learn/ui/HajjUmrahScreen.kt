package org.muslim.app.feature.learn.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.muslim.app.core.common.lang.AppLanguage
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.MuslimScreen
import org.muslim.app.core.ui.theme.MuslimTopBar
import org.muslim.app.core.ui.theme.glassAccent
import org.muslim.app.core.ui.theme.glassContent
import org.muslim.app.core.ui.theme.glassOnAccent
import org.muslim.app.core.ui.theme.glassSelectedContent
import org.muslim.app.core.ui.theme.glassSelectedSurface
import org.muslim.app.core.ui.theme.liquidGlassSurfaceFill
import org.muslim.app.feature.learn.R
import org.muslim.app.feature.learn.domain.HajjCategory
import org.muslim.app.feature.learn.domain.HajjStep
import org.muslim.app.feature.learn.domain.HajjTopic
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.muslim.app.feature.learn.domain.HajjUmrahContent
import org.muslim.app.feature.learn.domain.RitualCounter

private val categoryIcons = mapOf(
    "info" to Icons.Filled.Info,
    "list" to Icons.AutoMirrored.Filled.List,
    "place" to Icons.Filled.Place,
    "calendar" to Icons.Filled.DateRange,
    "check" to Icons.Filled.CheckCircle,
    "warning" to Icons.Filled.Warning,
    "favorite" to Icons.Filled.Favorite,
)

/**
 * A comprehensive Hajj & Umrah reference: a hub of clearly separated
 * categories, each with its topics, and every topic as step-by-step rites —
 * what to do, why, and what to say — in Arabic with an English rendering.
 */
@Composable
fun HajjUmrahScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LearnViewModel = hiltViewModel(),
) {
    var category by remember { mutableStateOf<HajjCategory?>(null) }
    var topic by remember { mutableStateOf<HajjTopic?>(null) }
    var showCalculator by remember { mutableStateOf(false) }
    var showSacredMap by remember { mutableStateOf(false) }
    var tawafCompleted by rememberSaveable { mutableIntStateOf(0) }
    var saiCompleted by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = topic != null || category != null) {
        when {
            topic != null -> topic = null
            category != null -> category = null
        }
    }

    val currentCategory = category
    val currentTopic = topic
    val hajjCheckedSteps by viewModel.hajjCheckedSteps.collectAsStateWithLifecycle()
    val hajjCompanionEnabled by viewModel.hajjCompanionEnabled.collectAsStateWithLifecycle()
    val showEnglishFallback = AppLanguage.showEnglishFallback()
    val title = when {
        currentTopic != null -> currentTopic.title
        currentCategory != null -> currentCategory.title
        else -> stringResource(R.string.hajj_title)
    }

    if (showCalculator) {
        HajjDaysCalculatorScreen(
            onBack = { showCalculator = false },
            modifier = modifier,
        )
        return
    }

    if (showSacredMap) {
        SacredSitesMapScreen(
            onBack = { showSacredMap = false },
            modifier = modifier,
        )
        return
    }

    MuslimScreen(
        modifier = modifier,
        topBar = {
            MuslimTopBar(
                title = title,
                onNavigateBack = {
                    when {
                        topic != null -> topic = null
                        category != null -> category = null
                        else -> onBack()
                    }
                },
                navigationContentDescription = stringResource(R.string.learn_back),
            )
        },
    ) {
        when {
            currentTopic != null -> TopicDetail(
                topic = currentTopic,
                checkedSteps = hajjCheckedSteps,
                onToggleStep = viewModel::toggleHajjStep,
                showEnglishFallback = showEnglishFallback,
            )
            currentCategory != null -> TopicList(
                category = currentCategory,
                showEnglishFallback = showEnglishFallback,
                onOpen = { topic = it },
            )
            else -> CategoryHub(
                showEnglishFallback = showEnglishFallback,
                onOpen = { category = it },
                onOpenCalculator = { showCalculator = true },
                onOpenSacredMap = { showSacredMap = true },
                tawafCompleted = tawafCompleted,
                saiCompleted = saiCompleted,
                onTawafChanged = { tawafCompleted = it },
                onSaiChanged = { saiCompleted = it },
                hajjCompanionEnabled = hajjCompanionEnabled,
                onToggleCompanion = viewModel::setHajjCompanionEnabled,
            )
        }
    }
}

@Suppress("LongParameterList", "LongMethod")
@Composable
private fun CategoryHub(
    showEnglishFallback: Boolean,
    modifier: Modifier = Modifier,
    onOpen: (HajjCategory) -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenSacredMap: () -> Unit,
    tawafCompleted: Int,
    saiCompleted: Int,
    onTawafChanged: (Int) -> Unit,
    onSaiChanged: (Int) -> Unit,
    hajjCompanionEnabled: Boolean,
    onToggleCompanion: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = IslamicSpacing.Large),
    ) {
        item {
            RitualTrackerCard(
                tawaf = RitualCounter(tawafCompleted),
                sai = RitualCounter(saiCompleted),
                onTawafChanged = onTawafChanged,
                onSaiChanged = onSaiChanged,
                modifier = Modifier.padding(
                    horizontal = IslamicSpacing.PageHorizontal,
                    vertical = IslamicSpacing.XSmall,
                ),
            )

}

        item {
            IslamicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                containerColor = glassSelectedSurface(),
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(
                    text = stringResource(R.string.hajj_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glassSelectedContent(),
                    modifier = Modifier.padding(16.dp),
                )

}


}

        item {
            IslamicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onOpenCalculator()
}
,
                containerColor = glassSelectedSurface(),
                contentPadding = PaddingValues(0.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = glassAccent(),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = glassOnAccent(),
                            modifier = Modifier.padding(10.dp).size(22.dp),
                        )

}

                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.hajj_calc_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.hajj_calc_entry_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = glassSelectedContent().copy(alpha = 0.85f),
                        )
                        Spacer(Modifier.height(2.dp))
                        if (showEnglishFallback) {
                            Text(
                                text = stringResource(R.string.hajj_calc_entry_subtitle_en),
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = glassSelectedContent().copy(alpha = 0.8f),
                            )

}


}


}


}


}

        item {
            IslamicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onOpenSacredMap()
}
,
                containerColor = glassSelectedSurface(),
                contentPadding = PaddingValues(0.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = glassAccent(),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            tint = glassOnAccent(),
                            modifier = Modifier.padding(10.dp).size(22.dp),
                        )

}

                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.hajj_map_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.hajj_map_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = glassSelectedContent().copy(alpha = 0.85f),
                        )
                        Spacer(Modifier.height(2.dp))
                        if (showEnglishFallback) {
                            Text(
                                text = stringResource(R.string.hajj_map_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = glassSelectedContent().copy(alpha = 0.8f),
                            )

}


}


}


}


}

        item {
            IslamicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                containerColor = glassSelectedSurface(),
                contentPadding = PaddingValues(0.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = glassAccent(),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = glassOnAccent(),
                            modifier = Modifier.padding(10.dp).size(22.dp),
                        )

}

                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.hajj_companion_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.hajj_companion_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = glassSelectedContent().copy(alpha = 0.85f),
                        )
                        if (showEnglishFallback) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.hajj_companion_subtitle_en),
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = glassSelectedContent().copy(alpha = 0.8f),
                            )

}


}

                    Switch(
                        checked = hajjCompanionEnabled,
                        onCheckedChange = onToggleCompanion,
                    )

}


}


}

        items(HajjUmrahContent.CATEGORIES, key = { it.id
}
) { category ->
            IslamicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onOpen(category)
}
,
                contentPadding = PaddingValues(0.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = glassAccent(),
                    ) {
                        Icon(
                            imageVector = categoryIcons[category.iconKey] ?: Icons.Filled.Info,
                            contentDescription = null,
                            tint = glassOnAccent(),
                            modifier = Modifier.padding(10.dp).size(22.dp),
                        )

}

                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = category.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (showEnglishFallback) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = category.titleEn + " · " + category.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            )

}

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                R.string.hajj_topics_count,
                                category.topics.size,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )

}


}


}


}


}

}

@Composable
private fun TopicList(
    category: HajjCategory,
    showEnglishFallback: Boolean,
    modifier: Modifier = Modifier,
    onOpen: (HajjTopic) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        items(category.topics, key = { it.id
}
) { topic ->
            ListItem(
                headlineContent = {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

}
,
                supportingContent = {
                    Column {
                        Text(topic.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (showEnglishFallback) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = topic.summaryEn,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            )

}


}


}
,
                leadingContent = {
                    Surface(
                        shape = CircleShape,
                        color = glassAccent(),
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = topic.steps.size.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = glassSelectedContent(),
                            )

}


}


}
,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(topic)
}
,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

}


}

}

@Composable
private fun TopicDetail(
    topic: HajjTopic,
    checkedSteps: Set<String>,
    onToggleStep: (String, Int) -> Unit,
    showEnglishFallback: Boolean,
    modifier: Modifier = Modifier,
) {
    val doneCount = topic.steps.indices.count { "${topic.id}:$it" in checkedSteps
}

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                if (showEnglishFallback) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = topic.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

}


}


}


        item(key = "learning_metadata") {
            HajjLearningMetadataCard(
                topic = topic,
                showEnglishFallback = showEnglishFallback,
            )
        }

        item(key = "progress") {
            ProgressHeader(total = topic.steps.size, done = doneCount)

}


        itemsIndexed(
            items = topic.steps,
            key = { index, _ -> "${topic.id}:$index" },
            contentType = { _, _ -> "hajj_step" },
        ) { index, step ->
            StepCard(
                index = index,
                step = step,
                checked = "${topic.id}:$index" in checkedSteps,
                onCheckedChange = { onToggleStep(topic.id, index)
}
,
                showEnglishFallback = showEnglishFallback,
            )

}


        topic.notes?.let { notes ->
            item {
                IslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    containerColor = glassSelectedSurface(),
                    contentPadding = PaddingValues(0.dp),
                    ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.hajj_notes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = glassSelectedContent(),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = glassSelectedContent(),
                        )
                        if (showEnglishFallback) {
                            topic.notesEn?.let { notesEn ->
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = notesEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = glassSelectedContent().copy(alpha = 0.85f),
                                )

}


}


}


}


}


}


}

}

@Composable
private fun HajjLearningMetadataCard(
    topic: HajjTopic,
    showEnglishFallback: Boolean,
) {
    val estimatedMinutes = maxOf(6, topic.steps.size * 4)

    IslamicCard(
                modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (showEnglishFallback) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = topic.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.learn_estimated_minutes, estimatedMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.learn_scholar_review_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProgressHeader(total: Int, done: Int) {
    IslamicCard(
                modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        containerColor = glassSelectedSurface(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.hajj_progress, done, total),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = glassSelectedContent(),
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total
}
,
                modifier = Modifier.fillMaxWidth(),
            )
            if (total > 0 && done == total) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.hajj_progress_done),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )

}


}


}

}

@Composable
private fun StepCard(
    index: Int,
    step: HajjStep,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showEnglishFallback: Boolean,
) {
    IslamicCard(
                modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        containerColor = if (checked) glassSelectedSurface() else liquidGlassSurfaceFill(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = glassAccent(),
                ) {
                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = glassOnAccent(),
                        )

}


}

                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (showEnglishFallback) {
                            Text(
                                text = step.titleEn,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

}


}

                Checkbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                )

}


            Spacer(Modifier.height(10.dp))
            SectionText(
                label = stringResource(R.string.hajj_section_what),
                text = step.what,
            )
            if (showEnglishFallback) {
                Spacer(Modifier.height(8.dp))
                SectionText(
                    label = stringResource(R.string.hajj_section_what_en),
                    text = step.whatEn,
                    italic = true,
                )

}


            step.evidence?.let { evidence ->
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(Modifier.height(10.dp))
                SectionText(
                    label = stringResource(R.string.hajj_section_evidence),
                    text = evidence,
                    contentColor = MaterialTheme.colorScheme.primary,
                )
                if (showEnglishFallback) {
                    step.evidenceEn?.let { evidenceEn ->
                        Spacer(Modifier.height(6.dp))
                        SectionText(
                            label = stringResource(R.string.hajj_section_evidence_en),
                            text = evidenceEn,
                            italic = true,
                        )

}


}


}


            step.why?.let { why ->
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(Modifier.height(10.dp))
                SectionText(
                    label = stringResource(R.string.hajj_section_why),
                    text = why,
                    contentColor = glassContent(),
                )
                if (showEnglishFallback) {
                    step.whyEn?.let { whyEn ->
                        Spacer(Modifier.height(6.dp))
                        SectionText(
                            label = stringResource(R.string.hajj_section_why_en),
                            text = whyEn,
                            italic = true,
                            contentColor = glassContent(),
                        )

}


}


}


            step.say?.let { say ->
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(Modifier.height(10.dp))
                SectionText(
                    label = stringResource(R.string.hajj_section_say),
                    text = say,
                    contentColor = glassContent(),
                )
                if (showEnglishFallback) {
                    step.sayEn?.let { sayEn ->
                        Spacer(Modifier.height(6.dp))
                        SectionText(
                            label = stringResource(R.string.hajj_section_say_en),
                            text = sayEn,
                            italic = true,
                            contentColor = glassContent(),
                        )

}


}


}


}


}

}

@Composable
private fun SectionText(
    label: String,
    text: String,
    italic: Boolean = false,
    contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            color = contentColor,
        )

}

}

