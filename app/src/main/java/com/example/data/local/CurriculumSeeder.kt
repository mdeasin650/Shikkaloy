package com.example.data.local

import com.example.model.BloomLevel
import com.example.model.CreativeSubQuestion
import com.example.model.DifficultyLevel
import com.example.model.EducationBoard
import com.example.model.EducationLevel
import com.example.model.ExamType
import com.example.model.QuestionType

object CurriculumSeeder {

    suspend fun seedIfEmpty(db: AppDatabase) {
        val subjectDao = db.subjectDao()
        if (subjectDao.count() > 0) return

        subjectDao.insertAll(buildSubjects())

        val textbookDao = db.textbookDao()
        val chapterDao = db.chapterDao()

        val starterBooks = buildStarterTextbooks()
        val insertedBookIds = starterBooks.map { textbookDao.insert(it) }

        val chapters = buildStarterChapters(insertedBookIds)
        chapterDao.insertAll(chapters)

        val collectionDao = db.collectionDao()
        collectionDao.insert(
            CollectionEntity(
                name = "SSC ও বার্ষিক পরীক্ষার প্রস্তুতি",
                description = "গুরুত্বপূর্ণ সৃজনশীল ও বহুনির্বাচনি প্রশ্নের সংকলন",
                classLevel = 9,
                subjectName = "সাধারণ বিজ্ঞান / পদার্থবিজ্ঞান",
            )
        )
        collectionDao.insert(
            CollectionEntity(
                name = "Primary Half-Yearly Starter",
                description = "Class 1–5 Bangla, English & Math starter collection",
                classLevel = 5,
                subjectName = "প্রাথমিক গণিত",
            )
        )

        val questionDao = db.questionDao()
        questionDao.insertAll(buildStarterQuestions())
    }

    private fun buildSubjects(): List<SubjectEntity> {
        val list = mutableListOf<SubjectEntity>()
        // Classes 1 to 5 (Primary)
        for (cls in 1..5) {
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা", nameEn = "Bangla", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "ইংরেজি", nameEn = "English", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "প্রাথমিক গণিত", nameEn = "Primary Mathematics", category = "Mathematics")
            if (cls >= 3) {
                list += SubjectEntity(classLevel = cls, nameBn = "প্রাথমিক বিজ্ঞান", nameEn = "Primary Science", category = "Science")
                list += SubjectEntity(classLevel = cls, nameBn = "বাংলাদেশ ও বিশ্বপরিচয়", nameEn = "Bangladesh & Global Studies", category = "Social Science")
                list += SubjectEntity(classLevel = cls, nameBn = "ইসলাম ও নৈতিক শিক্ষা", nameEn = "Islam & Moral Education", category = "Religion")
                list += SubjectEntity(classLevel = cls, nameBn = "হিন্দুধর্ম ও নৈতিক শিক্ষা", nameEn = "Hinduism & Moral Education", category = "Religion")
            }
        }
        // Classes 6 to 8 (Junior Secondary)
        for (cls in 6..8) {
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা ১ম পত্র", nameEn = "Bangla 1st Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা ২য় পত্র (ব্যাকরণ)", nameEn = "Bangla 2nd Paper (Grammar)", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "English For Today", nameEn = "English 1st Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "English Grammar & Composition", nameEn = "English 2nd Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "গণিত", nameEn = "Mathematics", category = "Mathematics")
            list += SubjectEntity(classLevel = cls, nameBn = "বিজ্ঞান", nameEn = "Science", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)", nameEn = "ICT", category = "ICT")
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলাদেশ ও বিশ্বপরিচয়", nameEn = "Bangladesh & Global Studies", category = "Social Science")
            list += SubjectEntity(classLevel = cls, nameBn = "ইসলাম শিক্ষা", nameEn = "Islamic Studies", category = "Religion")
        }
        // Classes 9 to 10 (Secondary / SSC)
        for (cls in 9..10) {
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা ১ম পত্র (সাহিত্য পাঠ)", nameEn = "Bangla 1st Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা ভাষার ব্যাকরণ ও নির্মিতি", nameEn = "Bangla 2nd Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "English For Today", nameEn = "English 1st Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "English Grammar & Composition", nameEn = "English 2nd Paper", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "সাধারণ গণিত", nameEn = "General Mathematics", category = "Mathematics")
            list += SubjectEntity(classLevel = cls, nameBn = "উচ্চতর গণিত", nameEn = "Higher Mathematics", category = "Mathematics")
            list += SubjectEntity(classLevel = cls, nameBn = "পদার্থবিজ্ঞান", nameEn = "Physics", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "রসায়ন", nameEn = "Chemistry", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "জীববিজ্ঞান", nameEn = "Biology", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "সাধারণ বিজ্ঞান", nameEn = "General Science", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)", nameEn = "ICT", category = "ICT")
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলাদেশ ও বিশ্বপরিচয়", nameEn = "Bangladesh & Global Studies", category = "Social Science")
            list += SubjectEntity(classLevel = cls, nameBn = "হিসাববিজ্ঞান", nameEn = "Accounting", category = "Business")
            list += SubjectEntity(classLevel = cls, nameBn = "ইসলাম ও নৈতিক শিক্ষা", nameEn = "Islam & Moral Education", category = "Religion")
        }
        // Classes 11 to 12 (Higher Secondary / HSC)
        for (cls in 11..12) {
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা সাহিত্য পাঠ (১ম পত্র)", nameEn = "Bangla 1st Paper (HSC)", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "বাংলা ২য় পত্র", nameEn = "Bangla 2nd Paper (HSC)", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "English For Today (HSC)", nameEn = "English 1st Paper (HSC)", category = "Language")
            list += SubjectEntity(classLevel = cls, nameBn = "উচ্চতর গণিত ১ম ও ২য় পত্র", nameEn = "Higher Mathematics (HSC)", category = "Mathematics")
            list += SubjectEntity(classLevel = cls, nameBn = "পদার্থবিজ্ঞান (HSC)", nameEn = "Physics (HSC)", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "রসায়ন (HSC)", nameEn = "Chemistry (HSC)", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "জীববিজ্ঞান (HSC)", nameEn = "Biology (HSC)", category = "Science")
            list += SubjectEntity(classLevel = cls, nameBn = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)", nameEn = "ICT (HSC)", category = "ICT")
            list += SubjectEntity(classLevel = cls, nameBn = "অর্থনীতি", nameEn = "Economics (HSC)", category = "Humanities")
            list += SubjectEntity(classLevel = cls, nameBn = "হিসাববিজ্ঞান (HSC)", nameEn = "Accounting (HSC)", category = "Business")
        }
        return list
    }

    private fun buildStarterTextbooks(): List<TextbookEntity> = listOf(
        TextbookEntity(
            classLevel = 5,
            subjectName = "প্রাথমিক গণিত",
            titleBn = "প্রাথমিক গণিত — পঞ্চম শ্রেণি (NCTB কারিকুলাম স্টার্টার)",
            titleEn = "Primary Mathematics — Class 5 (NCTB Curriculum Starter)",
            edition = "২০২৬ শিক্ষাবর্ষ (নমুনা রূপরেখা)",
            boardName = EducationBoard.NCTB.bn,
            sourceKind = "NCTB_SAMPLE",
            totalPages = 148,
            isSampleStarter = true,
        ),
        TextbookEntity(
            classLevel = 8,
            subjectName = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)",
            titleBn = "তথ্য ও যোগাযোগ প্রযুক্তি — অষ্টম শ্রেণি (NCTB স্টার্টার)",
            titleEn = "Information & Communication Technology — Class 8 (NCTB Starter)",
            edition = "২০২৬ সংস্করণ (নমুনা রূপরেখা)",
            boardName = EducationBoard.NCTB.bn,
            sourceKind = "NCTB_SAMPLE",
            totalPages = 96,
            isSampleStarter = true,
        ),
        TextbookEntity(
            classLevel = 9,
            subjectName = "পদার্থবিজ্ঞান",
            titleBn = "পদার্থবিজ্ঞান — নবম-দশম শ্রেণি (NCTB কারিকুলাম স্টার্টার)",
            titleEn = "Physics — Class 9–10 (NCTB Curriculum Starter)",
            edition = "২০২৬ সংস্করণ (নমুনা রূপরেখা)",
            boardName = EducationBoard.NCTB.bn,
            sourceKind = "NCTB_SAMPLE",
            totalPages = 280,
            isSampleStarter = true,
        ),
        TextbookEntity(
            classLevel = 9,
            subjectName = "সাধারণ গণিত",
            titleBn = "গণিত — নবম-দশম শ্রেণি (NCTB কারিকুলাম স্টার্টার)",
            titleEn = "General Mathematics — Class 9–10 (NCTB Curriculum Starter)",
            edition = "২০২৬ সংস্করণ (নমুনা রূপরেখা)",
            boardName = EducationBoard.NCTB.bn,
            sourceKind = "NCTB_SAMPLE",
            totalPages = 324,
            isSampleStarter = true,
        ),
        TextbookEntity(
            classLevel = 10,
            subjectName = "বাংলা ১ম পত্র (সাহিত্য পাঠ)",
            titleBn = "বাংলা সাহিত্য পাঠ — নবম-দশম শ্রেণি (NCTB স্টার্টার)",
            titleEn = "Bangla Sahitya Path — Class 9–10 (NCTB Starter)",
            edition = "২০২৬ সংস্করণ (নমুনা রূপরেখা)",
            boardName = EducationBoard.NCTB.bn,
            sourceKind = "NCTB_SAMPLE",
            totalPages = 240,
            isSampleStarter = true,
        ),
        TextbookEntity(
            classLevel = 11,
            subjectName = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)",
            titleBn = "তথ্য ও যোগাযোগ প্রযুক্তি — একাদশ-দ্বাদশ শ্রেণি (HSC স্টার্টার)",
            titleEn = "ICT — Class 11–12 HSC (NCTB Curriculum Starter)",
            edition = "২০২৬ সংস্করণ (নমুনা রূপরেখা)",
            boardName = EducationBoard.DHAKA.bn,
            sourceKind = "NCTB_SAMPLE",
            totalPages = 310,
            isSampleStarter = true,
        ),
    )

    private fun buildStarterChapters(bookIds: List<Long>): List<ChapterEntity> {
        val list = mutableListOf<ChapterEntity>()
        if (bookIds.size >= 6) {
            // Class 5 Math
            list += ChapterEntity(
                textbookId = bookIds[0],
                chapterNumber = 1,
                titleBn = "অধ্যায় ১: গুণ",
                titleEn = "Chapter 1: Multiplication",
                topicsCsv = "তিন অঙ্কের সংখ্যা দিয়ে গুণ, সহজ পদ্ধতিতে গুণ, দৈনন্দিন জীবনের সমস্যা",
                contentText = "গুণ হলো বারবার যোগ করার সংক্ষিপ্ত রূপ। গুণ্য × গুণক = গুণফল। শূন্য দিয়ে যেকোনো সংখ্যাকে গুণ করলে গুণফল শূন্য হয়।",
                pageRange = "পৃষ্ঠা ২–১২",
            )
            list += ChapterEntity(
                textbookId = bookIds[0],
                chapterNumber = 6,
                titleBn = "অধ্যায় ৬: ভগ্নাংশ",
                titleEn = "Chapter 6: Fractions",
                topicsCsv = "প্রকৃত ভগ্নাংশ, অপ্রকৃত ভগ্নাংশ, মিশ্র ভগ্নাংশ, ভগ্নাংশের যোগ ও বিয়োগ",
                contentText = "যে ভগ্নাংশের লব হর অপেক্ষা ছোট তাকে প্রকৃত ভগ্নাংশ বলে। যে ভগ্নাংশের লব হরের সমান বা বড় তাকে অপ্রকৃত ভগ্নাংশ বলে।",
                pageRange = "পৃষ্ঠা ৩৮–৫৬",
            )
            // Class 8 ICT
            list += ChapterEntity(
                textbookId = bookIds[1],
                chapterNumber = 2,
                titleBn = "অধ্যায় ২: কম্পিউটার নেটওয়ার্ক",
                titleEn = "Chapter 2: Computer Networks",
                topicsCsv = "নেটওয়ার্কের ধারণা, টপোলজি (বাস, রিং, স্টার, ট্রি, মেশ), রাউটার, সুইচ, ক্লাউড কম্পিউটিং",
                contentText = "দুই বা ততোধিক কম্পিউটারকে যোগাযোগের মাধ্যম দিয়ে একসাথে জুড়ে দিলে কম্পিউটার নেটওয়ার্ক তৈরি হয়। স্টার টপোলজিতে একটি কেন্দ্রীয় হাব বা সুইচ থাকে।",
                pageRange = "পৃষ্ঠা ১৭–৩২",
            )
            // Class 9 Physics
            list += ChapterEntity(
                textbookId = bookIds[2],
                chapterNumber = 2,
                titleBn = "অধ্যায় ২: গতি",
                titleEn = "Chapter 2: Motion",
                topicsCsv = "স্থিতি ও গতি, সরণ, দ্রুতি ও বেগ, ত্বরণ, গতির সমীকরণ, পড়ন্ত বস্তুর সূত্র",
                contentText = "সময়ের সাথে বস্তুর অবস্থানের পরিবর্তনকে গতি বলে। v = u + at, s = ut + ½at², v² = u² + 2as হলো সমত্বরণে চলমান বস্তুর গতির প্রধান সমীকরণ।",
                pageRange = "পৃষ্ঠা ২৯–৫৮",
            )
            list += ChapterEntity(
                textbookId = bookIds[2],
                chapterNumber = 3,
                titleBn = "অধ্যায় ৩: বল",
                titleEn = "Chapter 3: Force",
                topicsCsv = "জড়তা, নিউটনের গতির তিনটি সূত্র, ভরবেগ, ঘর্ষণ বল",
                contentText = "নিউটনের দ্বিতীয় সূত্রানুসারে বস্তুর ভরবেগের পরিবর্তনের হার এর ওপর প্রযুক্ত বলের সমানুপাতিক (F = ma)।",
                pageRange = "পৃষ্ঠা ৫৯–৯২",
            )
            // Class 9 General Math
            list += ChapterEntity(
                textbookId = bookIds[3],
                chapterNumber = 2,
                titleBn = "অধ্যায় ২: সেট ও ফাংশন",
                titleEn = "Chapter 2: Sets and Functions",
                topicsCsv = "সেট প্রকাশের পদ্ধতি, সংযোগ সেট, ছেদ সেট, ভেনচিত্র, অন্বয় ও ফাংশন",
                contentText = "বাস্তব বা চিন্তা জগতের সুসংজ্ঞায়িত বস্তুর সমাবেশ বা সংগ্রহকে সেট বলে। তালিকা পদ্ধতি ও সেট গঠন পদ্ধতিতে সেট প্রকাশ করা হয়।",
                pageRange = "পৃষ্ঠা ২০–৪৬",
            )
            // Class 10 Bangla 1st Paper
            list += ChapterEntity(
                textbookId = bookIds[4],
                chapterNumber = 1,
                titleBn = "গদ্য: সুভা — রবীন্দ্রনাথ ঠাকুর",
                titleEn = "Prose: Shubha — Rabindranath Tagore",
                topicsCsv = "চরিত্র বিশ্লেষণ, বাকপ্রতিবন্ধী সুভার প্রকৃতিপ্রেম, মানবিক সহানুভূতি",
                contentText = "সুভাষিণী ছিল বাণীকণ্ঠের ছোট মেয়ে। সে কথা বলতে পারত না, তাই প্রকৃতি ও বোবা প্রাণীদের সাথেই তার গভীর সখ্য গড়ে উঠেছিল।",
                pageRange = "পৃষ্ঠা ৩–৯",
            )
            // Class 11 HSC ICT
            list += ChapterEntity(
                textbookId = bookIds[5],
                chapterNumber = 3,
                titleBn = "অধ্যায় ৩: সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস",
                titleEn = "Chapter 3: Number Systems & Digital Devices",
                topicsCsv = "বাইনারি, অক্টাল, হেক্সাডেসিমাল, ২-এর পরিপূরক, লজিক গেট, এনকোডার, ডিকোডার",
                contentText = "ডিজিটাল ইলেকট্রনিক্সে বাইনারি (ভিত্তি ২), অক্টাল (ভিত্তি ৮), ডেসিমাল (ভিত্তি ১০) এবং হেক্সাডেসিমাল (ভিত্তি ১৬) সংখ্যা পদ্ধতি ব্যবহৃত হয়।",
                pageRange = "পৃষ্ঠা ১১২–১৯৫",
            )
        }
        return list
    }

    private fun buildStarterQuestions(): List<QuestionEntity> = listOf(
        QuestionEntity(
            classLevel = 9,
            educationLevel = EducationLevel.SECONDARY.name,
            subjectName = "পদার্থবিজ্ঞান",
            textbookName = "পদার্থবিজ্ঞান — নবম-দশম শ্রেণি",
            chapterName = "অধ্যায় ২: গতি",
            topic = "ত্বরণ ও বেগ",
            questionType = QuestionType.MCQ.name,
            difficulty = DifficultyLevel.EASY.name,
            bloomLevel = BloomLevel.KNOWLEDGE.name,
            examType = ExamType.HALF_YEARLY.name,
            marks = 1.0,
            stemText = "সমবেগে চলমান কোনো বস্তুর ত্বরণের মান কত?",
            optionsJoined = QuestionSerialization.encodeOptions(
                listOf("ধনাত্মক", "ঋণাত্মক", "শূন্য", "অসীম")
            ),
            correctAnswer = "গ. শূন্য",
            explanation = "বেগের পরিবর্তনের হারকে ত্বরণ বলে। সমবেগে বেগের পরিবর্তন না হওয়ায় ত্বরণ শূন্য হয়।",
            sourceReference = "পদার্থবিজ্ঞান (৯ম-১০ম), অধ্যায় ২, পৃষ্ঠা ৩৯ (নমুনা)",
            collectionName = "SSC ও বার্ষিক পরীক্ষার প্রস্তুতি",
        ),
        QuestionEntity(
            classLevel = 9,
            educationLevel = EducationLevel.SECONDARY.name,
            subjectName = "পদার্থবিজ্ঞান",
            textbookName = "পদার্থবিজ্ঞান — নবম-দশম শ্রেণি",
            chapterName = "অধ্যায় ২: গতি",
            topic = "গতির সমীকরণ",
            questionType = QuestionType.CREATIVE.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            bloomLevel = BloomLevel.APPLICATION.name,
            examType = ExamType.TEST_EXAM.name,
            marks = 10.0,
            stemText = "একটি গাড়ি স্থির অবস্থান থেকে যাত্রা শুরু করে 2 m/s² সুষম ত্বরণে 10 সেকেন্ড চলার পর সমবেগে আরও 5 সেকেন্ড চলে।",
            creativePartsJson = QuestionSerialization.encodeCreativeParts(
                listOf(
                    CreativeSubQuestion(
                        labelBn = "ক",
                        labelEn = "a",
                        bloomLevel = BloomLevel.KNOWLEDGE,
                        questionText = "তাৎক্ষণিক দ্রুতি কাকে বলে?",
                        answerText = "খুব অল্প সময়ের ব্যবধানে কোনো বস্তুর অতিক্রান্ত দূরত্বকে সেই সময় দিয়ে ভাগ করলে তাৎক্ষণিক দ্রুতি পাওয়া যায়।",
                        marks = 1.0,
                    ),
                    CreativeSubQuestion(
                        labelBn = "খ",
                        labelEn = "b",
                        bloomLevel = BloomLevel.COMPREHENSION,
                        questionText = "সুষম ত্বরণে চলমান বস্তুর বেগ-সময় লেখচিত্র মূলবিন্দুগামী সরলরেখা হয় কেন?",
                        answerText = "স্থির অবস্থান থেকে সুষম ত্বরণে চললে v = at, যা y = mx সমীকরণের অনুরূপ। তাই লেখচিত্র মূলবিন্দুগামী সরলরেখা হয়।",
                        marks = 2.0,
                    ),
                    CreativeSubQuestion(
                        labelBn = "গ",
                        labelEn = "c",
                        bloomLevel = BloomLevel.APPLICATION,
                        questionText = "প্রথম 10 সেকেন্ডে গাড়িটির অতিক্রান্ত দূরত্ব নির্ণয় করো।",
                        answerText = "s = ut + ½at² = 0 + ½ × 2 × 10² = 100 মিটার।",
                        marks = 3.0,
                    ),
                    CreativeSubQuestion(
                        labelBn = "ঘ",
                        labelEn = "d",
                        bloomLevel = BloomLevel.HIGHER_ORDER,
                        questionText = "সম্পূর্ণ যাত্রাপথে গাড়িটির গড় বেগ প্রথম 10 সেকেন্ডের অর্জিত বেগের অর্ধেকের চেয়ে বেশি না কম? গাণিতিকভাবে বিশ্লেষণ করো।",
                        answerText = "১০ সেকেন্ড পর বেগ v = 20 m/s। পরবর্তী ৫ সেকেন্ডে অতিক্রান্ত দূরত্ব = 20 × 5 = 100 m। মোট দূরত্ব = 200 m, মোট সময় = 15 s। গড় বেগ = 200/15 = 13.33 m/s যা 10 m/s অপেক্ষা বেশি।",
                        marks = 4.0,
                    ),
                )
            ),
            correctAnswer = "গ: ১০০ মিটার; ঘ: গড় বেগ ১৩.৩৩ m/s যা ১০ m/s অপেক্ষা বেশি।",
            explanation = "সমত্বরণ ও সমবেগের সমন্বিত গতির গাণিতিক বিশ্লেষণ।",
            sourceReference = "পদার্থবিজ্ঞান (৯ম-১০ম), অধ্যায় ২ (নমুনা সৃজনশীল)",
            collectionName = "SSC ও বার্ষিক পরীক্ষার প্রস্তুতি",
        ),
        QuestionEntity(
            classLevel = 5,
            educationLevel = EducationLevel.PRIMARY.name,
            subjectName = "প্রাথমিক গণিত",
            textbookName = "প্রাথমিক গণিত — পঞ্চম শ্রেণি",
            chapterName = "অধ্যায় ৬: ভগ্নাংশ",
            topic = "প্রকৃত ও অপ্রকৃত ভগ্নাংশ",
            questionType = QuestionType.FILL_IN_BLANKS.name,
            difficulty = DifficultyLevel.EASY.name,
            bloomLevel = BloomLevel.KNOWLEDGE.name,
            examType = ExamType.HALF_YEARLY.name,
            marks = 1.0,
            stemText = "যে ভগ্নাংশের লব হর অপেক্ষা ছোট, তাকে ________ ভগ্নাংশ বলে।",
            correctAnswer = "প্রকৃত",
            explanation = "যেমন ৩/৫ একটি প্রকৃত ভগ্নাংশ, কারণ লব ৩ < হর ৫।",
            sourceReference = "প্রাথমিক গণিত (৫ম শ্রেণি), অধ্যায় ৬ (নমুনা)",
            collectionName = "Primary Half-Yearly Starter",
        ),
        QuestionEntity(
            classLevel = 11,
            educationLevel = EducationLevel.HIGHER_SECONDARY.name,
            subjectName = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)",
            textbookName = "তথ্য ও যোগাযোগ প্রযুক্তি — একাদশ-দ্বাদশ শ্রেণি",
            chapterName = "অধ্যায় ৩: সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস",
            topic = "বাইনারি রূপান্তর",
            questionType = QuestionType.MATHEMATICAL.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            bloomLevel = BloomLevel.APPLICATION.name,
            examType = ExamType.HALF_YEARLY.name,
            marks = 4.0,
            stemText = "(25)₁₀ সংখ্যাটিকে বাইনারি এবং হেক্সাডেসিমাল সংখ্যা পদ্ধতিতে রূপান্তর করো।",
            correctAnswer = "বাইনারি: (11001)₂, হেক্সাডেসিমাল: (19)₁₆",
            explanation = "২৫ কে ক্রমাগত ২ দিয়ে ভাগ করলে ভাগশেষ নিচ থেকে উপরে ১১০০১ পাওয়া যায়।",
            sourceReference = "HSC ICT, অধ্যায় ৩ (নমুনা)",
            collectionName = "SSC ও বার্ষিক পরীক্ষার প্রস্তুতি",
        ),
        QuestionEntity(
            classLevel = 8,
            educationLevel = EducationLevel.SECONDARY.name,
            subjectName = "তথ্য ও যোগাযোগ প্রযুক্তি (ICT)",
            textbookName = "তথ্য ও যোগাযোগ প্রযুক্তি — অষ্টম শ্রেণি",
            chapterName = "অধ্যায় ২: কম্পিউটার নেটওয়ার্ক",
            topic = "নেটওয়ার্ক টপোলজি",
            questionType = QuestionType.SHORT_ANSWER.name,
            difficulty = DifficultyLevel.EASY.name,
            bloomLevel = BloomLevel.COMPREHENSION.name,
            examType = ExamType.CLASS_TEST.name,
            marks = 2.0,
            stemText = "স্টার টপোলজি বলতে কী বোঝায়? এর একটি সুবিধা লেখো।",
            correctAnswer = "যে টপোলজিতে সব কম্পিউটার একটি কেন্দ্রীয় হাব বা সুইচের সাথে যুক্ত থাকে তাকে স্টার টপোলজি বলে। সুবিধা: কোনো একটি কম্পিউটার নষ্ট হলেও পুরো নেটওয়ার্ক অচল হয় না।",
            explanation = "হাব/সুইচ ভিত্তিক কেন্দ্রীয় নেটওয়ার্ক বিন্যাস।",
            sourceReference = "ICT (৮ম শ্রেণি), অধ্যায় ২ (নমুনা)",
            collectionName = "SSC ও বার্ষিক পরীক্ষার প্রস্তুতি",
        ),
    )
}
