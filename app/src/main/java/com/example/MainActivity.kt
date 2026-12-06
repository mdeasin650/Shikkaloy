package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AppCopy
import com.example.ui.AppDestination
import com.example.ui.MainViewModel
import com.example.ui.components.BilingualToggleButton
import com.example.ui.screens.AiGeneratorScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PaperBuilderScreen
import com.example.ui.screens.PaperPreviewScreen
import com.example.ui.screens.QuestionBankScreen
import com.example.ui.screens.SavedPapersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TextbooksScreen
import com.example.ui.theme.SmartQuestionMakerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            SmartQuestionMakerTheme(darkTheme = settings.darkTheme) {
                SmartQuestionMakerApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartQuestionMakerApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val textbooks by viewModel.textbooks.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val questions by viewModel.questions.collectAsStateWithLifecycle()
    val papers by viewModel.papers.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val paperDraft by viewModel.paperDraft.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val lang = settings.appLanguage
    var currentDest by rememberSaveable { mutableStateOf(AppDestination.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (currentDest != AppDestination.DASHBOARD && currentDest != AppDestination.PAPER_PREVIEW) {
        BackHandler { currentDest = AppDestination.DASHBOARD }
    }

    if (currentDest == AppDestination.PAPER_PREVIEW) {
        val paperEntity = remember(paperDraft, questions) {
            viewModel.buildPaperEntityFromDraft(paperDraft)
        }
        val paperQuestions = remember(paperDraft.questionIds, questions) {
            val byId = questions.associateBy { it.id }
            paperDraft.questionIds.mapNotNull { byId[it] }
        }
        PaperPreviewScreen(
            uiLanguage = lang,
            draft = paperDraft,
            questions = paperQuestions,
            onUpdateDraft = viewModel::updatePaperDraft,
            onSharePdf = { viewModel.exportAndSharePdf(context, paperEntity) },
            onPrintPaper = { viewModel.printPaper(context, paperEntity) },
            onBack = { currentDest = AppDestination.PAPER_BUILDER },
        )
        return
    }

    val primaryTabs = remember { AppDestination.entries.filter { it.showInPrimaryNav } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Text(
                            text = if (currentDest == AppDestination.DASHBOARD) {
                                AppCopy.pick(lang, "স্মার্ট প্রশ্ন মেকার বিডি", "Smart Question Maker BD")
                            } else {
                                currentDest.title(lang)
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        BilingualToggleButton(
                            language = lang,
                            onToggle = viewModel::setLanguage,
                        )
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = { currentDest = AppDestination.SAVED_PAPERS },
                            modifier = Modifier.testTag("top_saved_papers_btn"),
                        ) {
                            Icon(
                                Icons.Filled.FolderCopy,
                                contentDescription = AppCopy.pick(lang, "সংরক্ষিত প্রশ্নপত্র", "Saved Papers"),
                            )
                        }
                        IconButton(
                            onClick = { currentDest = AppDestination.SETTINGS },
                            modifier = Modifier.testTag("top_settings_btn"),
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = AppCopy.pick(lang, "সেটিংস", "Settings"),
                            )
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        primaryTabs.forEach { dest ->
                            NavigationBarItem(
                                selected = currentDest == dest,
                                onClick = { currentDest = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.title(lang)) },
                                label = {
                                    Text(
                                        text = dest.title(lang),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail {
                        primaryTabs.forEach { dest ->
                            NavigationRailItem(
                                selected = currentDest == dest,
                                onClick = { currentDest = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.title(lang)) },
                                label = { Text(dest.title(lang), maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.route}"),
                            )
                        }
                        NavigationRailItem(
                            selected = currentDest == AppDestination.SAVED_PAPERS,
                            onClick = { currentDest = AppDestination.SAVED_PAPERS },
                            icon = { Icon(AppDestination.SAVED_PAPERS.icon, contentDescription = null) },
                            label = { Text(AppCopy.pick(lang, "সংরক্ষিত", "Saved"), maxLines = 1) },
                        )
                        NavigationRailItem(
                            selected = currentDest == AppDestination.SETTINGS,
                            onClick = { currentDest = AppDestination.SETTINGS },
                            icon = { Icon(AppDestination.SETTINGS.icon, contentDescription = null) },
                            label = { Text(AppCopy.pick(lang, "সেটিংস", "Settings"), maxLines = 1) },
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentDest) {
                        AppDestination.DASHBOARD -> DashboardScreen(
                            settings = settings,
                            totalPapers = papers.size,
                            totalQuestions = questions.size,
                            totalTextbooks = textbooks.size,
                            recentPapers = papers,
                            recentTextbooks = textbooks,
                            collections = collections,
                            activePaperQuestionCount = paperDraft.questionIds.size,
                            onNavigateToPaperBuilder = { currentDest = AppDestination.PAPER_BUILDER },
                            onNavigateToAiGenerator = { currentDest = AppDestination.AI_GENERATOR },
                            onNavigateToQuestionBank = { currentDest = AppDestination.QUESTION_BANK },
                            onNavigateToTextbooks = { currentDest = AppDestination.TEXTBOOKS },
                            onNavigateToSavedPapers = { currentDest = AppDestination.SAVED_PAPERS },
                            onNavigateToSettings = { currentDest = AppDestination.SETTINGS },
                            onOpenPaper = { paper ->
                                viewModel.loadPaperForEditing(paper)
                                currentDest = AppDestination.PAPER_BUILDER
                            },
                        )

                        AppDestination.AI_GENERATOR -> AiGeneratorScreen(
                            appLanguage = lang,
                            subjects = subjects,
                            textbooks = textbooks,
                            chapters = chapters,
                            aiState = aiState,
                            onGenerate = viewModel::generateAiQuestions,
                            onUpdateDraft = viewModel::updateAiDraftStemAndAnswer,
                            onRemoveDraft = viewModel::removeAiDraft,
                            onSaveDrafts = { col, exam, addPaper ->
                                viewModel.saveAiDraftsToBank(col, exam, addPaper)
                                if (addPaper) currentDest = AppDestination.PAPER_BUILDER
                            },
                        )

                        AppDestination.PAPER_BUILDER -> PaperBuilderScreen(
                            language = lang,
                            draft = paperDraft,
                            allQuestions = questions,
                            subjects = subjects,
                            qualityReport = aiState.qualityReport,
                            onUpdateDraft = viewModel::updatePaperDraft,
                            onMoveQuestion = viewModel::movePaperQuestion,
                            onRemoveQuestion = viewModel::removeQuestionFromPaper,
                            onUpdateCustomMarks = viewModel::setQuestionCustomMarks,
                            onShuffleQuestions = viewModel::shufflePaperQuestions,
                            onShuffleMcqOptions = viewModel::shuffleMcqOptionsInPaper,
                            onAutoGeneratePaper = viewModel::autoGeneratePaperFromBank,
                            onRunQualityCheck = viewModel::runQualityCheckOnCurrentPaper,
                            onDismissQualityReport = viewModel::clearQualityReport,
                            onSavePaper = viewModel::saveCurrentPaper,
                            onOpenPreviewAndPrint = { currentDest = AppDestination.PAPER_PREVIEW },
                            onResetNewPaper = viewModel::resetNewPaper,
                        )

                        AppDestination.QUESTION_BANK -> QuestionBankScreen(
                            language = lang,
                            questions = questions,
                            subjects = subjects,
                            collections = collections,
                            activePaperQuestionIds = paperDraft.questionIds,
                            aiState = aiState,
                            onToggleQuestionInPaper = { qId ->
                                if (qId in paperDraft.questionIds) viewModel.removeQuestionFromPaper(qId)
                                else viewModel.addQuestionToPaper(qId)
                            },
                            onSaveQuestion = viewModel::saveManualQuestion,
                            onDuplicateQuestion = viewModel::duplicateQuestion,
                            onDeleteQuestion = viewModel::deleteQuestion,
                            onGenerateAiAnswer = { q -> viewModel.generateAiAnswerForQuestion(q, lang) },
                            onCreateCollection = viewModel::addCollection,
                            onExportBank = { items, asJson -> viewModel.exportQuestionBank(context, items, asJson) },
                            onImportBankJson = viewModel::importQuestionBankJson,
                        )

                        AppDestination.TEXTBOOKS -> TextbooksScreen(
                            language = lang,
                            subjects = subjects,
                            textbooks = textbooks,
                            chapters = chapters,
                            onImportPdf = { uri, cls, sub, title, ed, board ->
                                viewModel.importPdfTextbook(context, uri, cls, sub, title, ed, board)
                            },
                            onAddManualBook = viewModel::addManualTextbook,
                            onAddChapter = viewModel::addChapter,
                            onAddCustomSubject = viewModel::addCustomSubject,
                            onDeleteTextbook = viewModel::deleteTextbook,
                        )

                        AppDestination.SAVED_PAPERS -> SavedPapersScreen(
                            language = lang,
                            papers = papers,
                            onOpenInBuilder = { paper ->
                                viewModel.loadPaperForEditing(paper)
                                currentDest = AppDestination.PAPER_BUILDER
                            },
                            onExportPdf = { paper -> viewModel.exportAndSharePdf(context, paper) },
                            onPrintPaper = { paper -> viewModel.printPaper(context, paper) },
                            onDuplicateSet = viewModel::duplicateSavedPaperAsSet,
                            onDeletePaper = viewModel::deleteSavedPaper,
                            onCreateNewPaper = {
                                viewModel.resetNewPaper()
                                currentDest = AppDestination.PAPER_BUILDER
                            },
                        )

                        AppDestination.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onSetLanguage = viewModel::setLanguage,
                            onSetDarkTheme = viewModel::setDarkTheme,
                            onSaveProfile = viewModel::saveSettingsProfile,
                        )

                        AppDestination.PAPER_PREVIEW -> Unit
                    }
                }
            }
        }
    }
}
