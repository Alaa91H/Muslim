package org.muslim.app.feature.learn.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.IslamicPrimaryButton
import org.muslim.app.core.ui.theme.MuslimScreen
import org.muslim.app.core.ui.theme.MuslimSegmentedControl
import org.muslim.app.core.ui.theme.MuslimTopBar
import org.muslim.app.core.ui.theme.glassSelectedContent
import org.muslim.app.core.ui.theme.glassSelectedSurface
import org.muslim.app.core.ui.theme.liquidGlassSurfaceFill
import org.muslim.app.feature.learn.R
import org.muslim.app.feature.learn.domain.ArabicLetter
import org.muslim.app.feature.learn.domain.BeginnerLanguage
import org.muslim.app.feature.learn.domain.MakhrajGroup
import org.muslim.app.feature.learn.domain.NewMuslimRoadmapContent
import org.muslim.app.feature.learn.domain.NewMuslimRoadmapStage
import org.muslim.app.feature.learn.domain.NewMuslimStep
import org.muslim.app.feature.learn.domain.NooraniContent
import org.muslim.app.feature.learn.domain.ReadingStage

/**
 * A beginner-friendly starter section. The visual cues are simplified memory
 * aids; individual makharij and Quranic recitation require teacher review.
 */
@Composable
fun NooraniNewMuslimScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LearnViewModel = hiltViewModel(),
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val completedLessonIds by viewModel.completedLessonIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val speaker = remember(context) { ArabicSpeechController(context) }

    DisposableEffect(speaker) {
        onDispose(speaker::release)
    }
    BackHandler(onBack = onBack)

    MuslimScreen(
        modifier = modifier,
        topBar = {
            MuslimTopBar(
                title = stringResource(R.string.noorani_title),
                onNavigateBack = onBack,
                navigationContentDescription = stringResource(R.string.learn_back),
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            NooraniTabs(selectedTab = selectedTab, onSelect = { selectedTab = it })
            when (selectedTab) {
                0 -> LetterLesson(speaker = speaker)
                1 -> ReadingBasics(speaker = speaker)
                else -> NewMuslimCorner(completedLessonIds = completedLessonIds)
            }
        }
    }
}

@Composable
private fun NooraniTabs(
    selectedTab: Int,
    onSelect: (Int) -> Unit,
) {
    MuslimSegmentedControl(
        options = listOf(
            stringResource(R.string.noorani_tab_letters),
            stringResource(R.string.noorani_tab_reading),
            stringResource(R.string.noorani_tab_new_muslim),
        ),
        selectedIndex = selectedTab,
        onSelectedIndexChange = onSelect,
        modifier = Modifier.padding(
            horizontal = IslamicSpacing.PageHorizontal,
            vertical = IslamicSpacing.Small,
        ),
    )
}

@Composable
private fun LetterLesson(speaker: ArabicSpeechController) {
    var selected by remember { mutableStateOf(NooraniContent.letters.first()) }
    val isArabic = isArabicLocale()
    LazyColumn(
        contentPadding = PaddingValues(bottom = IslamicSpacing.Large),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { LearningNotice(speakerReady = speaker.isReady) }
        item { SelectedLetterPanel(letter = selected, isArabic = isArabic, speaker = speaker) }
        item { SectionLabel(stringResource(R.string.noorani_choose_letter)) }
        items(NooraniContent.letters.chunked(4), key = { row -> row.first().id }) { row ->
            LetterRow(
                letters = row,
                selected = selected,
                onSelect = { selected = it },
                modifier = Modifier.padding(
                    horizontal = IslamicSpacing.PageHorizontal,
                    vertical = IslamicSpacing.XSmall,
                ),
            )
        }
    }
}

@Composable
private fun LearningNotice(speakerReady: Boolean) {
    val message = if (speakerReady) {
        stringResource(R.string.noorani_audio_ready)
    } else {
        stringResource(R.string.noorani_audio_unavailable)
    }
    NoticeCard(
        text = stringResource(R.string.noorani_intro),
        icon = Icons.Filled.Info,
    )
    NoticeCard(
        text = message,
        icon = Icons.AutoMirrored.Filled.VolumeUp,
    )
}

@Composable
private fun SelectedLetterPanel(
    letter: ArabicLetter,
    isArabic: Boolean,
    speaker: ArabicSpeechController,
) {
    IslamicCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        containerColor = glassSelectedSurface(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = letter.display,
                style = MaterialTheme.typography.displayLarge,
                color = glassSelectedContent(),
            )
            Text(
                text = letter.name.resolve(isArabic),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = glassSelectedContent(),
            )
            Spacer(Modifier.height(8.dp))
            MakhrajVisual(group = letter.group, isArabic = isArabic)
            Text(
                text = letter.example.resolve(isArabic),
                style = MaterialTheme.typography.bodyLarge,
                color = glassSelectedContent(),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
            IslamicPrimaryButton(
                enabled = speaker.isReady,
                onClick = { speaker.speak(letter.spokenArabic) },
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.noorani_listen))
            }
        }
    }
}

@Composable
private fun MakhrajVisual(group: MakhrajGroup, isArabic: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    val outline = glassSelectedContent()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Canvas(modifier = Modifier.size(84.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            drawCircle(color = outline, radius = size.minDimension * 0.43f, style = Stroke(width = 4f))
            val marker = groupMarker(group, size)
            drawCircle(color = primary, radius = size.minDimension * 0.11f, center = marker)
            drawLine(color = primary, start = center, end = marker, strokeWidth = 5f)
        }
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = group.title.resolve(isArabic),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = glassSelectedContent(),
            )
            Text(
                text = group.cue.resolve(isArabic),
                style = MaterialTheme.typography.bodySmall,
                color = glassSelectedContent().copy(alpha = 0.85f),
            )
        }
    }
}

private fun groupMarker(group: MakhrajGroup, size: Size): Offset = when (group) {
    MakhrajGroup.THROAT -> Offset(size.width * 0.30f, size.height * 0.50f)
    MakhrajGroup.TONGUE -> Offset(size.width * 0.57f, size.height * 0.62f)
    MakhrajGroup.LIPS -> Offset(size.width * 0.82f, size.height * 0.50f)
    MakhrajGroup.OPEN_MOUTH -> Offset(size.width * 0.62f, size.height * 0.35f)
}

@Composable
private fun LetterRow(
    letters: List<ArabicLetter>,
    selected: ArabicLetter,
    onSelect: (ArabicLetter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        letters.forEach { letter ->
            val isSelected = letter.id == selected.id
            val color = if (isSelected) glassSelectedSurface() else liquidGlassSurfaceFill()
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color)
                    .clickable { onSelect(letter) },
            ) {
                Text(
                    text = letter.display,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isSelected) glassSelectedContent() else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        repeat(4 - letters.size) { Spacer(modifier = Modifier.weight(1f)) }
    }
}

@Composable
private fun ReadingBasics(speaker: ArabicSpeechController) {
    val isArabic = isArabicLocale()
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            NoticeCard(
                text = stringResource(R.string.noorani_reading_intro),
                icon = Icons.Filled.CheckCircle,
            )
        }
        items(NooraniContent.stages, key = { it.id }) { stage ->
            ReadingStageCard(stage = stage, isArabic = isArabic, speaker = speaker)
        }
    }
}

@Composable
private fun ReadingStageCard(
    stage: ReadingStage,
    isArabic: Boolean,
    speaker: ArabicSpeechController,
) {
    IslamicCard(contentPadding = PaddingValues(0.dp)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(stage.title.resolve(isArabic), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                stage.description.resolve(isArabic),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 14.dp)) {
                stage.samples.forEach { sample ->
                    AssistChip(
                        enabled = speaker.isReady,
                        onClick = { speaker.speak(sample) },
                        label = { Text(sample, style = MaterialTheme.typography.titleMedium) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = liquidGlassSurfaceFill()),
                    )
                }
            }
        }
    }
}

@Composable
private fun NewMuslimCorner(completedLessonIds: Set<String>) {
    var language by remember { mutableStateOf(BeginnerLanguage.ARABIC) }
    val guide = NooraniContent.guide(language)
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { NewMuslimHeader() }
        item { LanguageChoices(selected = language, onSelect = { language = it }) }
        item { WelcomeCard(welcome = guide.welcome) }
        items(guide.steps.withIndex().toList(), key = { it.index }) { indexed ->
            GuideStepCard(index = indexed.index + 1, step = indexed.value)
        }
        item { SectionLabel(newMuslimRoadmapHeading(language)) }
        items(NewMuslimRoadmapContent.stages, key = { it.id }) { stage ->
            NewMuslimRoadmapCard(
                stage = stage,
                language = language,
                completedLessonIds = completedLessonIds,
            )
        }
        item { ReviewNotice(text = guide.reviewNote) }
    }
}

@Composable
private fun NewMuslimHeader() {
    Column {
        Text(
            text = stringResource(R.string.new_muslim_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.new_muslim_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun LanguageChoices(selected: BeginnerLanguage, onSelect: (BeginnerLanguage) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        BeginnerLanguage.entries.forEach { language ->
            AssistChip(
                onClick = { onSelect(language) },
                label = { Text(language.label) },
                leadingIcon = if (language == selected) {
                    { Icon(Icons.Filled.Translate, contentDescription = null) }
                } else {
                    null
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (language == selected) glassSelectedSurface() else liquidGlassSurfaceFill(),
                ),
            )
        }
    }
}

@Composable
private fun WelcomeCard(welcome: String) {
    IslamicCard(
        containerColor = glassSelectedSurface(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(
            text = welcome,
            style = MaterialTheme.typography.bodyLarge,
            color = glassSelectedContent(),
            modifier = Modifier.padding(18.dp),
        )
    }
}

@Composable
private fun GuideStepCard(index: Int, step: NewMuslimStep) {
    IslamicCard(contentPadding = PaddingValues(0.dp)) {
        Row(modifier = Modifier.padding(18.dp)) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.padding(start = 14.dp)) {
                Text(step.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 5.dp),
                )
                step.arabicPhrase?.let { phrase ->
                    Text(
                        text = phrase,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NewMuslimRoadmapCard(
    stage: NewMuslimRoadmapStage,
    language: BeginnerLanguage,
    completedLessonIds: Set<String>,
) {
    IslamicCard(contentPadding = PaddingValues(0.dp)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stage.title.resolve(language),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stage.goal.resolve(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 10.dp),
            )
            val completedLessons = stage.lessonIds.count { it in completedLessonIds }
            val progress = if (stage.lessonIds.isEmpty()) {
                0f
            } else {
                completedLessons.toFloat() / stage.lessonIds.size.toFloat()
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(
                    R.string.learn_roadmap_academy_progress,
                    completedLessons,
                    stage.lessonIds.size,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
            )
            stage.checklist.forEach { item ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = item.resolve(language),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

private fun newMuslimRoadmapHeading(language: BeginnerLanguage): String = when (language) {
    BeginnerLanguage.ARABIC -> "خطة 7 / 30 / 90 يومًا"
    BeginnerLanguage.ENGLISH -> "7 / 30 / 90 day roadmap"
    BeginnerLanguage.FRENCH -> "Parcours 7 / 30 / 90 jours"
    BeginnerLanguage.SPANISH -> "Plan de 7 / 30 / 90 días"
}

@Composable
private fun ReviewNotice(text: String) {
    NoticeCard(
        text = text,
        icon = Icons.Filled.Info,
    )
}

@Composable
private fun NoticeCard(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    IslamicCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        containerColor = glassSelectedSurface(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = glassSelectedContent())
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = glassSelectedContent(),
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun isArabicLocale(): Boolean = LocalConfiguration.current.locales[0]?.language == "ar"
