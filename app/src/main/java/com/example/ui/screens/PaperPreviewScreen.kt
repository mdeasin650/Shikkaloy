package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSerialization
import com.example.model.DocumentMode
import com.example.model.PageOrientation
import com.example.model.PageSizeOption
import com.example.model.PaperSet
import com.example.model.QuestionType
import com.example.ui.PaperBuilderState
import com.example.ui.components.SelectorDropdownField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperPreviewScreen(
    uiLanguage: AppLanguage,
    draft: PaperBuilderState,
    questions: List<QuestionEntity>,
    onUpdateDraft: ((PaperBuilderState) -> PaperBuilderState) -> Unit,
    onSharePdf: () -> Unit,
    onPrintPaper: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val paperLang = draft.paperLanguage
    val totalMarks = remember(questions, draft.customMarks) {
        questions.sumOf { draft.customMarks[it.id] ?: it.marks }
    }
    val optLettersBn = listOf("ক)", "খ)", "গ)", "ঘ)")
    val optLettersEn = listOf("a)", "b)", "c)", "d)")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(AppCopy.pick(uiLanguage, "প্রিন্ট ও PDF স্টুডিও", "Print & PDF Studio")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("preview_back_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = AppCopy.pick(uiLanguage, "ফিরুন", "Back"),
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onSharePdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("download_share_pdf_btn"),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppCopy.pick(uiLanguage, "PDF ডাউনলোড / শেয়ার", "Export PDF"))
                    }
                    Button(
                        onClick = onPrintPaper,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_directly_btn"),
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppCopy.pick(uiLanguage, "সরাসরি প্রিন্ট", "Print Now"))
                    }
                }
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Layout & Print Controls
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectorDropdownField(
                                    label = AppCopy.pick(uiLanguage, "ডকুমেন্ট মোড", "Document Mode"),
                                    selectedText = draft.documentMode.label(uiLanguage),
                                    options = DocumentMode.entries,
                                    optionLabel = { it.label(uiLanguage) },
                                    onSelect = { m -> onUpdateDraft { it.copy(documentMode = m) } },
                                    modifier = Modifier.weight(1.3f),
                                )
                                SelectorDropdownField(
                                    label = AppCopy.pick(uiLanguage, "প্রশ্ন সেট", "Set"),
                                    selectedText = draft.paperSet.label(uiLanguage),
                                    options = PaperSet.entries,
                                    optionLabel = { it.label(uiLanguage) },
                                    onSelect = { s -> onUpdateDraft { it.copy(paperSet = s) } },
                                    modifier = Modifier.weight(0.9f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectorDropdownField(
                                    label = AppCopy.pick(uiLanguage, "কাগজের আকার", "Page Size"),
                                    selectedText = draft.pageSize.label(uiLanguage),
                                    options = PageSizeOption.entries,
                                    optionLabel = { it.label(uiLanguage) },
                                    onSelect = { p -> onUpdateDraft { it.copy(pageSize = p) } },
                                    modifier = Modifier.weight(1f),
                                )
                                SelectorDropdownField(
                                    label = AppCopy.pick(uiLanguage, "দিক", "Orientation"),
                                    selectedText = draft.orientation.label(uiLanguage),
                                    options = PageOrientation.entries,
                                    optionLabel = { it.label(uiLanguage) },
                                    onSelect = { o -> onUpdateDraft { it.copy(orientation = o) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectorDropdownField(
                                    label = AppCopy.pick(uiLanguage, "প্রশ্নপত্রের ভাষা", "Paper Language"),
                                    selectedText = if (paperLang == AppLanguage.BANGLA) "বাংলা" else "English",
                                    options = AppLanguage.entries,
                                    optionLabel = { it.labelBn },
                                    onSelect = { l -> onUpdateDraft { it.copy(paperLanguage = l) } },
                                    modifier = Modifier.weight(1f),
                                )
                                SelectorDropdownField(
                                    label = AppCopy.pick(uiLanguage, "ফন্ট সাইজ", "Font Size"),
                                    selectedText = "${draft.fontSizeSp} pt",
                                    options = listOf(10, 11, 12, 13, 14),
                                    optionLabel = { "$it pt" },
                                    onSelect = { sz -> onUpdateDraft { it.copy(fontSizeSp = sz) } },
                                    modifier = Modifier.weight(0.8f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    AppCopy.pick(uiLanguage, "প্রতিটি প্রশ্নের নম্বর দেখান", "Show marks per question"),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Switch(
                                    checked = draft.showMarksPerQuestion,
                                    onCheckedChange = { c -> onUpdateDraft { it.copy(showMarksPerQuestion = c) } },
                                )
                            }
                        }
                    }
                }

                // Crisp White Print Sheet Preview
                item {
                    Surface(
                        color = Color.White,
                        contentColor = Color(0xFF111111),
                        shape = RoundedCornerShape(6.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, Color(0xFFD0D5D2)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = draft.institutionName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = Color.Black,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = "${draft.examName} (${draft.academicYear})" + when (draft.documentMode) {
                                    DocumentMode.QUESTION_PAPER -> ""
                                    DocumentMode.ANSWER_SHEET -> AppCopy.pick(paperLang, " — উত্তরপত্র", " — Answer Sheet")
                                    DocumentMode.WITH_ANSWERS -> AppCopy.pick(paperLang, " — উত্তরসহ", " — With Answers")
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF222222),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${AppCopy.pick(paperLang, "শ্রেণি", "Class")}: ${AppCopy.formatNumber(paperLang, draft.classLevel)} | ${draft.subjectName}",
                                    fontSize = draft.fontSizeSp.sp,
                                    color = Color.Black,
                                )
                                Text(
                                    text = if (paperLang == AppLanguage.BANGLA) draft.paperSet.bn else draft.paperSet.en,
                                    fontSize = draft.fontSizeSp.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${AppCopy.pick(paperLang, "সময়", "Time")}: ${draft.durationText}",
                                    fontSize = draft.fontSizeSp.sp,
                                    color = Color.Black,
                                )
                                Text(
                                    text = "${AppCopy.pick(paperLang, "পূর্ণমান", "Full Marks")}: ${AppCopy.formatMarks(paperLang, totalMarks)}",
                                    fontSize = draft.fontSizeSp.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                )
                            }
                            if (draft.showStudentFields && draft.documentMode != DocumentMode.ANSWER_SHEET) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF6F7F6), RoundedCornerShape(4.dp))
                                        .padding(8.dp),
                                ) {
                                    Text(
                                        text = AppCopy.pick(
                                            paperLang,
                                            "নাম: _____________________   রোল: _______   রেজি. নং: ________",
                                            "Name: _____________________   Roll: _______   Reg. No: ________",
                                        ),
                                        fontSize = (draft.fontSizeSp - 1).sp,
                                        color = Color.Black,
                                    )
                                }
                            }
                            if (draft.headerNote.isNotBlank()) {
                                Text(
                                    text = draft.headerNote,
                                    fontSize = (draft.fontSizeSp - 1).sp,
                                    color = Color(0xFF333333),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            questions.forEachIndexed { idx, q ->
                                val qNum = AppCopy.formatNumber(paperLang, idx + 1)
                                val qMarks = draft.customMarks[q.id] ?: q.marks
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "$qNum. ${q.stemText}",
                                            fontSize = draft.fontSizeSp.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.Black,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (draft.showMarksPerQuestion) {
                                            Text(
                                                text = AppCopy.formatMarks(paperLang, qMarks),
                                                fontSize = draft.fontSizeSp.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                modifier = Modifier.padding(start = 8.dp),
                                            )
                                        }
                                    }

                                    if (draft.documentMode != DocumentMode.ANSWER_SHEET) {
                                        val opts = QuestionSerialization.decodeOptions(q.optionsJoined)
                                        opts.forEachIndexed { oIdx, opt ->
                                            val pfx = if (q.questionType == QuestionType.MCQ.name) {
                                                if (paperLang == AppLanguage.BANGLA) optLettersBn.getOrElse(oIdx) { "${oIdx + 1})" }
                                                else optLettersEn.getOrElse(oIdx) { "${oIdx + 1})" }
                                            } else "•"
                                            Text(
                                                text = "   $pfx $opt",
                                                fontSize = draft.fontSizeSp.sp,
                                                color = Color(0xFF1E1E1E),
                                            )
                                        }

                                        val creative = QuestionSerialization.decodeCreativeParts(q.creativePartsJson)
                                        creative.forEach { part ->
                                            val lbl = if (paperLang == AppLanguage.BANGLA) part.labelBn else part.labelEn
                                            val pMarks = if (draft.showMarksPerQuestion) "  [${AppCopy.formatMarks(paperLang, part.marks)}]" else ""
                                            Text(
                                                text = "  ($lbl) ${part.questionText}$pMarks",
                                                fontSize = draft.fontSizeSp.sp,
                                                color = Color(0xFF1E1E1E),
                                            )
                                        }
                                    }

                                    if (draft.documentMode != DocumentMode.QUESTION_PAPER) {
                                        val creative = QuestionSerialization.decodeCreativeParts(q.creativePartsJson)
                                        val ansLine = if (creative.isNotEmpty()) {
                                            creative.joinToString("\n") { p ->
                                                val lbl = if (paperLang == AppLanguage.BANGLA) p.labelBn else p.labelEn
                                                "  ($lbl) ${p.answerText}"
                                            }
                                        } else q.correctAnswer

                                        Text(
                                            text = "${AppCopy.pick(paperLang, "উত্তর", "Answer")}: $ansLine",
                                            fontSize = (draft.fontSizeSp - 0.5f).sp,
                                            color = Color(0xFF0D5C4B),
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(start = 10.dp, top = 2.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
