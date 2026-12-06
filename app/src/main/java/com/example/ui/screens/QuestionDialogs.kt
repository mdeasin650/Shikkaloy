package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSerialization
import com.example.data.local.SubjectEntity
import com.example.model.BloomLevel
import com.example.model.CreativeSubQuestion
import com.example.model.DifficultyLevel
import com.example.model.ExamType
import com.example.model.QuestionType
import com.example.ui.AiState
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.SelectorDropdownField

@Composable
fun ManualQuestionEditorDialog(
    language: AppLanguage,
    existing: QuestionEntity?,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (
        editingId: Long,
        classLevel: Int,
        subjectName: String,
        textbookName: String,
        chapterName: String,
        topic: String,
        questionType: QuestionType,
        difficulty: DifficultyLevel,
        bloomLevel: BloomLevel,
        examType: ExamType,
        marks: Double,
        stemText: String,
        options: List<String>,
        creativeParts: List<CreativeSubQuestion>,
        correctAnswer: String,
        explanation: String,
        sourceReference: String,
        collectionName: String,
        alsoAddToPaper: Boolean,
    ) -> Unit,
) {
    var classLevel by remember { mutableIntStateOf(existing?.classLevel ?: 9) }
    var subjectName by remember { mutableStateOf(existing?.subjectName ?: "পদার্থবিজ্ঞান") }
    var textbookName by remember { mutableStateOf(existing?.textbookName ?: "") }
    var chapterName by remember { mutableStateOf(existing?.chapterName ?: "অধ্যায় ১") }
    var topic by remember { mutableStateOf(existing?.topic ?: "") }
    var questionType by remember {
        mutableStateOf(
            existing?.let { q -> QuestionType.entries.firstOrNull { it.name == q.questionType } } ?: QuestionType.MCQ
        )
    }
    var difficulty by remember {
        mutableStateOf(
            existing?.let { q -> DifficultyLevel.entries.firstOrNull { it.name == q.difficulty } } ?: DifficultyLevel.MEDIUM
        )
    }
    var bloomLevel by remember {
        mutableStateOf(
            existing?.let { q -> BloomLevel.entries.firstOrNull { it.name == q.bloomLevel } } ?: BloomLevel.KNOWLEDGE
        )
    }
    var examType by remember {
        mutableStateOf(
            existing?.let { q -> ExamType.entries.firstOrNull { it.name == q.examType } } ?: ExamType.HALF_YEARLY
        )
    }
    var marksText by remember { mutableStateOf((existing?.marks ?: questionType.defaultMarks).toString()) }
    var stemText by remember { mutableStateOf(existing?.stemText ?: "") }

    val existingOpts = remember(existing) {
        existing?.let { QuestionSerialization.decodeOptions(it.optionsJoined) }.orEmpty()
    }
    var opt1 by remember { mutableStateOf(existingOpts.getOrElse(0) { "" }) }
    var opt2 by remember { mutableStateOf(existingOpts.getOrElse(1) { "" }) }
    var opt3 by remember { mutableStateOf(existingOpts.getOrElse(2) { "" }) }
    var opt4 by remember { mutableStateOf(existingOpts.getOrElse(3) { "" }) }

    val existingCreative = remember(existing) {
        existing?.let { QuestionSerialization.decodeCreativeParts(it.creativePartsJson) }.orEmpty()
    }
    var cqKa by remember { mutableStateOf(existingCreative.getOrNull(0)?.questionText ?: "") }
    var cqKha by remember { mutableStateOf(existingCreative.getOrNull(1)?.questionText ?: "") }
    var cqGa by remember { mutableStateOf(existingCreative.getOrNull(2)?.questionText ?: "") }
    var cqGha by remember { mutableStateOf(existingCreative.getOrNull(3)?.questionText ?: "") }

    var correctAnswer by remember { mutableStateOf(existing?.correctAnswer ?: "") }
    var explanation by remember { mutableStateOf(existing?.explanation ?: "") }
    var sourceReference by remember { mutableStateOf(existing?.sourceReference ?: "") }
    var collectionName by remember { mutableStateOf(existing?.collectionName ?: "General") }
    var alsoAddToPaper by remember { mutableStateOf(existing == null) }

    val classSubjects = remember(subjects, classLevel) {
        subjects.filter { it.classLevel == classLevel }.map { it.nameBn }.ifEmpty {
            listOf("বাংলা", "ইংরেজি", "গণিত", "বিজ্ঞান", "ICT")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) AppCopy.pick(language, "নতুন প্রশ্ন লিখুন", "Create Manual Question")
                else AppCopy.pick(language, "প্রশ্ন সম্পাদনা", "Edit Question"),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "শ্রেণি", "Class"),
                        selectedText = "${AppCopy.formatNumber(language, classLevel)}",
                        options = (1..12).toList(),
                        optionLabel = { AppCopy.formatNumber(language, it) },
                        onSelect = { classLevel = it },
                        modifier = Modifier.weight(0.6f),
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "বিষয়", "Subject"),
                        selectedText = subjectName,
                        options = classSubjects,
                        optionLabel = { it },
                        onSelect = { subjectName = it },
                        modifier = Modifier.weight(1.4f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chapterName,
                        onValueChange = { chapterName = it },
                        label = { Text(AppCopy.pick(language, "অধ্যায়", "Chapter")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text(AppCopy.pick(language, "টপিক", "Topic")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "ধরন", "Type"),
                        selectedText = questionType.label(language),
                        options = QuestionType.entries,
                        optionLabel = { it.label(language) },
                        onSelect = {
                            questionType = it
                            marksText = it.defaultMarks.toString()
                        },
                        modifier = Modifier.weight(1.3f),
                    )
                    OutlinedTextField(
                        value = marksText,
                        onValueChange = { marksText = it },
                        label = { Text(AppCopy.pick(language, "নম্বর", "Marks")) },
                        modifier = Modifier.weight(0.7f),
                        singleLine = true,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "কঠিন্য", "Difficulty"),
                        selectedText = difficulty.label(language),
                        options = DifficultyLevel.entries,
                        optionLabel = { it.label(language) },
                        onSelect = { difficulty = it },
                        modifier = Modifier.weight(1f),
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "পরীক্ষা", "Exam"),
                        selectedText = examType.label(language),
                        options = ExamType.entries,
                        optionLabel = { it.label(language) },
                        onSelect = { examType = it },
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = stemText,
                    onValueChange = { stemText = it },
                    label = {
                        Text(
                            if (questionType == QuestionType.CREATIVE)
                                AppCopy.pick(language, "উদ্দীপক লিখুন", "Creative Stimulus (উদ্দীপক)")
                            else AppCopy.pick(language, "প্রশ্ন লিখুন *", "Question Text *")
                        )
                    },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_question_stem_input"),
                )

                if (questionType == QuestionType.MCQ || questionType == QuestionType.MATCHING || questionType == QuestionType.TRUE_FALSE) {
                    Text(
                        text = AppCopy.pick(language, "বিকল্পসমূহ", "Options"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("ক / a") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("খ / b") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (questionType != QuestionType.TRUE_FALSE) {
                        OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("গ / c") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = opt4, onValueChange = { opt4 = it }, label = { Text("ঘ / d") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }

                if (questionType == QuestionType.CREATIVE) {
                    Text(
                        text = AppCopy.pick(language, "সৃজনশীল অংশ (ক–ঘ)", "Creative Parts (1+2+3+4)"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    OutlinedTextField(value = cqKa, onValueChange = { cqKa = it }, label = { Text("ক (জ্ঞানমূলক - ১)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cqKha, onValueChange = { cqKha = it }, label = { Text("খ (অনুধাবন - ২)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cqGa, onValueChange = { cqGa = it }, label = { Text("গ (প্রয়োগ - ৩)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cqGha, onValueChange = { cqGha = it }, label = { Text("ঘ (উচ্চতর দক্ষতা - ৪)") }, modifier = Modifier.fillMaxWidth())
                }

                OutlinedTextField(
                    value = correctAnswer,
                    onValueChange = { correctAnswer = it },
                    label = { Text(AppCopy.pick(language, "সঠিক উত্তর", "Correct Answer")) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text(AppCopy.pick(language, "ব্যাখ্যা (ঐচ্ছিক)", "Explanation (optional)")) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sourceReference,
                        onValueChange = { sourceReference = it },
                        label = { Text(AppCopy.pick(language, "সূত্র / পৃষ্ঠা", "Source / Page")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = collectionName,
                        onValueChange = { collectionName = it },
                        label = { Text(AppCopy.pick(language, "কালেকশন", "Collection")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alsoAddToPaper, onCheckedChange = { alsoAddToPaper = it })
                    Text(
                        text = AppCopy.pick(language, "সক্রিয় প্রশ্নপত্রেও যুক্ত করুন", "Also add to active paper"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opts = when (questionType) {
                        QuestionType.TRUE_FALSE -> listOf(opt1, opt2).filter { it.isNotBlank() }
                        QuestionType.MCQ, QuestionType.MATCHING -> listOf(opt1, opt2, opt3, opt4).filter { it.isNotBlank() }
                        else -> emptyList()
                    }
                    val creative = if (questionType == QuestionType.CREATIVE) {
                        listOf(
                            CreativeSubQuestion("ক", "a", BloomLevel.KNOWLEDGE, cqKa, "", 1.0),
                            CreativeSubQuestion("খ", "b", BloomLevel.COMPREHENSION, cqKha, "", 2.0),
                            CreativeSubQuestion("গ", "c", BloomLevel.APPLICATION, cqGa, "", 3.0),
                            CreativeSubQuestion("ঘ", "d", BloomLevel.HIGHER_ORDER, cqGha, "", 4.0),
                        )
                    } else emptyList()

                    onSave(
                        existing?.id ?: 0L,
                        classLevel,
                        subjectName,
                        textbookName.ifBlank { "$subjectName (শ্রেণি $classLevel)" },
                        chapterName,
                        topic,
                        questionType,
                        difficulty,
                        bloomLevel,
                        examType,
                        marksText.toDoubleOrNull() ?: questionType.defaultMarks,
                        stemText,
                        opts,
                        creative,
                        correctAnswer,
                        explanation,
                        sourceReference,
                        collectionName,
                        alsoAddToPaper,
                    )
                },
                enabled = stemText.isNotBlank(),
                modifier = Modifier.testTag("save_manual_question_btn"),
            ) {
                Text(AppCopy.pick(language, "সংরক্ষণ", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppCopy.pick(language, "বাতিল", "Cancel"))
            }
        },
    )
}

@Composable
fun AiAnswerDialog(
    language: AppLanguage,
    question: QuestionEntity,
    aiState: AiState,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(AppCopy.pick(language, "উত্তর ও সমাধান (AI)", "AI Answer & Solution"))
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FirebaseAiNoticeBanner(language = language)
                Text(
                    text = question.stemText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (aiState.isAnswering) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                        Text(AppCopy.pick(language, "উত্তর প্রস্তুত হচ্ছে...", "Preparing answer..."))
                    }
                } else {
                    aiState.answerResult?.let { res ->
                        Text(
                            text = "${AppCopy.pick(language, "সংক্ষিপ্ত উত্তর", "Short Answer")}: ${res.shortAnswer}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = res.detailedSolution,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "${AppCopy.pick(language, "ব্যাখ্যা", "Explanation")}: ${res.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(AppCopy.pick(language, "বন্ধ করুন", "Close"))
            }
        },
    )
}
