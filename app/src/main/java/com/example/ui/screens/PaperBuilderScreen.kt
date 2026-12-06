package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.ai.QualityCheckReport
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectEntity
import com.example.model.DifficultyLevel
import com.example.model.EducationBoard
import com.example.model.PaperSet
import com.example.model.QuestionType
import com.example.ui.PaperBuilderState
import com.example.ui.components.SelectorDropdownField
import com.example.ui.components.TagBadge

@Composable
fun PaperBuilderScreen(
    language: AppLanguage,
    draft: PaperBuilderState,
    allQuestions: List<QuestionEntity>,
    subjects: List<SubjectEntity>,
    qualityReport: QualityCheckReport?,
    onUpdateDraft: ((PaperBuilderState) -> PaperBuilderState) -> Unit,
    onMoveQuestion: (Int, Int) -> Unit,
    onRemoveQuestion: (Long) -> Unit,
    onUpdateCustomMarks: (Long, Double) -> Unit,
    onShuffleQuestions: () -> Unit,
    onShuffleMcqOptions: () -> Unit,
    onAutoGeneratePaper: (classFilter: Int?, subjectFilter: String?, mcq: Int, shortQ: Int, broadQ: Int, diff: DifficultyLevel?) -> Unit,
    onRunQualityCheck: () -> Unit,
    onDismissQualityReport: () -> Unit,
    onSavePaper: () -> Unit,
    onOpenPreviewAndPrint: () -> Unit,
    onResetNewPaper: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val questionMap = remember(allQuestions) { allQuestions.associateBy { it.id } }
    val paperQuestions = remember(draft.questionIds, questionMap) {
        draft.questionIds.mapNotNull { questionMap[it] }
    }
    val currentTotalMarks = remember(paperQuestions, draft.customMarks) {
        paperQuestions.sumOf { q -> draft.customMarks[q.id] ?: q.marks }
    }
    val marksMatch = kotlin.math.abs(currentTotalMarks - draft.targetTotalMarks) < 0.01

    var autoMcqCount by remember { mutableIntStateOf(2) }
    var autoShortCount by remember { mutableIntStateOf(2) }
    var autoBroadCount by remember { mutableIntStateOf(1) }
    var autoDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var showAutoDialog by remember { mutableStateOf(false) }

    val classSubjects = remember(subjects, draft.classLevel) {
        subjects.filter { it.classLevel == draft.classLevel }.map { it.nameBn }.ifEmpty {
            listOf("বাংলা", "ইংরেজি", "গণিত", "পদার্থবিজ্ঞান", "ICT")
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Marks Summary & Warning Banner
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (marksMatch) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(
                        1.dp,
                        if (marksMatch) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (marksMatch) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = if (marksMatch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            )
                            Column {
                                Text(
                                    text = AppCopy.pick(
                                        language,
                                        "মোট নম্বর: ${AppCopy.formatMarks(language, currentTotalMarks)} / নির্ধারিত: ${AppCopy.formatMarks(language, draft.targetTotalMarks)}",
                                        "Current Marks: ${AppCopy.formatMarks(language, currentTotalMarks)} / Target: ${AppCopy.formatMarks(language, draft.targetTotalMarks)}",
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (marksMatch) AppCopy.pick(language, "পূর্ণমান সঠিকভাবে মিলেছে", "Marks balanced accurately")
                                    else AppCopy.pick(language, "সতর্কতা: নির্ধারিত নম্বরের সাথে মিলছে না", "Warning: Total marks do not match target"),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                        TextButton(onClick = onResetNewPaper) {
                            Text(AppCopy.pick(language, "নতুন", "Reset"))
                        }
                    }
                }
            }

            // Paper Header Details Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = AppCopy.pick(language, "প্রশ্নপত্রের তথ্য ও হেডার", "Exam Paper Metadata"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedTextField(
                            value = draft.institutionName,
                            onValueChange = { v -> onUpdateDraft { it.copy(institutionName = v) } },
                            label = { Text(AppCopy.pick(language, "প্রতিষ্ঠানের নাম", "Institution Name")) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = draft.examName,
                                onValueChange = { v -> onUpdateDraft { it.copy(examName = v, title = v) } },
                                label = { Text(AppCopy.pick(language, "পরীক্ষার নাম", "Exam Name")) },
                                modifier = Modifier.weight(1.2f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = draft.academicYear,
                                onValueChange = { v -> onUpdateDraft { it.copy(academicYear = v) } },
                                label = { Text(AppCopy.pick(language, "শিক্ষাবর্ষ", "Year")) },
                                modifier = Modifier.weight(0.6f),
                                singleLine = true,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(language, "শ্রেণি", "Class"),
                                selectedText = AppCopy.formatNumber(language, draft.classLevel),
                                options = (1..12).toList(),
                                optionLabel = { AppCopy.formatNumber(language, it) },
                                onSelect = { cls -> onUpdateDraft { it.copy(classLevel = cls) } },
                                modifier = Modifier.weight(0.6f),
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(language, "বিষয়", "Subject"),
                                selectedText = draft.subjectName,
                                options = classSubjects,
                                optionLabel = { it },
                                onSelect = { sub -> onUpdateDraft { it.copy(subjectName = sub) } },
                                modifier = Modifier.weight(1.4f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = draft.durationText,
                                onValueChange = { v -> onUpdateDraft { it.copy(durationText = v) } },
                                label = { Text(AppCopy.pick(language, "সময়", "Duration")) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = draft.targetTotalMarks.toString(),
                                onValueChange = { v ->
                                    v.toDoubleOrNull()?.let { m -> onUpdateDraft { it.copy(targetTotalMarks = m) } }
                                },
                                label = { Text(AppCopy.pick(language, "পূর্ণমান", "Full Marks")) },
                                modifier = Modifier.weight(0.7f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = draft.examDate,
                                onValueChange = { v -> onUpdateDraft { it.copy(examDate = v) } },
                                label = { Text(AppCopy.pick(language, "তারিখ", "Date")) },
                                modifier = Modifier.weight(0.9f),
                                singleLine = true,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(language, "বোর্ড", "Board"),
                                selectedText = draft.boardName,
                                options = EducationBoard.entries.map { it.label(language) },
                                optionLabel = { it },
                                onSelect = { b -> onUpdateDraft { it.copy(boardName = b) } },
                                modifier = Modifier.weight(1f),
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(language, "সেট", "Paper Set"),
                                selectedText = draft.paperSet.label(language),
                                options = PaperSet.entries,
                                optionLabel = { it.label(language) },
                                onSelect = { s -> onUpdateDraft { it.copy(paperSet = s) } },
                                modifier = Modifier.weight(0.8f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                AppCopy.pick(language, "শিক্ষার্থীর নাম, রোল ও রেজি. নং ঘর দেখান", "Show Student Name, Roll & Reg fields"),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Switch(
                                checked = draft.showStudentFields,
                                onCheckedChange = { checked -> onUpdateDraft { it.copy(showStudentFields = checked) } },
                            )
                        }
                    }
                }
            }

            // Builder Tools Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { showAutoDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_generate_paper_btn"),
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppCopy.pick(language, "স্বয়ংক্রিয় গঠন", "Auto-Build"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShuffleQuestions,
                        enabled = paperQuestions.size > 1,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppCopy.pick(language, "প্রশ্ন শাফল", "Shuffle"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRunQualityCheck,
                        enabled = paperQuestions.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppCopy.pick(language, "মান যাচাই", "Quality"), maxLines = 1)
                    }
                }
            }

            // Save & Preview CTA Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onShuffleMcqOptions,
                        enabled = paperQuestions.any { it.questionType == QuestionType.MCQ.name },
                    ) {
                        Text(AppCopy.pick(language, "MCQ বিকল্প শাফল", "Shuffle MCQ"))
                    }
                    OutlinedButton(
                        onClick = onSavePaper,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_paper_btn"),
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppCopy.pick(language, "সংরক্ষণ", "Save"))
                    }
                    Button(
                        onClick = onOpenPreviewAndPrint,
                        enabled = paperQuestions.isNotEmpty(),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("preview_and_print_btn"),
                    ) {
                        Icon(Icons.Filled.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppCopy.pick(language, "প্রিভিউ ও প্রিন্ট", "Preview & Print"))
                    }
                }
            }

            item {
                Text(
                    text = AppCopy.pick(
                        language,
                        "প্রশ্নপত্রের প্রশ্নসমূহ (${AppCopy.formatNumber(language, paperQuestions.size)}টি)",
                        "Questions in Paper (${paperQuestions.size})",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (paperQuestions.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = AppCopy.pick(language, "প্রশ্নপত্র এখনো খালি", "Your question paper is empty"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = AppCopy.pick(
                                    language,
                                    "উপরের 'স্বয়ংক্রিয় গঠন' বাটন চাপুন অথবা প্রশ্ন ব্যাংক / AI জেনারেটর থেকে প্রশ্ন যুক্ত করুন।",
                                    "Tap 'Auto-Build' above, or add questions from the Question Bank or AI Generator.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(paperQuestions, key = { _, q -> q.id }) { idx, q ->
                    val currentMarks = draft.customMarks[q.id] ?: q.marks
                    val qType = QuestionType.entries.firstOrNull { it.name == q.questionType } ?: QuestionType.SHORT_ANSWER
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TagBadge(
                                        text = "#${AppCopy.formatNumber(language, idx + 1)}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    TagBadge(
                                        text = qType.label(language),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onMoveQuestion(idx, idx - 1) },
                                        enabled = idx > 0,
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up")
                                    }
                                    IconButton(
                                        onClick = { onMoveQuestion(idx, idx + 1) },
                                        enabled = idx < paperQuestions.lastIndex,
                                    ) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down")
                                    }
                                    IconButton(onClick = { onRemoveQuestion(q.id) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove from paper",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                            Text(q.stemText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${q.chapterName} • ${AppCopy.pick(language, "নম্বর", "Marks")}:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = currentMarks.toString(),
                                    onValueChange = { v ->
                                        v.toDoubleOrNull()?.let { m -> onUpdateCustomMarks(q.id, m) }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.width(86.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAutoDialog) {
        AlertDialog(
            onDismissRequest = { showAutoDialog = false },
            title = { Text(AppCopy.pick(language, "স্বয়ংক্রিয় প্রশ্নপত্র গঠন", "Auto-Build Balanced Paper")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        AppCopy.pick(
                            language,
                            "প্রশ্ন ব্যাংক থেকে শ্রেণি ও বিষয় অনুযায়ী স্বয়ংক্রিয়ভাবে প্রশ্ন বাছাই করা হবে:",
                            "Automatically select questions from your Question Bank:",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "MCQ সংখ্যা", "MCQ Count"),
                        selectedText = AppCopy.formatNumber(language, autoMcqCount),
                        options = (0..15).toList(),
                        optionLabel = { AppCopy.formatNumber(language, it) },
                        onSelect = { autoMcqCount = it },
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "সংক্ষিপ্ত/ব্যাকরণ সংখ্যা", "Short / Grammar Count"),
                        selectedText = AppCopy.formatNumber(language, autoShortCount),
                        options = (0..10).toList(),
                        optionLabel = { AppCopy.formatNumber(language, it) },
                        onSelect = { autoShortCount = it },
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "সৃজনশীল/রচনামূলক সংখ্যা", "Creative / Broad Count"),
                        selectedText = AppCopy.formatNumber(language, autoBroadCount),
                        options = (0..8).toList(),
                        optionLabel = { AppCopy.formatNumber(language, it) },
                        onSelect = { autoBroadCount = it },
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "কঠিন্য ফিল্টার", "Difficulty Filter"),
                        selectedText = autoDifficulty?.label(language) ?: AppCopy.pick(language, "মিশ্র", "Mixed"),
                        options = listOf<DifficultyLevel?>(null) + DifficultyLevel.entries,
                        optionLabel = { it?.label(language) ?: AppCopy.pick(language, "মিশ্র (সব)", "Mixed (All)") },
                        onSelect = { autoDifficulty = it },
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAutoGeneratePaper(null, null, autoMcqCount, autoShortCount, autoBroadCount, autoDifficulty)
                        showAutoDialog = false
                    },
                ) {
                    Text(AppCopy.pick(language, "গঠন করুন", "Build Paper"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAutoDialog = false }) {
                    Text(AppCopy.pick(language, "বাতিল", "Cancel"))
                }
            },
        )
    }

    qualityReport?.let { report ->
        AlertDialog(
            onDismissRequest = onDismissQualityReport,
            title = {
                Text(
                    AppCopy.pick(
                        language,
                        "মান যাচাই রিপোর্ট (${AppCopy.formatNumber(language, report.scorePercent)}%)",
                        "Quality Check Report (${report.scorePercent}%)",
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.findings.forEach { item ->
                        Text("• $item", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = onDismissQualityReport) {
                    Text(AppCopy.pick(language, "ঠিক আছে", "OK"))
                }
            },
        )
    }
}
