package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.ai.AiGenerationRequest
import com.example.data.ai.AiSourceMode
import com.example.data.local.ChapterEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TextbookEntity
import com.example.model.BloomLevel
import com.example.model.DifficultyLevel
import com.example.model.EducationBoard
import com.example.model.EducationLevel
import com.example.model.ExamType
import com.example.model.QuestionType
import com.example.ui.AiState
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.SelectorDropdownField
import com.example.ui.components.TagBadge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratorScreen(
    appLanguage: AppLanguage,
    subjects: List<SubjectEntity>,
    textbooks: List<TextbookEntity>,
    chapters: List<ChapterEntity>,
    aiState: AiState,
    onGenerate: (AiGenerationRequest) -> Unit,
    onUpdateDraft: (Int, String, String) -> Unit,
    onRemoveDraft: (Int) -> Unit,
    onSaveDrafts: (collectionName: String, examType: ExamType, alsoAddToPaper: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedClass by remember { mutableIntStateOf(9) }
    val classSubjects = remember(subjects, selectedClass) {
        subjects.filter { it.classLevel == selectedClass }
    }
    var selectedSubject by remember { mutableStateOf("") }
    LaunchedEffect(classSubjects) {
        if (classSubjects.isNotEmpty() && classSubjects.none { it.nameBn == selectedSubject }) {
            selectedSubject = classSubjects.first().nameBn
        }
    }

    val matchingBooks = remember(textbooks, selectedClass, selectedSubject) {
        textbooks.filter { it.classLevel == selectedClass && (selectedSubject.isBlank() || it.subjectName == selectedSubject) }
            .ifEmpty { textbooks.filter { it.classLevel == selectedClass } }
    }
    var selectedTextbook by remember { mutableStateOf<TextbookEntity?>(null) }
    LaunchedEffect(matchingBooks) {
        if (selectedTextbook == null || matchingBooks.none { it.id == selectedTextbook?.id }) {
            selectedTextbook = matchingBooks.firstOrNull()
        }
    }

    val matchingChapters = remember(chapters, selectedTextbook) {
        val bid = selectedTextbook?.id ?: -1L
        chapters.filter { it.textbookId == bid }
    }
    var selectedChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    LaunchedEffect(matchingChapters) {
        selectedChapter = matchingChapters.firstOrNull()
    }

    var selectedBoard by remember { mutableStateOf(EducationBoard.NCTB) }
    var sourceMode by remember { mutableStateOf(AiSourceMode.COMPLETE_CHAPTER) }
    var topicText by remember { mutableStateOf("") }
    var pageRange by remember { mutableStateOf("") }
    var sourceText by remember { mutableStateOf("") }
    var customInstruction by remember { mutableStateOf("") }
    var questionType by remember { mutableStateOf(QuestionType.CREATIVE) }
    var difficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var bloomLevel by remember { mutableStateOf(BloomLevel.APPLICATION) }
    var paperLanguage by remember { mutableStateOf(appLanguage) }
    var questionCount by remember { mutableIntStateOf(3) }
    var saveCollectionName by remember { mutableStateOf("AI Generated Set") }
    var saveExamType by remember { mutableStateOf(ExamType.HALF_YEARLY) }

    LaunchedEffect(selectedChapter) {
        selectedChapter?.let { ch ->
            if (topicText.isBlank()) topicText = ch.topicsCsv.split(",").firstOrNull()?.trim().orEmpty()
            if (pageRange.isBlank()) pageRange = ch.pageRange
            if (sourceText.isBlank()) sourceText = ch.contentText
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FirebaseAiNoticeBanner(language = appLanguage)
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = AppCopy.pick(appLanguage, "১. শ্রেণি ও পাঠ্যবই নির্বাচন", "1. Class & Curriculum Selection"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "শ্রেণি (১–১২)", "Class (1–12)"),
                                selectedText = "${AppCopy.pick(appLanguage, "শ্রেণি", "Class")} ${AppCopy.formatNumber(appLanguage, selectedClass)} (${EducationLevel.forClass(selectedClass).label(appLanguage)})",
                                options = (1..12).toList(),
                                optionLabel = { cls ->
                                    "${AppCopy.pick(appLanguage, "শ্রেণি", "Class")} ${AppCopy.formatNumber(appLanguage, cls)}"
                                },
                                onSelect = { selectedClass = it },
                                modifier = Modifier.weight(1f),
                                testTag = "ai_class_dropdown",
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "শিক্ষা বোর্ড", "Board"),
                                selectedText = selectedBoard.label(appLanguage),
                                options = EducationBoard.entries,
                                optionLabel = { it.label(appLanguage) },
                                onSelect = { selectedBoard = it },
                                modifier = Modifier.weight(1f),
                                testTag = "ai_board_dropdown",
                            )
                        }

                        SelectorDropdownField(
                            label = AppCopy.pick(appLanguage, "বিষয়", "Subject"),
                            selectedText = selectedSubject.ifBlank { AppCopy.pick(appLanguage, "বিষয় নির্বাচন করুন", "Select subject") },
                            options = classSubjects.map { it.nameBn }.ifEmpty { listOf("বাংলা", "ইংরেজি", "গণিত") },
                            optionLabel = { it },
                            onSelect = { selectedSubject = it },
                            testTag = "ai_subject_dropdown",
                        )

                        if (matchingBooks.isNotEmpty()) {
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "পাঠ্যবই", "Textbook"),
                                selectedText = selectedTextbook?.let {
                                    if (appLanguage == AppLanguage.BANGLA) it.titleBn else it.titleEn
                                } ?: "",
                                options = matchingBooks,
                                optionLabel = { if (appLanguage == AppLanguage.BANGLA) it.titleBn else it.titleEn },
                                onSelect = { selectedTextbook = it },
                                testTag = "ai_textbook_dropdown",
                            )
                        }

                        if (matchingChapters.isNotEmpty()) {
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "অধ্যায়", "Chapter"),
                                selectedText = selectedChapter?.let {
                                    if (appLanguage == AppLanguage.BANGLA) it.titleBn else it.titleEn
                                } ?: "",
                                options = matchingChapters,
                                optionLabel = { if (appLanguage == AppLanguage.BANGLA) it.titleBn else it.titleEn },
                                onSelect = { ch ->
                                    selectedChapter = ch
                                    topicText = ch.topicsCsv.split(",").firstOrNull()?.trim().orEmpty()
                                    pageRange = ch.pageRange
                                    sourceText = ch.contentText
                                },
                                testTag = "ai_chapter_dropdown",
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = AppCopy.pick(appLanguage, "২. উৎস ও প্রশ্নের ধরন", "2. Source & Question Format"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AiSourceMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = sourceMode == mode,
                                    onClick = { sourceMode = mode },
                                    label = { Text(mode.label(appLanguage)) },
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = topicText,
                                onValueChange = { topicText = it },
                                label = { Text(AppCopy.pick(appLanguage, "টপিক / বিষয়বস্তু", "Topic")) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = pageRange,
                                onValueChange = { pageRange = it },
                                label = { Text(AppCopy.pick(appLanguage, "পৃষ্ঠা নম্বর", "Pages")) },
                                modifier = Modifier.weight(0.7f),
                                singleLine = true,
                            )
                        }

                        OutlinedTextField(
                            value = sourceText,
                            onValueChange = { sourceText = it },
                            label = {
                                Text(
                                    AppCopy.pick(
                                        appLanguage,
                                        "পাঠ্যবইয়ের অনুচ্ছেদ বা অধ্যায়ের মূল তথ্য",
                                        "Textbook passage or chapter notes",
                                    )
                                )
                            },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = customInstruction,
                            onValueChange = { customInstruction = it },
                            label = {
                                Text(
                                    AppCopy.pick(
                                        appLanguage,
                                        "অতিরিক্ত নির্দেশনা (ঐচ্ছিক)",
                                        "Custom instructions (optional)",
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "প্রশ্নের ধরন (১২টি)", "Question Type (12)"),
                                selectedText = questionType.label(appLanguage),
                                options = QuestionType.entries,
                                optionLabel = { it.label(appLanguage) },
                                onSelect = { questionType = it },
                                modifier = Modifier.weight(1.2f),
                                testTag = "ai_qtype_dropdown",
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "কঠিন্য", "Difficulty"),
                                selectedText = difficulty.label(appLanguage),
                                options = DifficultyLevel.entries,
                                optionLabel = { it.label(appLanguage) },
                                onSelect = { difficulty = it },
                                modifier = Modifier.weight(0.8f),
                                testTag = "ai_difficulty_dropdown",
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "ব্লুম স্তর", "Bloom Level"),
                                selectedText = bloomLevel.label(appLanguage),
                                options = BloomLevel.entries,
                                optionLabel = { it.label(appLanguage) },
                                onSelect = { bloomLevel = it },
                                modifier = Modifier.weight(1f),
                                testTag = "ai_bloom_dropdown",
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "সংখ্যা", "Count"),
                                selectedText = AppCopy.formatNumber(appLanguage, questionCount),
                                options = (1..10).toList(),
                                optionLabel = { AppCopy.formatNumber(appLanguage, it) },
                                onSelect = { questionCount = it },
                                modifier = Modifier.weight(0.55f),
                                testTag = "ai_count_dropdown",
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(appLanguage, "ভাষা", "Paper Lang"),
                                selectedText = if (paperLanguage == AppLanguage.BANGLA) "বাংলা" else "English",
                                options = AppLanguage.entries,
                                optionLabel = { it.labelBn },
                                onSelect = { paperLanguage = it },
                                modifier = Modifier.weight(0.75f),
                                testTag = "ai_paper_lang_dropdown",
                            )
                        }

                        Button(
                            onClick = {
                                onGenerate(
                                    AiGenerationRequest(
                                        classLevel = selectedClass,
                                        subjectName = selectedSubject.ifBlank { "বাংলা" },
                                        textbookName = selectedTextbook?.titleBn ?: "$selectedSubject (শ্রেণি $selectedClass)",
                                        chapterName = selectedChapter?.titleBn ?: AppCopy.pick(appLanguage, "অধ্যায় ১", "Chapter 1"),
                                        topic = topicText,
                                        pageRange = pageRange,
                                        sourceText = sourceText,
                                        customInstruction = customInstruction,
                                        sourceMode = sourceMode,
                                        questionType = questionType,
                                        difficulty = difficulty,
                                        bloomLevel = bloomLevel,
                                        count = questionCount,
                                        paperLanguage = paperLanguage,
                                    )
                                )
                            },
                            enabled = !aiState.isGenerating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_generate_button"),
                        ) {
                            if (aiState.isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                AppCopy.pick(
                                    appLanguage,
                                    "নমুনা প্রশ্ন তৈরি করুন",
                                    "Generate Sample Questions",
                                )
                            )
                        }
                    }
                }
            }

            if (aiState.error != null) {
                item {
                    Text(
                        text = aiState.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            if (aiState.drafts.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = AppCopy.pick(
                                appLanguage,
                                "তৈরিকৃত নমুনা প্রশ্ন (${AppCopy.formatNumber(appLanguage, aiState.drafts.size)}) — সংরক্ষণের আগে সম্পাদনা করুন",
                                "Generated Sample Drafts (${aiState.drafts.size}) — Review & Edit",
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                itemsIndexed(aiState.drafts) { index, draft ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TagBadge(
                                        text = draft.questionType.label(appLanguage),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    TagBadge(
                                        text = "${AppCopy.formatMarks(appLanguage, draft.marks)} ${AppCopy.pick(appLanguage, "নম্বর", "m")}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                IconButton(onClick = { onRemoveDraft(index) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove draft", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            OutlinedTextField(
                                value = draft.stemText,
                                onValueChange = { onUpdateDraft(index, it, draft.correctAnswer) },
                                label = { Text(AppCopy.pick(appLanguage, "প্রশ্ন / উদ্দীপক", "Question Stem")) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                            )

                            if (draft.options.isNotEmpty()) {
                                draft.options.forEachIndexed { oIdx, opt ->
                                    Text("  ${oIdx + 1}. $opt", style = MaterialTheme.typography.bodyMedium)
                                }
                            }

                            if (draft.creativeParts.isNotEmpty()) {
                                draft.creativeParts.forEach { p ->
                                    Text(
                                        text = "(${p.labelBn}) ${p.questionText} [${AppCopy.formatMarks(appLanguage, p.marks)}]",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draft.correctAnswer,
                                onValueChange = { onUpdateDraft(index, draft.stemText, it) },
                                label = { Text(AppCopy.pick(appLanguage, "উত্তর কী", "Answer Key")) },
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Text(
                                text = "${AppCopy.pick(appLanguage, "উৎস", "Source")}: ${draft.sourceReference}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = saveCollectionName,
                                    onValueChange = { saveCollectionName = it },
                                    label = { Text(AppCopy.pick(appLanguage, "কালেকশন নাম", "Collection")) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                )
                                SelectorDropdownField(
                                    label = AppCopy.pick(appLanguage, "পরীক্ষার ধরন", "Exam Type"),
                                    selectedText = saveExamType.label(appLanguage),
                                    options = ExamType.entries,
                                    optionLabel = { it.label(appLanguage) },
                                    onSelect = { saveExamType = it },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { onSaveDrafts(saveCollectionName, saveExamType, false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_ai_to_bank_btn"),
                                ) {
                                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(AppCopy.pick(appLanguage, "ব্যাংকে রাখুন", "Save to Bank"))
                                }
                                Button(
                                    onClick = { onSaveDrafts(saveCollectionName, saveExamType, true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_ai_and_add_paper_btn"),
                                ) {
                                    Icon(Icons.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(AppCopy.pick(appLanguage, "ব্যাংক + প্রশ্নপত্রে", "Save + Add Paper"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
