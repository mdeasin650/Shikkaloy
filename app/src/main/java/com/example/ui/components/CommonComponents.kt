package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSerialization
import com.example.model.DifficultyLevel
import com.example.model.QuestionType

@Composable
fun BilingualToggleButton(
    language: AppLanguage,
    onToggle: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val next = if (language == AppLanguage.BANGLA) AppLanguage.ENGLISH else AppLanguage.BANGLA
    Surface(
        onClick = { onToggle(next) },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.testTag("language_toggle_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = AppCopy.pick(language, "ভাষা পরিবর্তন", "Switch language"),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (language == AppLanguage.BANGLA) "বাংলা / EN" else "EN / বাংলা",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
fun FirebaseAiNoticeBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = AppCopy.pick(
                        language,
                        "নমুনা AI প্রিভিউ মোড (Firebase প্রয়োজন)",
                        "Sample AI Preview Mode (Firebase Required)",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = AppCopy.pick(
                        language,
                        "লাইভ Google Gemini AI প্রশ্ন ও উত্তর তৈরি করতে Firebase AI Logic সক্রিয় করা প্রয়োজন। বর্তমানে নির্বাচিত শ্রেণি, অধ্যায় ও প্রশ্নের ধরন অনুযায়ী স্পষ্টভাবে চিহ্নিত নমুনা প্রশ্ন তৈরি হচ্ছে।",
                        "Live Google Gemini AI features require enabling Firebase AI Logic. Currently generating clearly labeled curriculum-aligned sample responses.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
fun <T> SelectorDropdownField(
    label: String,
    selectedText: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "selector_dropdown",
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = label,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            singleLine = true,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(4.dp))
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(optionLabel(item)) },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionCardItem(
    question: QuestionEntity,
    language: AppLanguage,
    isInActivePaper: Boolean,
    onAddOrRemoveFromPaper: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onGenerateAnswer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val qType = QuestionType.entries.firstOrNull { it.name == question.questionType } ?: QuestionType.SHORT_ANSWER
    val diff = DifficultyLevel.entries.firstOrNull { it.name == question.difficulty } ?: DifficultyLevel.MEDIUM
    val options = remember(question.optionsJoined) { QuestionSerialization.decodeOptions(question.optionsJoined) }
    val creativeParts = remember(question.creativePartsJson) { QuestionSerialization.decodeCreativeParts(question.creativePartsJson) }
    val optLettersBn = listOf("ক)", "খ)", "গ)", "ঘ)")
    val optLettersEn = listOf("a)", "b)", "c)", "d)")

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isInActivePaper) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TagBadge(
                    text = AppCopy.pick(
                        language,
                        "শ্রেণি ${AppCopy.formatNumber(language, question.classLevel)}",
                        "Class ${question.classLevel}",
                    ),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                TagBadge(
                    text = question.subjectName,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
                TagBadge(
                    text = qType.label(language),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                TagBadge(
                    text = "${diff.label(language)} • ${AppCopy.formatMarks(language, question.marks)} ${AppCopy.pick(language, "নম্বর", "m")}",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }

            Text(
                text = question.stemText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )

            if (options.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    options.forEachIndexed { idx, opt ->
                        val pfx = if (language == AppLanguage.BANGLA) optLettersBn.getOrElse(idx) { "${idx + 1})" }
                        else optLettersEn.getOrElse(idx) { "${idx + 1})" }
                        Text(
                            text = "$pfx $opt",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (creativeParts.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    creativeParts.forEach { part ->
                        val lbl = if (language == AppLanguage.BANGLA) part.labelBn else part.labelEn
                        Text(
                            text = "($lbl) ${part.questionText}  [${AppCopy.formatMarks(language, part.marks)}]",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (question.correctAnswer.isNotBlank()) {
                Text(
                    text = "${AppCopy.pick(language, "উত্তর", "Answer")}: ${question.correctAnswer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (question.sourceReference.isNotBlank()) {
                Text(
                    text = "${AppCopy.pick(language, "সূত্র", "Source")}: ${question.sourceReference}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isInActivePaper) {
                        FilledTonalButton(
                            onClick = onAddOrRemoveFromPaper,
                            modifier = Modifier.testTag("toggle_paper_question_${question.id}"),
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppCopy.pick(language, "যুক্ত আছে", "In Paper"))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onAddOrRemoveFromPaper,
                            modifier = Modifier.testTag("toggle_paper_question_${question.id}"),
                        ) {
                            Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppCopy.pick(language, "প্রশ্নপত্রে দিন", "Add to Paper"))
                        }
                    }
                    TextButton(
                        onClick = onGenerateAnswer,
                        modifier = Modifier.testTag("ai_answer_button_${question.id}"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppCopy.pick(language, "উত্তর", "Answer"))
                    }
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_question_${question.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = AppCopy.pick(language, "সম্পাদনা", "Edit"))
                    }
                    IconButton(onClick = onDuplicate, modifier = Modifier.testTag("duplicate_question_${question.id}")) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = AppCopy.pick(language, "কপি", "Duplicate"))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_question_${question.id}")) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = AppCopy.pick(language, "মুছুন", "Delete"),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TagBadge(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
