package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.local.QuestionPaperEntity
import com.example.data.local.QuestionSerialization
import com.example.data.local.UserSettings
import com.example.model.EducationBoard
import com.example.model.PageOrientation
import com.example.model.PageSizeOption
import com.example.model.PaperSet
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.SelectorDropdownField
import com.example.ui.components.TagBadge

@Composable
fun SavedPapersScreen(
    language: AppLanguage,
    papers: List<QuestionPaperEntity>,
    onOpenInBuilder: (QuestionPaperEntity) -> Unit,
    onExportPdf: (QuestionPaperEntity) -> Unit,
    onPrintPaper: (QuestionPaperEntity) -> Unit,
    onDuplicateSet: (QuestionPaperEntity, PaperSet) -> Unit,
    onDeletePaper: (QuestionPaperEntity) -> Unit,
    onCreateNewPaper: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = AppCopy.pick(
                            language,
                            "সংরক্ষিত প্রশ্নপত্র (${AppCopy.formatNumber(language, papers.size)})",
                            "Saved Question Papers (${papers.size})",
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Button(onClick = onCreateNewPaper) {
                        Text(AppCopy.pick(language, "+ নতুন প্রশ্নপত্র", "+ New Paper"))
                    }
                }
            }

            if (papers.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = AppCopy.pick(language, "কোনো প্রশ্নপত্র সংরক্ষিত নেই", "No saved papers yet"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = AppCopy.pick(
                                    language,
                                    "প্রশ্নপত্র বিল্ডারে প্রশ্ন যুক্ত করে সংরক্ষণ করলে সেগুলো এখানে দেখাবে এবং পরবর্তীতে সেট খ/গ তৈরি করা যাবে।",
                                    "Save papers from the Paper Builder to access them anytime and generate Set B/C copies.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            } else {
                items(papers, key = { it.id }) { paper ->
                    val qCount = QuestionSerialization.decodeQuestionIds(paper.questionIdsCsv).size
                    val pSet = PaperSet.entries.firstOrNull { it.name == paper.paperSet } ?: PaperSet.SET_A
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                        text = "${AppCopy.pick(language, "শ্রেণি", "Class")} ${AppCopy.formatNumber(language, paper.classLevel)}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    TagBadge(
                                        text = pSet.label(language),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                IconButton(onClick = { onDeletePaper(paper) }) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete saved paper",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                            Text(paper.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${paper.institutionName} • ${paper.subjectName} • ${AppCopy.formatNumber(language, qCount)} ${AppCopy.pick(language, "টি প্রশ্ন", "questions")} • ${paper.examDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenInBuilder(paper) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(AppCopy.pick(language, "সম্পাদনা", "Edit"), maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onExportPdf(paper) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF", maxLines = 1)
                                }
                                Button(
                                    onClick = { onPrintPaper(paper) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(AppCopy.pick(language, "প্রিন্ট", "Print"), maxLines = 1)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val nextSet = if (pSet == PaperSet.SET_A) PaperSet.SET_B else PaperSet.SET_C
                                OutlinedButton(
                                    onClick = { onDuplicateSet(paper, nextSet) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        AppCopy.pick(
                                            language,
                                            "শাফল করে ${nextSet.bn} তৈরি করুন",
                                            "Duplicate & Shuffle as ${nextSet.en}",
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSaveProfile: (
        teacherName: String,
        institutionName: String,
        institutionLogoUri: String,
        defaultBoard: EducationBoard,
        defaultClass: Int,
        defaultPageSize: PageSizeOption,
        defaultOrientation: PageOrientation,
        defaultFontSizeSp: Int,
        localEmail: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = settings.appLanguage
    var teacherName by remember(settings.teacherName) { mutableStateOf(settings.teacherName) }
    var institutionName by remember(settings.institutionName) { mutableStateOf(settings.institutionName) }
    var logoUri by remember(settings.institutionLogoUri) { mutableStateOf(settings.institutionLogoUri) }
    var localEmail by remember(settings.localAccountEmail) { mutableStateOf(settings.localAccountEmail) }
    var defaultBoard by remember(settings.defaultBoard) { mutableStateOf(settings.defaultBoard) }
    var defaultClass by remember(settings.defaultClassLevel) { mutableIntStateOf(settings.defaultClassLevel) }
    var defaultPageSize by remember(settings.defaultPageSize) { mutableStateOf(settings.defaultPageSize) }
    var defaultOrientation by remember(settings.defaultOrientation) { mutableStateOf(settings.defaultOrientation) }
    var defaultFontSize by remember(settings.defaultFontSizeSp) { mutableIntStateOf(settings.defaultFontSizeSp) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) logoUri = uri.toString()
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
                FirebaseAiNoticeBanner(language = lang)
            }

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
                            text = AppCopy.pick(lang, "অ্যাপ ও প্রদর্শনের সেটিংস", "App Language & Theme"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        SelectorDropdownField(
                            label = AppCopy.pick(lang, "অ্যাপের ভাষা", "App Language"),
                            selectedText = if (lang == AppLanguage.BANGLA) "বাংলা (Bangla)" else "English",
                            options = AppLanguage.entries,
                            optionLabel = { "${it.labelBn} (${it.labelEn})" },
                            onSelect = onSetLanguage,
                            testTag = "settings_language_dropdown",
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(AppCopy.pick(lang, "ডার্ক থিম (Dark Mode)", "Dark Theme"), style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = settings.darkTheme, onCheckedChange = onSetDarkTheme)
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
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = AppCopy.pick(lang, "শিক্ষক ও প্রতিষ্ঠানের প্রোফাইল", "Teacher & Institution Profile"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedTextField(
                            value = teacherName,
                            onValueChange = { teacherName = it },
                            label = { Text(AppCopy.pick(lang, "শিক্ষক / প্রশ্ন প্রণেতার নাম", "Teacher Name")) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = institutionName,
                            onValueChange = { institutionName = it },
                            label = { Text(AppCopy.pick(lang, "প্রতিষ্ঠানের নাম", "Institution Name")) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = localEmail,
                            onValueChange = { localEmail = it },
                            label = { Text(AppCopy.pick(lang, "ইমেইল / যোগাযোগ (ঐচ্ছিক)", "Contact Email (optional)")) },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (logoUri.isNotBlank()) {
                                AsyncImage(
                                    model = Uri.parse(logoUri),
                                    contentDescription = "Institution logo",
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    logoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            ) {
                                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AppCopy.pick(lang, "প্রতিষ্ঠানের লোগো নির্বাচন", "Pick Institution Logo"))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(lang, "ডিফল্ট বোর্ড", "Default Board"),
                                selectedText = defaultBoard.label(lang),
                                options = EducationBoard.entries,
                                optionLabel = { it.label(lang) },
                                onSelect = { defaultBoard = it },
                                modifier = Modifier.weight(1.3f),
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(lang, "ডিফল্ট শ্রেণি", "Default Class"),
                                selectedText = AppCopy.formatNumber(lang, defaultClass),
                                options = (1..12).toList(),
                                optionLabel = { AppCopy.formatNumber(lang, it) },
                                onSelect = { defaultClass = it },
                                modifier = Modifier.weight(0.7f),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectorDropdownField(
                                label = AppCopy.pick(lang, "কাগজের আকার", "Page Size"),
                                selectedText = defaultPageSize.label(lang),
                                options = PageSizeOption.entries,
                                optionLabel = { it.label(lang) },
                                onSelect = { defaultPageSize = it },
                                modifier = Modifier.weight(1f),
                            )
                            SelectorDropdownField(
                                label = AppCopy.pick(lang, "দিক", "Orientation"),
                                selectedText = defaultOrientation.label(lang),
                                options = PageOrientation.entries,
                                optionLabel = { it.label(lang) },
                                onSelect = { defaultOrientation = it },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        SelectorDropdownField(
                            label = AppCopy.pick(lang, "ডিফল্ট ফন্ট সাইজ", "Default Font Size"),
                            selectedText = "$defaultFontSize pt",
                            options = listOf(10, 11, 12, 13, 14),
                            optionLabel = { "$it pt" },
                            onSelect = { defaultFontSize = it },
                        )

                        Button(
                            onClick = {
                                onSaveProfile(
                                    teacherName,
                                    institutionName,
                                    logoUri,
                                    defaultBoard,
                                    defaultClass,
                                    defaultPageSize,
                                    defaultOrientation,
                                    defaultFontSize,
                                    localEmail,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_settings_btn"),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppCopy.pick(lang, "প্রোফাইল ও সেটিংস সংরক্ষণ", "Save Profile & Defaults"))
                        }
                    }
                }
            }
        }
    }
}
