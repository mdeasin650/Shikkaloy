package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PostAdd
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.core.PdfTextbookHelper
import com.example.data.local.ChapterEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TextbookEntity
import com.example.model.EducationBoard
import com.example.ui.components.SelectorDropdownField
import com.example.ui.components.TagBadge

@Composable
fun TextbooksScreen(
    language: AppLanguage,
    subjects: List<SubjectEntity>,
    textbooks: List<TextbookEntity>,
    chapters: List<ChapterEntity>,
    onImportPdf: (uri: Uri, classLevel: Int, subjectName: String, title: String, edition: String, board: String) -> Unit,
    onAddManualBook: (classLevel: Int, subjectName: String, title: String, edition: String, board: String, sourceKind: String, attachmentUri: String, chTitle: String, chContent: String) -> Unit,
    onAddChapter: (textbookId: Long, number: Int, titleBn: String, titleEn: String, topics: String, content: String, pages: String) -> Unit,
    onAddCustomSubject: (classLevel: Int, nameBn: String, nameEn: String, category: String) -> Unit,
    onDeleteTextbook: (TextbookEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filterClass by remember { mutableStateOf<Int?>(null) }
    var searchText by remember { mutableStateOf("") }
    var activeTextbook by remember { mutableStateOf<TextbookEntity?>(null) }

    var pendingPdfUri by remember { mutableStateOf<Uri?>(null) }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }
    var showManualBookDialog by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) pendingPdfUri = uri
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) pendingImageUri = uri
    }

    val filteredBooks = remember(textbooks, filterClass, searchText) {
        textbooks.filter { b ->
            val clsOk = filterClass == null || b.classLevel == filterClass
            val qOk = searchText.isBlank() ||
                b.titleBn.contains(searchText, ignoreCase = true) ||
                b.titleEn.contains(searchText, ignoreCase = true) ||
                b.subjectName.contains(searchText, ignoreCase = true)
            clsOk && qOk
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
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = AppCopy.pick(
                                language,
                                "NCTB স্টার্টার বইগুলোতে পাঠ্যক্রমের অধ্যায় কাঠামো ও নমুনা দেওয়া আছে। আপনার ডিভাইস থেকে আসল PDF পাঠ্যবই বা স্ক্যানকৃত পৃষ্ঠার ছবি আপলোড করে অধ্যায় যুক্ত করুন।",
                                "NCTB Starter entries show curriculum structure samples. Upload your own PDF textbooks or scanned page photos to store full chapter text.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_pdf_textbook_btn"),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppCopy.pick(language, "PDF আপলোড", "Upload PDF"), maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_scan_image_btn"),
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppCopy.pick(language, "পৃষ্ঠার ছবি", "Page Photo"), maxLines = 1)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showManualBookDialog = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppCopy.pick(language, "নতুন বই লিখুন", "Manual Book"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showAddSubjectDialog = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppCopy.pick(language, "নতুন বিষয়", "Add Subject"), maxLines = 1)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        label = { Text(AppCopy.pick(language, "বই খুঁজুন", "Search books")) },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                    )
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "শ্রেণি", "Class"),
                        selectedText = filterClass?.let { AppCopy.formatNumber(language, it) }
                            ?: AppCopy.pick(language, "সব", "All"),
                        options = listOf<Int?>(null) + (1..12).toList(),
                        optionLabel = { cls ->
                            cls?.let { "${AppCopy.pick(language, "শ্রেণি", "Class")} ${AppCopy.formatNumber(language, it)}" }
                                ?: AppCopy.pick(language, "সব শ্রেণি", "All")
                        },
                        onSelect = { filterClass = it },
                        modifier = Modifier.weight(0.7f),
                    )
                }
            }

            if (filteredBooks.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_library),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(160.dp, 120.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Text(
                                AppCopy.pick(language, "কোনো পাঠ্যবই পাওয়া যায়নি", "No textbooks match your filter"),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            } else {
                items(filteredBooks, key = { it.id }) { book ->
                    val bookChapters = chapters.filter { it.textbookId == book.id }
                    Card(
                        onClick = { activeTextbook = book },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TagBadge(
                                        text = "${AppCopy.pick(language, "শ্রেণি", "Class")} ${AppCopy.formatNumber(language, book.classLevel)}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    TagBadge(
                                        text = when (book.sourceKind) {
                                            "UPLOADED_PDF" -> "PDF (${book.totalPages}p)"
                                            "SCANNED_IMAGE" -> AppCopy.pick(language, "স্ক্যান ছবি", "Scanned Photo")
                                            "MANUAL_CUSTOM" -> AppCopy.pick(language, "কাস্টম", "Custom")
                                            else -> AppCopy.pick(language, "NCTB নমুনা", "NCTB Starter")
                                        },
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                if (!book.isSampleStarter) {
                                    IconButton(onClick = { onDeleteTextbook(book) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete textbook",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.BANGLA) book.titleBn else book.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${book.subjectName} • ${book.edition} • ${AppCopy.formatNumber(language, bookChapters.size)} ${AppCopy.pick(language, "টি অধ্যায়", "chapter(s)")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // PDF Metadata Confirm Dialog
    pendingPdfUri?.let { uri ->
        TextbookMetadataDialog(
            language = language,
            dialogTitle = AppCopy.pick(language, "PDF পাঠ্যবই সংরক্ষণ", "Save Uploaded PDF Textbook"),
            subjects = subjects,
            onDismiss = { pendingPdfUri = null },
            onConfirm = { cls, sub, title, edition, board, _, _ ->
                onImportPdf(uri, cls, sub, title, edition, board)
                pendingPdfUri = null
            },
        )
    }

    // Scanned Image Metadata Confirm Dialog
    pendingImageUri?.let { uri ->
        TextbookMetadataDialog(
            language = language,
            dialogTitle = AppCopy.pick(language, "স্ক্যানকৃত পৃষ্ঠা সংরক্ষণ", "Save Scanned Page Resource"),
            subjects = subjects,
            includeChapterInput = true,
            onDismiss = { pendingImageUri = null },
            onConfirm = { cls, sub, title, edition, board, chTitle, chContent ->
                onAddManualBook(cls, sub, title, edition, board, "SCANNED_IMAGE", uri.toString(), chTitle, chContent)
                pendingImageUri = null
            },
        )
    }

    // Manual Book Dialog
    if (showManualBookDialog) {
        TextbookMetadataDialog(
            language = language,
            dialogTitle = AppCopy.pick(language, "ম্যানুয়াল পাঠ্যবই যোগ", "Add Manual Textbook"),
            subjects = subjects,
            includeChapterInput = true,
            onDismiss = { showManualBookDialog = false },
            onConfirm = { cls, sub, title, edition, board, chTitle, chContent ->
                onAddManualBook(cls, sub, title, edition, board, "MANUAL_CUSTOM", "", chTitle, chContent)
                showManualBookDialog = false
            },
        )
    }

    // Add Custom Subject Dialog
    if (showAddSubjectDialog) {
        var cls by remember { mutableIntStateOf(9) }
        var nameBn by remember { mutableStateOf("") }
        var nameEn by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Science") }
        AlertDialog(
            onDismissRequest = { showAddSubjectDialog = false },
            title = { Text(AppCopy.pick(language, "নতুন বিষয় যোগ করুন", "Add Custom Subject")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectorDropdownField(
                        label = AppCopy.pick(language, "শ্রেণি", "Class"),
                        selectedText = AppCopy.formatNumber(language, cls),
                        options = (1..12).toList(),
                        optionLabel = { AppCopy.formatNumber(language, it) },
                        onSelect = { cls = it },
                    )
                    OutlinedTextField(
                        value = nameBn,
                        onValueChange = { nameBn = it },
                        label = { Text(AppCopy.pick(language, "বিষয়ের নাম (বাংলা)", "Subject Name (Bangla)")) },
                    )
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = { nameEn = it },
                        label = { Text(AppCopy.pick(language, "ইংরেজি নাম", "Subject Name (English)")) },
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text(AppCopy.pick(language, "বিভাগ", "Category")) },
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddCustomSubject(cls, nameBn, nameEn, category)
                        showAddSubjectDialog = false
                    },
                    enabled = nameBn.isNotBlank(),
                ) {
                    Text(AppCopy.pick(language, "যোগ করুন", "Add"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubjectDialog = false }) {
                    Text(AppCopy.pick(language, "বাতিল", "Cancel"))
                }
            },
        )
    }

    // Textbook Detail + Live PDF Renderer + Chapters Dialog
    activeTextbook?.let { book ->
        val bookChapters = chapters.filter { it.textbookId == book.id }
        TextbookDetailDialog(
            language = language,
            book = book,
            chapters = bookChapters,
            onAddChapter = { num, tBn, tEn, topics, content, pages ->
                onAddChapter(book.id, num, tBn, tEn, topics, content, pages)
            },
            onDismiss = { activeTextbook = null },
        )
    }
}

@Composable
private fun TextbookMetadataDialog(
    language: AppLanguage,
    dialogTitle: String,
    subjects: List<SubjectEntity>,
    includeChapterInput: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String, String, String, String) -> Unit,
) {
    var classLevel by remember { mutableIntStateOf(9) }
    val classSubs = remember(subjects, classLevel) {
        subjects.filter { it.classLevel == classLevel }.map { it.nameBn }.ifEmpty { listOf("বাংলা", "ইংরেজি", "গণিত") }
    }
    var subjectName by remember { mutableStateOf(classSubs.first()) }
    var title by remember { mutableStateOf("") }
    var edition by remember { mutableStateOf("২০২৬ সংস্করণ") }
    var board by remember { mutableStateOf(EducationBoard.NCTB.bn) }
    var chapterTitle by remember { mutableStateOf("অধ্যায় ১") }
    var chapterContent by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SelectorDropdownField(
                    label = AppCopy.pick(language, "শ্রেণি", "Class"),
                    selectedText = AppCopy.formatNumber(language, classLevel),
                    options = (1..12).toList(),
                    optionLabel = { AppCopy.formatNumber(language, it) },
                    onSelect = { classLevel = it },
                )
                SelectorDropdownField(
                    label = AppCopy.pick(language, "বিষয়", "Subject"),
                    selectedText = subjectName,
                    options = classSubs,
                    optionLabel = { it },
                    onSelect = { subjectName = it },
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(AppCopy.pick(language, "বইয়ের শিরোনাম", "Textbook Title")) },
                )
                OutlinedTextField(
                    value = edition,
                    onValueChange = { edition = it },
                    label = { Text(AppCopy.pick(language, "সংস্করণ", "Edition")) },
                )
                SelectorDropdownField(
                    label = AppCopy.pick(language, "বোর্ড", "Board"),
                    selectedText = board,
                    options = EducationBoard.entries.map { it.label(language) },
                    optionLabel = { it },
                    onSelect = { board = it },
                )
                if (includeChapterInput) {
                    OutlinedTextField(
                        value = chapterTitle,
                        onValueChange = { chapterTitle = it },
                        label = { Text(AppCopy.pick(language, "অধ্যায়ের নাম", "Chapter Title")) },
                    )
                    OutlinedTextField(
                        value = chapterContent,
                        onValueChange = { chapterContent = it },
                        label = { Text(AppCopy.pick(language, "পাঠ্যাংশ / OCR নোট", "Chapter Text / Notes")) },
                        minLines = 3,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(classLevel, subjectName, title, edition, board, chapterTitle, chapterContent) },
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
private fun TextbookDetailDialog(
    language: AppLanguage,
    book: TextbookEntity,
    chapters: List<ChapterEntity>,
    onAddChapter: (Int, String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentPageIdx by remember { mutableIntStateOf(0) }
    var renderedPage by remember { mutableStateOf<Bitmap?>(null) }
    var showAddChapterForm by remember { mutableStateOf(false) }

    LaunchedEffect(book.localPdfPath, currentPageIdx) {
        if (book.localPdfPath.isNotBlank()) {
            renderedPage = PdfTextbookHelper.renderPageBitmap(book.localPdfPath, currentPageIdx)
        }
    }

    var newChTitle by remember { mutableStateOf("") }
    var newChTopics by remember { mutableStateOf("") }
    var newChPages by remember { mutableStateOf("") }
    var newChContent by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (language == AppLanguage.BANGLA) book.titleBn else book.titleEn)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "${book.subjectName} • ${book.edition} • ${book.boardName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (book.localPdfPath.isNotBlank() && book.totalPages > 0) {
                    Text(
                        text = AppCopy.pick(language, "PDF পৃষ্ঠা প্রিভিউ", "PDF Page Preview"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    renderedPage?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "PDF page preview",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { if (currentPageIdx > 0) currentPageIdx-- },
                            enabled = currentPageIdx > 0,
                        ) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous page")
                        }
                        Text(
                            text = "${currentPageIdx + 1} / ${book.totalPages}",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        IconButton(
                            onClick = { if (currentPageIdx < book.totalPages - 1) currentPageIdx++ },
                            enabled = currentPageIdx < book.totalPages - 1,
                        ) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Next page")
                        }
                    }
                } else if (book.sourceKind == "SCANNED_IMAGE" && book.attachmentUri.isNotBlank()) {
                    AsyncImage(
                        model = Uri.parse(book.attachmentUri),
                        contentDescription = "Scanned page image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Fit,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = AppCopy.pick(language, "অধ্যায়সমূহ (${chapters.size})", "Chapters (${chapters.size})"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { showAddChapterForm = !showAddChapterForm }) {
                        Text(AppCopy.pick(language, "+ অধ্যায় যোগ", "+ Add Chapter"))
                    }
                }

                if (showAddChapterForm) {
                    OutlinedTextField(
                        value = newChTitle,
                        onValueChange = { newChTitle = it },
                        label = { Text(AppCopy.pick(language, "অধ্যায়ের শিরোনাম", "Chapter Title")) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newChTopics,
                            onValueChange = { newChTopics = it },
                            label = { Text(AppCopy.pick(language, "টপিক", "Topics")) },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = newChPages,
                            onValueChange = { newChPages = it },
                            label = { Text(AppCopy.pick(language, "পৃষ্ঠা", "Pages")) },
                            modifier = Modifier.weight(0.7f),
                        )
                    }
                    OutlinedTextField(
                        value = newChContent,
                        onValueChange = { newChContent = it },
                        label = { Text(AppCopy.pick(language, "অধ্যায়ের পাঠ্যাংশ", "Chapter Content")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onAddChapter(chapters.size + 1, newChTitle, newChTitle, newChTopics, newChContent, newChPages)
                            newChTitle = ""
                            newChTopics = ""
                            newChPages = ""
                            newChContent = ""
                            showAddChapterForm = false
                        },
                        enabled = newChTitle.isNotBlank(),
                    ) {
                        Text(AppCopy.pick(language, "অধ্যায় সংরক্ষণ", "Save Chapter"))
                    }
                }

                chapters.forEach { ch ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (language == AppLanguage.BANGLA) ch.titleBn else ch.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (ch.pageRange.isNotBlank()) {
                                Text(
                                    text = "${ch.pageRange} • ${ch.topicsCsv}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (ch.contentText.isNotBlank()) {
                                Text(ch.contentText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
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
