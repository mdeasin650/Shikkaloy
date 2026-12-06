package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.local.CollectionEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectEntity
import com.example.model.BloomLevel
import com.example.model.CreativeSubQuestion
import com.example.model.DifficultyLevel
import com.example.model.ExamType
import com.example.model.QuestionType
import com.example.ui.AiState
import com.example.ui.components.QuestionCardItem
import com.example.ui.components.SelectorDropdownField

@Composable
fun QuestionBankScreen(
    language: AppLanguage,
    questions: List<QuestionEntity>,
    subjects: List<SubjectEntity>,
    collections: List<CollectionEntity>,
    activePaperQuestionIds: List<Long>,
    aiState: AiState,
    onToggleQuestionInPaper: (Long) -> Unit,
    onSaveQuestion: (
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
    onDuplicateQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit,
    onGenerateAiAnswer: (QuestionEntity) -> Unit,
    onCreateCollection: (name: String, desc: String, classLevel: Int, subject: String) -> Unit,
    onExportBank: (items: List<QuestionEntity>, asJson: Boolean) -> Unit,
    onImportBankJson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var filterClass by remember { mutableStateOf<Int?>(null) }
    var filterType by remember { mutableStateOf<QuestionType?>(null) }
    var filterDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var filterCollection by remember { mutableStateOf<String?>(null) }

    var editingQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var answerDialogQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
    var showNewCollectionDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    val filtered = remember(questions, searchQuery, filterClass, filterType, filterDifficulty, filterCollection) {
        questions.filter { q ->
            val matchesSearch = searchQuery.isBlank() ||
                q.stemText.contains(searchQuery, ignoreCase = true) ||
                q.chapterName.contains(searchQuery, ignoreCase = true) ||
                q.subjectName.contains(searchQuery, ignoreCase = true) ||
                q.topic.contains(searchQuery, ignoreCase = true)
            val matchesClass = filterClass == null || q.classLevel == filterClass
            val matchesType = filterType == null || q.questionType == filterType?.name
            val matchesDiff = filterDifficulty == null || q.difficulty == filterDifficulty?.name
            val matchesCol = filterCollection == null || q.collectionName == filterCollection
            matchesSearch && matchesClass && matchesType && matchesDiff && matchesCol
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingQuestion = null
                    showEditorDialog = true
                },
                modifier = Modifier.testTag("add_manual_question_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = AppCopy.pick(language, "নতুন প্রশ্ন", "Add Question"))
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        placeholder = {
                            Text(
                                AppCopy.pick(
                                    language,
                                    "প্রশ্ন, অধ্যায়, বিষয় বা টপিক খুঁজুন...",
                                    "Search questions, chapters, subjects...",
                                )
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_bank_search"),
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectorDropdownField(
                            label = AppCopy.pick(language, "শ্রেণি", "Class"),
                            selectedText = filterClass?.let { AppCopy.formatNumber(language, it) }
                                ?: AppCopy.pick(language, "সব", "All"),
                            options = listOf<Int?>(null) + (1..12).toList(),
                            optionLabel = { cls ->
                                cls?.let { "${AppCopy.pick(language, "শ্রেণি", "Class")} ${AppCopy.formatNumber(language, it)}" }
                                    ?: AppCopy.pick(language, "সব শ্রেণি", "All Classes")
                            },
                            onSelect = { filterClass = it },
                            modifier = Modifier.weight(0.9f),
                        )
                        SelectorDropdownField(
                            label = AppCopy.pick(language, "ধরন", "Type"),
                            selectedText = filterType?.label(language) ?: AppCopy.pick(language, "সব", "All"),
                            options = listOf<QuestionType?>(null) + QuestionType.entries,
                            optionLabel = { it?.label(language) ?: AppCopy.pick(language, "সব ধরন", "All Types") },
                            onSelect = { filterType = it },
                            modifier = Modifier.weight(1.3f),
                        )
                        SelectorDropdownField(
                            label = AppCopy.pick(language, "কঠিন্য", "Difficulty"),
                            selectedText = filterDifficulty?.label(language) ?: AppCopy.pick(language, "সব", "All"),
                            options = listOf<DifficultyLevel?>(null) + DifficultyLevel.entries,
                            optionLabel = { it?.label(language) ?: AppCopy.pick(language, "সব", "All") },
                            onSelect = { filterDifficulty = it },
                            modifier = Modifier.weight(0.9f),
                        )
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filterCollection == null,
                                onClick = { filterCollection = null },
                                label = { Text(AppCopy.pick(language, "সব কালেকশন", "All Collections")) },
                            )
                        }
                        items(collections) { col ->
                            FilterChip(
                                selected = filterCollection == col.name,
                                onClick = { filterCollection = if (filterCollection == col.name) null else col.name },
                                label = { Text(col.name) },
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showNewCollectionDialog = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppCopy.pick(language, "কালেকশন", "Collection"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onExportBank(filtered, false) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("CSV", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onExportBank(filtered, true) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("JSON", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppCopy.pick(language, "ইম্পোর্ট", "Import"), maxLines = 1)
                        }
                    }
                }

                item {
                    Text(
                        text = AppCopy.pick(
                            language,
                            "মোট ${AppCopy.formatNumber(language, filtered.size)}টি প্রশ্ন",
                            "Showing ${filtered.size} question(s)",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                items(filtered, key = { it.id }) { q ->
                    QuestionCardItem(
                        question = q,
                        language = language,
                        isInActivePaper = q.id in activePaperQuestionIds,
                        onAddOrRemoveFromPaper = { onToggleQuestionInPaper(q.id) },
                        onEdit = {
                            editingQuestion = q
                            showEditorDialog = true
                        },
                        onDuplicate = { onDuplicateQuestion(q) },
                        onDelete = { onDeleteQuestion(q) },
                        onGenerateAnswer = {
                            answerDialogQuestion = q
                            onGenerateAiAnswer(q)
                        },
                    )
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showEditorDialog) {
        ManualQuestionEditorDialog(
            language = language,
            existing = editingQuestion,
            subjects = subjects,
            onDismiss = { showEditorDialog = false },
            onSave = { id, cls, sub, book, chap, topic, type, diff, bloom, exam, marks, stem, opts, cq, ans, exp, src, col, addPaper ->
                onSaveQuestion(id, cls, sub, book, chap, topic, type, diff, bloom, exam, marks, stem, opts, cq, ans, exp, src, col, addPaper)
                showEditorDialog = false
            },
        )
    }

    answerDialogQuestion?.let { q ->
        AiAnswerDialog(
            language = language,
            question = q,
            aiState = aiState,
            onDismiss = { answerDialogQuestion = null },
        )
    }

    if (showNewCollectionDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCollectionDialog = false },
            title = { Text(AppCopy.pick(language, "নতুন কালেকশন তৈরি", "New Collection")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(AppCopy.pick(language, "নাম", "Name")) },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(AppCopy.pick(language, "বিবরণ", "Description")) },
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCollection(name, desc, 9, "")
                        showNewCollectionDialog = false
                    },
                    enabled = name.isNotBlank(),
                ) {
                    Text(AppCopy.pick(language, "তৈরি করুন", "Create"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCollectionDialog = false }) {
                    Text(AppCopy.pick(language, "বাতিল", "Cancel"))
                }
            },
        )
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(AppCopy.pick(language, "JSON প্রশ্ন ইম্পোর্ট", "Import Questions (JSON)")) },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text(AppCopy.pick(language, "JSON অ্যারে পেস্ট করুন", "Paste exported JSON array")) },
                    minLines = 5,
                    maxLines = 8,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBankJson(jsonInput)
                        showImportDialog = false
                    },
                    enabled = jsonInput.isNotBlank(),
                ) {
                    Text(AppCopy.pick(language, "ইম্পোর্ট", "Import"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(AppCopy.pick(language, "বাতিল", "Cancel"))
                }
            },
        )
    }
}
