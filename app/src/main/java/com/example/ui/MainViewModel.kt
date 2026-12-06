package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.core.PdfPaperExporter
import com.example.core.PdfTextbookHelper
import com.example.data.ai.AiAnswerResult
import com.example.data.ai.AiGenerationRequest
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.ai.QualityCheckReport
import com.example.data.local.AppDatabase
import com.example.data.local.ChapterEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CurriculumRepository
import com.example.data.local.PreferencesRepository
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionPaperEntity
import com.example.data.local.QuestionSerialization
import com.example.data.local.SubjectEntity
import com.example.data.local.TextbookEntity
import com.example.data.local.UserSettings
import com.example.model.BloomLevel
import com.example.model.CreativeSubQuestion
import com.example.model.DifficultyLevel
import com.example.model.DocumentMode
import com.example.model.EducationBoard
import com.example.model.EducationLevel
import com.example.model.ExamType
import com.example.model.GeneratedQuestionDraft
import com.example.model.PageOrientation
import com.example.model.PageSizeOption
import com.example.model.PaperSet
import com.example.model.QuestionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PaperBuilderState(
    val editingPaperId: Long = 0L,
    val title: String = "অর্ধবার্ষিক পরীক্ষা প্রশ্নপত্র",
    val institutionName: String = "আদর্শ উচ্চ বিদ্যালয় ও কলেজ, ঢাকা",
    val institutionLogoUri: String = "",
    val examName: String = "অর্ধবার্ষিক পরীক্ষা",
    val boardName: String = EducationBoard.DHAKA.bn,
    val classLevel: Int = 9,
    val subjectName: String = "পদার্থবিজ্ঞান",
    val academicYear: String = "২০২৬",
    val examDate: String = "১৫ জুন ২০২৬",
    val durationText: String = "২ ঘণ্টা ৩০ মিনিট",
    val targetTotalMarks: Double = 50.0,
    val paperLanguage: AppLanguage = AppLanguage.BANGLA,
    val showStudentFields: Boolean = true,
    val documentMode: DocumentMode = DocumentMode.QUESTION_PAPER,
    val paperSet: PaperSet = PaperSet.SET_A,
    val pageSize: PageSizeOption = PageSizeOption.A4,
    val orientation: PageOrientation = PageOrientation.PORTRAIT,
    val fontSizeSp: Int = 11,
    val lineSpacingMultiplier: Float = 1.35f,
    val marginDp: Int = 36,
    val showMarksPerQuestion: Boolean = true,
    val headerNote: String = "দ্রষ্টব্য: ডান পাশের সংখ্যা প্রশ্নের পূর্ণমান জ্ঞাপক।",
    val footerNote: String = "",
    val questionIds: List<Long> = emptyList(),
    val customMarks: Map<Long, Double> = emptyMap(),
)

data class AiState(
    val isGenerating: Boolean = false,
    val drafts: List<GeneratedQuestionDraft> = emptyList(),
    val error: String? = null,
    val isAnswering: Boolean = false,
    val answerResult: AiAnswerResult? = null,
    val qualityReport: QualityCheckReport? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repo = CurriculumRepository(db)
    private val prefsRepo = PreferencesRepository(application)
    val aiRepo: AiRepository = PlaceholderAiRepository()

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val subjects: StateFlow<List<SubjectEntity>> = repo.subjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val textbooks: StateFlow<List<TextbookEntity>> = repo.textbooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chapters: StateFlow<List<ChapterEntity>> = repo.chapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val questions: StateFlow<List<QuestionEntity>> = repo.questions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val papers: StateFlow<List<QuestionPaperEntity>> = repo.papers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: StateFlow<List<CollectionEntity>> = repo.collections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _paperDraft = MutableStateFlow(PaperBuilderState())
    val paperDraft: StateFlow<PaperBuilderState> = _paperDraft.asStateFlow()

    private val _aiState = MutableStateFlow(AiState())
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            prefsRepo.settingsFlow.collect { s ->
                if (_paperDraft.value.editingPaperId == 0L && _paperDraft.value.questionIds.isEmpty()) {
                    _paperDraft.update { draft ->
                        draft.copy(
                            institutionName = s.institutionName,
                            institutionLogoUri = s.institutionLogoUri,
                            boardName = s.defaultBoard.label(s.appLanguage),
                            pageSize = s.defaultPageSize,
                            orientation = s.defaultOrientation,
                            fontSizeSp = s.defaultFontSizeSp,
                        )
                    }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun saveSettingsProfile(
        teacherName: String,
        institutionName: String,
        institutionLogoUri: String,
        defaultBoard: EducationBoard,
        defaultClassLevel: Int,
        defaultPageSize: PageSizeOption,
        defaultOrientation: PageOrientation,
        defaultFontSizeSp: Int,
        localAccountEmail: String,
    ) {
        viewModelScope.launch {
            prefsRepo.updateProfileAndDefaults(
                teacherName = teacherName,
                institutionName = institutionName,
                institutionLogoUri = institutionLogoUri,
                defaultBoard = defaultBoard,
                defaultClassLevel = defaultClassLevel,
                defaultPageSize = defaultPageSize,
                defaultOrientation = defaultOrientation,
                defaultFontSizeSp = defaultFontSizeSp,
                localAccountEmail = localAccountEmail,
            )
            _paperDraft.update {
                it.copy(
                    institutionName = institutionName,
                    institutionLogoUri = institutionLogoUri,
                )
            }
            postMessage(
                AppCopy.pick(settings.value.appLanguage, "সেটিংস সংরক্ষিত হয়েছে।", "Settings saved.")
            )
        }
    }

    // --- Subjects, Textbooks & Chapters ---

    fun addCustomSubject(classLevel: Int, nameBn: String, nameEn: String, category: String) {
        if (nameBn.isBlank()) return
        viewModelScope.launch {
            repo.addSubject(classLevel, nameBn, nameEn, category)
            postMessage(AppCopy.pick(settings.value.appLanguage, "নতুন বিষয় যোগ হয়েছে।", "Subject added."))
        }
    }

    fun importPdfTextbook(
        context: Context,
        uri: Uri,
        classLevel: Int,
        subjectName: String,
        title: String,
        edition: String,
        boardName: String,
    ) {
        viewModelScope.launch {
            val info = PdfTextbookHelper.importPdfToAppStorage(context, uri)
            if (info == null) {
                postMessage(AppCopy.pick(settings.value.appLanguage, "PDF ফাইল পড়া যায়নি।", "Could not read PDF file."))
                return@launch
            }
            val finalTitle = title.ifBlank { info.displayName }
            val bookId = repo.addTextbook(
                TextbookEntity(
                    classLevel = classLevel,
                    subjectName = subjectName,
                    titleBn = finalTitle,
                    titleEn = finalTitle,
                    edition = edition.ifBlank { "২০২৬" },
                    boardName = boardName,
                    sourceKind = "UPLOADED_PDF",
                    localPdfPath = info.localPath,
                    attachmentUri = uri.toString(),
                    totalPages = info.pageCount,
                    isSampleStarter = false,
                )
            )
            repo.addChapter(
                ChapterEntity(
                    textbookId = bookId,
                    chapterNumber = 1,
                    titleBn = "অধ্যায় ১ (PDF থেকে যুক্ত)",
                    titleEn = "Chapter 1 (From PDF)",
                    topicsCsv = "পৃষ্ঠা ১–${info.pageCount.coerceAtLeast(1)}",
                    contentText = "PDF বই '${finalTitle}' (${info.pageCount} পৃষ্ঠা) থেকে প্রাসঙ্গিক পাঠ্যাংশ বা নোট এখানে যুক্ত করুন।",
                    pageRange = "পৃষ্ঠা ১–${info.pageCount.coerceAtLeast(1)}",
                    isUserProvided = true,
                )
            )
            postMessage(
                AppCopy.pick(
                    settings.value.appLanguage,
                    "PDF বই যুক্ত হয়েছে (${info.pageCount} পৃষ্ঠা)।",
                    "PDF textbook added (${info.pageCount} pages).",
                )
            )
        }
    }

    fun addManualTextbook(
        classLevel: Int,
        subjectName: String,
        title: String,
        edition: String,
        boardName: String,
        sourceKind: String,
        attachmentUri: String = "",
        initialChapterTitle: String = "",
        initialChapterContent: String = "",
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val bookId = repo.addTextbook(
                TextbookEntity(
                    classLevel = classLevel,
                    subjectName = subjectName,
                    titleBn = title.trim(),
                    titleEn = title.trim(),
                    edition = edition.ifBlank { "২০২৬" },
                    boardName = boardName,
                    sourceKind = sourceKind,
                    attachmentUri = attachmentUri,
                    totalPages = 0,
                    isSampleStarter = false,
                )
            )
            if (initialChapterTitle.isNotBlank() || initialChapterContent.isNotBlank()) {
                repo.addChapter(
                    ChapterEntity(
                        textbookId = bookId,
                        chapterNumber = 1,
                        titleBn = initialChapterTitle.ifBlank { "অধ্যায় ১" },
                        titleEn = initialChapterTitle.ifBlank { "Chapter 1" },
                        topicsCsv = "",
                        contentText = initialChapterContent,
                        isUserProvided = true,
                    )
                )
            }
            postMessage(AppCopy.pick(settings.value.appLanguage, "পাঠ্যবই সংরক্ষিত হয়েছে।", "Textbook saved."))
        }
    }

    fun addChapter(
        textbookId: Long,
        chapterNumber: Int,
        titleBn: String,
        titleEn: String,
        topicsCsv: String,
        contentText: String,
        pageRange: String,
    ) {
        if (titleBn.isBlank()) return
        viewModelScope.launch {
            repo.addChapter(
                ChapterEntity(
                    textbookId = textbookId,
                    chapterNumber = chapterNumber,
                    titleBn = titleBn.trim(),
                    titleEn = titleEn.trim().ifBlank { titleBn.trim() },
                    topicsCsv = topicsCsv.trim(),
                    contentText = contentText.trim(),
                    pageRange = pageRange.trim(),
                    isUserProvided = true,
                )
            )
            repo.touchTextbookUsed(textbookId)
            postMessage(AppCopy.pick(settings.value.appLanguage, "অধ্যায় সংরক্ষিত হয়েছে।", "Chapter saved."))
        }
    }

    fun updateChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repo.updateChapter(chapter)
            postMessage(AppCopy.pick(settings.value.appLanguage, "অধ্যায় হালনাগাদ হয়েছে।", "Chapter updated."))
        }
    }

    fun deleteTextbook(book: TextbookEntity) {
        viewModelScope.launch { repo.deleteTextbook(book) }
    }

    // --- AI Generator & Answer Key ---

    fun generateAiQuestions(request: AiGenerationRequest) {
        viewModelScope.launch {
            _aiState.update { it.copy(isGenerating = true, error = null) }
            try {
                val results = aiRepo.generateQuestions(request)
                _aiState.update { it.copy(isGenerating = false, drafts = results) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.update { it.copy(isGenerating = false, error = e.localizedMessage ?: "Generation failed") }
            }
        }
    }

    fun removeAiDraft(index: Int) {
        _aiState.update { state ->
            state.copy(drafts = state.drafts.filterIndexed { i, _ -> i != index })
        }
    }

    fun updateAiDraftStemAndAnswer(index: Int, newStem: String, newAnswer: String) {
        _aiState.update { state ->
            state.copy(
                drafts = state.drafts.mapIndexed { i, d ->
                    if (i == index) d.copy(stemText = newStem, correctAnswer = newAnswer) else d
                }
            )
        }
    }

    fun saveAiDraftsToBank(collectionName: String, examType: ExamType, alsoAddToPaper: Boolean) {
        val current = _aiState.value.drafts
        if (current.isEmpty()) return
        viewModelScope.launch {
            val insertedIds = repo.saveDraftsToBank(current, collectionName, examType)
            if (alsoAddToPaper) {
                _paperDraft.update { paper ->
                    paper.copy(questionIds = (paper.questionIds + insertedIds).distinct())
                }
            }
            _aiState.update { it.copy(drafts = emptyList()) }
            postMessage(
                AppCopy.pick(
                    settings.value.appLanguage,
                    "${AppCopy.formatNumber(AppLanguage.BANGLA, insertedIds.size)}টি প্রশ্ন ব্যাংকে সংরক্ষিত হয়েছে।",
                    "${insertedIds.size} question(s) saved to bank.",
                )
            )
        }
    }

    fun generateAiAnswerForQuestion(question: QuestionEntity, language: AppLanguage) {
        viewModelScope.launch {
            _aiState.update { it.copy(isAnswering = true, answerResult = null) }
            try {
                val res = aiRepo.generateAnswer(question, language)
                _aiState.update { it.copy(isAnswering = false, answerResult = res) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.update { it.copy(isAnswering = false, error = e.localizedMessage) }
            }
        }
    }

    fun runQualityCheckOnCurrentPaper() {
        val allQs = questions.value.associateBy { it.id }
        val paperQs = _paperDraft.value.questionIds.mapNotNull { allQs[it] }
        viewModelScope.launch {
            val report = aiRepo.checkPaperQuality(paperQs, settings.value.appLanguage)
            _aiState.update { it.copy(qualityReport = report) }
        }
    }

    fun clearQualityReport() {
        _aiState.update { it.copy(qualityReport = null) }
    }

    // --- Manual Question Bank CRUD ---

    fun saveManualQuestion(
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
    ) {
        if (stemText.isBlank()) return
        viewModelScope.launch {
            val entity = QuestionEntity(
                id = editingId,
                classLevel = classLevel,
                educationLevel = EducationLevel.forClass(classLevel).name,
                subjectName = subjectName,
                textbookName = textbookName,
                chapterName = chapterName,
                topic = topic,
                questionType = questionType.name,
                difficulty = difficulty.name,
                bloomLevel = bloomLevel.name,
                examType = examType.name,
                marks = marks,
                stemText = stemText.trim(),
                optionsJoined = QuestionSerialization.encodeOptions(options),
                creativePartsJson = QuestionSerialization.encodeCreativeParts(creativeParts),
                correctAnswer = correctAnswer.trim(),
                explanation = explanation.trim(),
                sourceReference = sourceReference.trim(),
                collectionName = collectionName.ifBlank { "General" },
                isAiGenerated = false,
            )
            val savedId = repo.saveQuestion(entity)
            if (alsoAddToPaper) {
                addQuestionToPaper(savedId)
            }
            postMessage(AppCopy.pick(settings.value.appLanguage, "প্রশ্ন সংরক্ষিত হয়েছে।", "Question saved."))
        }
    }

    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            repo.deleteQuestion(question)
            removeQuestionFromPaper(question.id)
        }
    }

    fun duplicateQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            repo.duplicateQuestion(question)
            postMessage(AppCopy.pick(settings.value.appLanguage, "প্রশ্ন ডুপ্লিকেট করা হয়েছে।", "Question duplicated."))
        }
    }

    fun addCollection(name: String, description: String, classLevel: Int, subjectName: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.addCollection(name, description, classLevel, subjectName)
            postMessage(AppCopy.pick(settings.value.appLanguage, "কালেকশন তৈরি হয়েছে।", "Collection created."))
        }
    }

    fun deleteCollection(collection: CollectionEntity) {
        viewModelScope.launch { repo.deleteCollection(collection) }
    }

    fun exportQuestionBank(context: Context, items: List<QuestionEntity>, asJson: Boolean) {
        viewModelScope.launch {
            val uri = if (asJson) repo.exportQuestionsToJsonUri(context, items) else repo.exportQuestionsToCsvUri(context, items)
            val mime = if (asJson) "application/json" else "text/csv"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Export Question Bank"))
        }
    }

    fun importQuestionBankJson(jsonText: String) {
        viewModelScope.launch {
            val count = runCatching { repo.importQuestionsFromJsonText(jsonText) }.getOrDefault(0)
            postMessage(
                if (count > 0) AppCopy.pick(settings.value.appLanguage, "$count টি প্রশ্ন ইম্পোর্ট হয়েছে।", "Imported $count questions.")
                else AppCopy.pick(settings.value.appLanguage, "সঠিক JSON ফরম্যাট দিন।", "Please provide valid JSON array.")
            )
        }
    }

    // --- Paper Builder Actions ---

    fun updatePaperDraft(transform: (PaperBuilderState) -> PaperBuilderState) {
        _paperDraft.update(transform)
    }

    fun addQuestionToPaper(questionId: Long) {
        _paperDraft.update { draft ->
            if (questionId in draft.questionIds) draft
            else draft.copy(questionIds = draft.questionIds + questionId)
        }
    }

    fun removeQuestionFromPaper(questionId: Long) {
        _paperDraft.update { draft ->
            draft.copy(
                questionIds = draft.questionIds.filterNot { it == questionId },
                customMarks = draft.customMarks - questionId,
            )
        }
    }

    fun movePaperQuestion(fromIndex: Int, toIndex: Int) {
        _paperDraft.update { draft ->
            val list = draft.questionIds.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices) return@update draft
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            draft.copy(questionIds = list)
        }
    }

    fun setQuestionCustomMarks(questionId: Long, marks: Double) {
        _paperDraft.update { draft ->
            draft.copy(customMarks = draft.customMarks + (questionId to marks.coerceAtLeast(0.5)))
        }
    }

    fun shufflePaperQuestions() {
        _paperDraft.update { draft ->
            draft.copy(questionIds = draft.questionIds.shuffled())
        }
        postMessage(AppCopy.pick(settings.value.appLanguage, "প্রশ্নগুলো শাফল করা হয়েছে।", "Questions shuffled."))
    }

    fun shuffleMcqOptionsInPaper() {
        viewModelScope.launch {
            val byId = questions.value.associateBy { it.id }
            var count = 0
            _paperDraft.value.questionIds.forEach { qId ->
                val q = byId[qId]
                if (q != null && q.questionType == QuestionType.MCQ.name) {
                    val opts = QuestionSerialization.decodeOptions(q.optionsJoined)
                    if (opts.size >= 2) {
                        repo.saveQuestion(q.copy(optionsJoined = QuestionSerialization.encodeOptions(opts.shuffled())))
                        count++
                    }
                }
            }
            postMessage(
                AppCopy.pick(
                    settings.value.appLanguage,
                    "$count টি MCQ প্রশ্নের বিকল্প শাফল হয়েছে।",
                    "Shuffled options for $count MCQ(s).",
                )
            )
        }
    }

    fun autoGeneratePaperFromBank(
        classLevelFilter: Int?,
        subjectFilter: String?,
        mcqCount: Int,
        shortCount: Int,
        creativeOrBroadCount: Int,
        preferredDifficulty: DifficultyLevel?,
    ) {
        val pool = questions.value.filter { q ->
            (classLevelFilter == null || q.classLevel == classLevelFilter) &&
                (subjectFilter.isNullOrBlank() || q.subjectName == subjectFilter) &&
                (preferredDifficulty == null || q.difficulty == preferredDifficulty.name)
        }.ifEmpty {
            questions.value.filter { q ->
                classLevelFilter == null || q.classLevel == classLevelFilter
            }
        }

        val mcqs = pool.filter { it.questionType == QuestionType.MCQ.name }.shuffled().take(mcqCount)
        val shorts = pool.filter {
            it.questionType == QuestionType.SHORT_ANSWER.name ||
                it.questionType == QuestionType.FILL_IN_BLANKS.name ||
                it.questionType == QuestionType.TRUE_FALSE.name ||
                it.questionType == QuestionType.GRAMMAR.name
        }.shuffled().take(shortCount)
        val broads = pool.filter {
            it.questionType == QuestionType.CREATIVE.name ||
                it.questionType == QuestionType.BROAD_DESCRIPTIVE.name ||
                it.questionType == QuestionType.MATHEMATICAL.name ||
                it.questionType == QuestionType.COMPREHENSION.name
        }.shuffled().take(creativeOrBroadCount)

        val pickedIds = (mcqs + shorts + broads).map { it.id }.distinct()
        if (pickedIds.isEmpty()) {
            postMessage(
                AppCopy.pick(
                    settings.value.appLanguage,
                    "নির্বাচিত ফিল্টারে কোনো প্রশ্ন পাওয়া যায়নি। প্রশ্ন ব্যাংক বা AI থেকে প্রশ্ন যুক্ত করুন।",
                    "No matching questions found in bank. Add or generate questions first.",
                )
            )
            return
        }
        _paperDraft.update { it.copy(questionIds = pickedIds) }
        postMessage(
            AppCopy.pick(
                settings.value.appLanguage,
                "${pickedIds.size}টি প্রশ্ন নিয়ে স্বয়ংক্রিয় প্রশ্নপত্র তৈরি হয়েছে।",
                "Auto-assembled paper with ${pickedIds.size} questions.",
            )
        )
    }

    fun loadPaperForEditing(paper: QuestionPaperEntity) {
        _paperDraft.value = PaperBuilderState(
            editingPaperId = paper.id,
            title = paper.title,
            institutionName = paper.institutionName,
            institutionLogoUri = paper.institutionLogoUri,
            examName = paper.examName,
            boardName = paper.boardName,
            classLevel = paper.classLevel,
            subjectName = paper.subjectName,
            academicYear = paper.academicYear,
            examDate = paper.examDate,
            durationText = paper.durationText,
            targetTotalMarks = paper.targetTotalMarks,
            paperLanguage = if (paper.paperLanguageCode == "en") AppLanguage.ENGLISH else AppLanguage.BANGLA,
            showStudentFields = paper.showStudentFields,
            documentMode = DocumentMode.entries.firstOrNull { it.name == paper.documentMode } ?: DocumentMode.QUESTION_PAPER,
            paperSet = PaperSet.entries.firstOrNull { it.name == paper.paperSet } ?: PaperSet.SET_A,
            pageSize = PageSizeOption.entries.firstOrNull { it.name == paper.pageSize } ?: PageSizeOption.A4,
            orientation = PageOrientation.entries.firstOrNull { it.name == paper.orientation } ?: PageOrientation.PORTRAIT,
            fontSizeSp = paper.fontSizeSp,
            lineSpacingMultiplier = paper.lineSpacingMultiplier,
            marginDp = paper.marginDp,
            showMarksPerQuestion = paper.showMarksPerQuestion,
            headerNote = paper.headerNote,
            footerNote = paper.footerNote,
            questionIds = QuestionSerialization.decodeQuestionIds(paper.questionIdsCsv),
            customMarks = QuestionSerialization.decodeCustomMarks(paper.customMarksMap),
        )
    }

    fun resetNewPaper() {
        val s = settings.value
        _paperDraft.value = PaperBuilderState(
            institutionName = s.institutionName,
            institutionLogoUri = s.institutionLogoUri,
            boardName = s.defaultBoard.label(s.appLanguage),
            classLevel = s.defaultClassLevel,
            pageSize = s.defaultPageSize,
            orientation = s.defaultOrientation,
            fontSizeSp = s.defaultFontSizeSp,
        )
    }

    fun saveCurrentPaper() {
        viewModelScope.launch {
            val d = _paperDraft.value
            val entity = buildPaperEntityFromDraft(d)
            val id = repo.savePaper(entity)
            _paperDraft.update { it.copy(editingPaperId = id) }
            postMessage(AppCopy.pick(settings.value.appLanguage, "প্রশ্নপত্র সংরক্ষিত হয়েছে।", "Question paper saved."))
        }
    }

    fun duplicateSavedPaperAsSet(paper: QuestionPaperEntity, set: PaperSet) {
        viewModelScope.launch {
            repo.duplicatePaperAsSet(paper, set)
            postMessage(
                AppCopy.pick(
                    settings.value.appLanguage,
                    "${set.bn} তৈরি হয়েছে।",
                    "Created ${set.en} copy.",
                )
            )
        }
    }

    fun deleteSavedPaper(paper: QuestionPaperEntity) {
        viewModelScope.launch { repo.deletePaper(paper) }
    }

    fun buildPaperEntityFromDraft(d: PaperBuilderState = _paperDraft.value): QuestionPaperEntity =
        QuestionPaperEntity(
            id = d.editingPaperId,
            title = d.title.ifBlank { d.examName },
            institutionName = d.institutionName,
            institutionLogoUri = d.institutionLogoUri,
            examName = d.examName,
            boardName = d.boardName,
            classLevel = d.classLevel,
            subjectName = d.subjectName,
            academicYear = d.academicYear,
            examDate = d.examDate,
            durationText = d.durationText,
            targetTotalMarks = d.targetTotalMarks,
            paperLanguageCode = d.paperLanguage.code,
            showStudentFields = d.showStudentFields,
            documentMode = d.documentMode.name,
            paperSet = d.paperSet.name,
            pageSize = d.pageSize.name,
            orientation = d.orientation.name,
            fontSizeSp = d.fontSizeSp,
            lineSpacingMultiplier = d.lineSpacingMultiplier,
            marginDp = d.marginDp,
            showMarksPerQuestion = d.showMarksPerQuestion,
            headerNote = d.headerNote,
            footerNote = d.footerNote,
            questionIdsCsv = QuestionSerialization.encodeQuestionIds(d.questionIds),
            customMarksMap = QuestionSerialization.encodeCustomMarks(d.customMarks),
        )

    fun resolveQuestionsForPaper(paper: QuestionPaperEntity): List<QuestionEntity> {
        val byId = questions.value.associateBy { it.id }
        return QuestionSerialization.decodeQuestionIds(paper.questionIdsCsv).mapNotNull { byId[it] }
    }

    fun exportAndSharePdf(context: Context, paper: QuestionPaperEntity) {
        viewModelScope.launch {
            val qs = resolveQuestionsForPaper(paper)
            val uri = PdfPaperExporter.generateAndShareUri(context, paper, qs)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share / Save PDF"))
        }
    }

    fun printPaper(context: Context, paper: QuestionPaperEntity) {
        val qs = resolveQuestionsForPaper(paper)
        PdfPaperExporter.printPaperDirectly(context, paper, qs)
    }
}
