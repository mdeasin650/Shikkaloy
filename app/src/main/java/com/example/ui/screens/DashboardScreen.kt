package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.local.CollectionEntity
import com.example.data.local.QuestionPaperEntity
import com.example.data.local.TextbookEntity
import com.example.data.local.UserSettings

@Composable
fun DashboardScreen(
    settings: UserSettings,
    totalPapers: Int,
    totalQuestions: Int,
    totalTextbooks: Int,
    recentPapers: List<QuestionPaperEntity>,
    recentTextbooks: List<TextbookEntity>,
    collections: List<CollectionEntity>,
    activePaperQuestionCount: Int,
    onNavigateToPaperBuilder: () -> Unit,
    onNavigateToAiGenerator: () -> Unit,
    onNavigateToQuestionBank: () -> Unit,
    onNavigateToTextbooks: () -> Unit,
    onNavigateToSavedPapers: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenPaper: (QuestionPaperEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = settings.appLanguage

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Editorial Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_curriculum),
                                contentDescription = AppCopy.pick(lang, "শিক্ষাক্রম হিরো ব্যানার", "Curriculum hero illustration"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.08f),
                                                Color(0xFF0A3D31).copy(alpha = 0.86f),
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = settings.institutionName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFFFE5BE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = AppCopy.pick(
                                        lang,
                                        "স্বাগতম, ${settings.teacherName}",
                                        "Welcome, ${settings.teacherName}",
                                    ),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = AppCopy.pick(
                                        lang,
                                        "১ম–১২শ শ্রেণি • বাংলাদেশ জাতীয় শিক্ষাক্রম (NCTB)",
                                        "Class 1–12 • Bangladesh National Curriculum",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onNavigateToPaperBuilder,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hero_create_paper_btn"),
                            ) {
                                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = AppCopy.pick(
                                        lang,
                                        "প্রশ্নপত্র তৈরি (${AppCopy.formatNumber(lang, activePaperQuestionCount)})",
                                        "Build Paper ($activePaperQuestionCount)",
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            FilledTonalButton(
                                onClick = onNavigateToAiGenerator,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hero_ai_generator_btn"),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = AppCopy.pick(lang, "AI প্রশ্ন তৈরি", "AI Generator"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatTile(
                        title = AppCopy.pick(lang, "সংরক্ষিত প্রশ্নপত্র", "Saved Papers"),
                        value = AppCopy.formatNumber(lang, totalPapers),
                        icon = Icons.Filled.Description,
                        onClick = onNavigateToSavedPapers,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        title = AppCopy.pick(lang, "প্রশ্ন ব্যাংক", "Question Bank"),
                        value = AppCopy.formatNumber(lang, totalQuestions),
                        icon = Icons.Filled.Quiz,
                        onClick = onNavigateToQuestionBank,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        title = AppCopy.pick(lang, "পাঠ্যবই", "Textbooks"),
                        value = AppCopy.formatNumber(lang, totalTextbooks),
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        onClick = onNavigateToTextbooks,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Quick Actions Grid
            item {
                Text(
                    text = AppCopy.pick(lang, "দ্রুত কাজের মেনু", "Quick Workspace"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionCard(
                            title = AppCopy.pick(lang, "ম্যানুয়াল প্রশ্ন এডিটর", "Manual Editor"),
                            subtitle = AppCopy.pick(lang, "সৃজনশীল ও MCQ যোগ", "Write MCQ / CQ"),
                            icon = Icons.Filled.EditNote,
                            onClick = onNavigateToQuestionBank,
                            testTag = "quick_manual_editor",
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            title = AppCopy.pick(lang, "পাঠ্যবই ও PDF", "Textbook Library"),
                            subtitle = AppCopy.pick(lang, "PDF আপলোড ও অধ্যায়", "Upload PDF & chapters"),
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            onClick = onNavigateToTextbooks,
                            testTag = "quick_textbooks",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionCard(
                            title = AppCopy.pick(lang, "প্রিন্ট ও PDF এক্সপোর্ট", "Print & PDF Studio"),
                            subtitle = AppCopy.pick(lang, "A4 / Legal ও সেট ক/খ/গ", "Sets A/B/C & Answers"),
                            icon = Icons.Filled.Print,
                            onClick = onNavigateToPaperBuilder,
                            testTag = "quick_print_studio",
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            title = AppCopy.pick(lang, "প্রতিষ্ঠান ও সেটিংস", "Institution & Settings"),
                            subtitle = AppCopy.pick(lang, "লোগো, বোর্ড ও ভাষা", "Logo, board & theme"),
                            icon = Icons.Filled.Settings,
                            onClick = onNavigateToSettings,
                            testTag = "quick_settings",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Collections
            if (collections.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = AppCopy.pick(lang, "প্রশ্ন কালেকশন", "Question Collections"),
                        actionText = AppCopy.pick(lang, "সব দেখুন", "View All"),
                        onAction = onNavigateToQuestionBank,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(collections) { col ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .width(210.dp)
                                    .clickable { onNavigateToQuestionBank() },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmarks,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Column {
                                        Text(
                                            text = col.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = col.subjectName.ifBlank { col.description },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Papers
            item {
                SectionHeader(
                    title = AppCopy.pick(lang, "সাম্প্রতিক প্রশ্নপত্র", "Recently Created Papers"),
                    actionText = AppCopy.pick(lang, "সব প্রশ্নপত্র", "All Papers"),
                    onAction = onNavigateToSavedPapers,
                )
                if (recentPapers.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppCopy.pick(lang, "এখনো কোনো প্রশ্নপত্র সংরক্ষিত নেই", "No saved papers yet"),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = AppCopy.pick(lang, "প্রশ্নপত্র বিল্ডারে গিয়ে প্রথম প্রশ্নপত্র তৈরি ও সংরক্ষণ করুন।", "Open the Paper Builder to assemble and save your first exam paper."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = onNavigateToPaperBuilder) {
                                Text(AppCopy.pick(lang, "শুরু করুন", "Start"))
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentPapers.take(4).forEach { paper ->
                            Card(
                                onClick = { onOpenPaper(paper) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FolderCopy,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Column {
                                            Text(
                                                text = paper.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${paper.subjectName} • ${AppCopy.pick(lang, "শ্রেণি", "Class")} ${AppCopy.formatNumber(lang, paper.classLevel)} • ${paper.examDate}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recently Used Textbooks
            if (recentTextbooks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = AppCopy.pick(lang, "সাম্প্রতিক পাঠ্যবই", "Recent Textbooks"),
                        actionText = AppCopy.pick(lang, "লাইব্রেরি", "Library"),
                        onAction = onNavigateToTextbooks,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(recentTextbooks.take(6)) { book ->
                            Card(
                                onClick = onNavigateToTextbooks,
                                modifier = Modifier.width(220.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.BANGLA) book.titleBn else book.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${AppCopy.pick(lang, "শ্রেণি", "Class")} ${AppCopy.formatNumber(lang, book.classLevel)} • ${book.edition}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
private fun StatTile(
    title: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TextButton(onClick = onAction) {
            Text(actionText)
        }
    }
}
