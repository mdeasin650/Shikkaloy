package com.example.core

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionPaperEntity
import com.example.data.local.QuestionSerialization
import com.example.model.DocumentMode
import com.example.model.PageOrientation
import com.example.model.PageSizeOption
import com.example.model.PaperSet
import com.example.model.QuestionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfPaperExporter {

    private fun loadTypefaces(context: Context): Pair<Typeface, Typeface> {
        val body = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        val display = ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT_BOLD
        return display to body
    }

    suspend fun generatePdfFile(
        context: Context,
        paper: QuestionPaperEntity,
        questions: List<QuestionEntity>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val safeTitle = paper.title.ifBlank { "question_paper" }
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(40)
        val outFile = File(dir, "${safeTitle}_${paper.paperSet}_${System.currentTimeMillis()}.pdf")
        val doc = buildPdfDocument(context, paper, questions)
        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        doc.close()
        outFile
    }

    suspend fun generateAndShareUri(
        context: Context,
        paper: QuestionPaperEntity,
        questions: List<QuestionEntity>,
    ): Uri {
        val file = generatePdfFile(context, paper, questions)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun printPaperDirectly(
        context: Context,
        paper: QuestionPaperEntity,
        questions: List<QuestionEntity>,
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "${paper.title.ifBlank { "SmartQuestionMakerBD" }} (${paper.paperSet})"
        val pageSize = PageSizeOption.entries.firstOrNull { it.name == paper.pageSize } ?: PageSizeOption.A4
        val orientation = PageOrientation.entries.firstOrNull { it.name == paper.orientation } ?: PageOrientation.PORTRAIT
        val mediaSize = when (pageSize) {
            PageSizeOption.A4 -> if (orientation == PageOrientation.LANDSCAPE) PrintAttributes.MediaSize.ISO_A4.asLandscape() else PrintAttributes.MediaSize.ISO_A4
            PageSizeOption.LEGAL -> if (orientation == PageOrientation.LANDSCAPE) PrintAttributes.MediaSize.NA_LEGAL.asLandscape() else PrintAttributes.MediaSize.NA_LEGAL
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
            .build()

        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                private var pdfDoc: PdfDocument? = null

                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?,
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    pdfDoc?.close()
                    pdfDoc = buildPdfDocument(context, paper, questions)
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(pdfDoc?.pages?.size ?: 1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback,
                ) {
                    try {
                        FileOutputStream(destination.fileDescriptor).use { out ->
                            pdfDoc?.writeTo(out)
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    } finally {
                        pdfDoc?.close()
                        pdfDoc = null
                    }
                }
            },
            attrs,
        )
    }

    private fun buildPdfDocument(
        context: Context,
        paper: QuestionPaperEntity,
        questions: List<QuestionEntity>,
    ): PdfDocument {
        val pageSizeOpt = PageSizeOption.entries.firstOrNull { it.name == paper.pageSize } ?: PageSizeOption.A4
        val orientation = PageOrientation.entries.firstOrNull { it.name == paper.orientation } ?: PageOrientation.PORTRAIT
        val pageWidth = if (orientation == PageOrientation.PORTRAIT) pageSizeOpt.widthPt else pageSizeOpt.heightPt
        val pageHeight = if (orientation == PageOrientation.PORTRAIT) pageSizeOpt.heightPt else pageSizeOpt.widthPt

        val lang = if (paper.paperLanguageCode == "en") AppLanguage.ENGLISH else AppLanguage.BANGLA
        val mode = DocumentMode.entries.firstOrNull { it.name == paper.documentMode } ?: DocumentMode.QUESTION_PAPER
        val paperSet = PaperSet.entries.firstOrNull { it.name == paper.paperSet } ?: PaperSet.SET_A

        val (displayTf, bodyTf) = loadTypefaces(context)
        val margin = paper.marginDp.coerceIn(20, 64).toFloat()
        val contentWidth = (pageWidth - margin * 2).toInt().coerceAtLeast(200)
        val baseSize = paper.fontSizeSp.coerceIn(9, 16).toFloat()
        val lineSpacing = paper.lineSpacingMultiplier.coerceIn(1.1f, 1.8f)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            textSize = baseSize + 5f
            color = Color.BLACK
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(bodyTf, Typeface.BOLD)
            textSize = baseSize + 1f
            color = Color.DKGRAY
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyTf
            textSize = baseSize
            color = Color.BLACK
        }
        val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(bodyTf, Typeface.BOLD)
            textSize = baseSize
            color = Color.BLACK
        }
        val answerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyTf
            textSize = baseSize - 0.5f
            color = Color.rgb(13, 92, 75)
        }
        val rulePaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 0.9f
        }

        val document = PdfDocument()
        var pageNum = 1
        var currentPage = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = currentPage.canvas
        var y = margin

        fun finishAndStartNextPage() {
            drawFooter(canvas, paper, pageWidth, pageHeight, margin, pageNum, lang, bodyPaint, rulePaint)
            document.finishPage(currentPage)
            pageNum++
            currentPage = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            canvas = currentPage.canvas
            y = margin
        }

        fun drawLayout(text: String, paint: TextPaint, width: Int, x: Float, align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL): Float {
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(align)
                .setLineSpacing(0f, lineSpacing)
                .build()
            if (y + layout.height > pageHeight - margin - 26f) {
                finishAndStartNextPage()
            }
            canvas.save()
            canvas.translate(x, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height
            return layout.height.toFloat()
        }

        // Institution Header
        drawLayout(
            paper.institutionName.ifBlank { AppCopy.pick(lang, "শিক্ষা প্রতিষ্ঠান", "Educational Institution") },
            titlePaint,
            contentWidth,
            margin,
            Layout.Alignment.ALIGN_CENTER,
        )
        y += 2f
        val modeTag = when (mode) {
            DocumentMode.QUESTION_PAPER -> ""
            DocumentMode.ANSWER_SHEET -> AppCopy.pick(lang, " — উত্তরপত্র (Answer Key)", " — Answer Sheet")
            DocumentMode.WITH_ANSWERS -> AppCopy.pick(lang, " — উত্তরসহ প্রশ্নপত্র", " — Question Paper with Answers")
        }
        drawLayout(
            "${paper.examName} (${paper.academicYear})$modeTag",
            subtitlePaint,
            contentWidth,
            margin,
            Layout.Alignment.ALIGN_CENTER,
        )
        y += 2f
        val classStr = AppCopy.formatNumber(lang, paper.classLevel)
        val totalMarks = questions.sumOf { it.marks }.let {
            if (it > 0) it else paper.targetTotalMarks
        }
        val metaLine = AppCopy.pick(
            lang,
            "শ্রেণি: $classStr | বিষয়: ${paper.subjectName} | ${paperSet.bn} | সময়: ${paper.durationText} | পূর্ণমান: ${AppCopy.formatMarks(lang, totalMarks)}",
            "Class: $classStr | Subject: ${paper.subjectName} | ${paperSet.en} | Time: ${paper.durationText} | Full Marks: ${AppCopy.formatMarks(lang, totalMarks)}",
        )
        drawLayout(metaLine, bodyPaint, contentWidth, margin, Layout.Alignment.ALIGN_CENTER)

        if (paper.examDate.isNotBlank() || paper.boardName.isNotBlank()) {
            drawLayout(
                "${paper.boardName}  •  ${AppCopy.pick(lang, "তারিখ", "Date")}: ${paper.examDate}",
                bodyPaint,
                contentWidth,
                margin,
                Layout.Alignment.ALIGN_CENTER,
            )
        }

        if (paper.showStudentFields && mode != DocumentMode.ANSWER_SHEET) {
            y += 4f
            val studentLine = AppCopy.pick(
                lang,
                "শিক্ষার্থীর নাম: _______________________   রোল: _________   রেজি. নং: ___________",
                "Student Name: _______________________   Roll: _________   Reg. No: ___________",
            )
            drawLayout(studentLine, bodyPaint, contentWidth, margin, Layout.Alignment.ALIGN_NORMAL)
        }

        if (paper.headerNote.isNotBlank()) {
            y += 3f
            drawLayout(paper.headerNote, subtitlePaint, contentWidth, margin, Layout.Alignment.ALIGN_CENTER)
        }

        y += 5f
        canvas.drawLine(margin, y, pageWidth - margin, y, rulePaint)
        y += 8f

        val customMarks = QuestionSerialization.decodeCustomMarks(paper.customMarksMap)
        val optPrefixBn = listOf("ক)", "খ)", "গ)", "ঘ)")
        val optPrefixEn = listOf("a)", "b)", "c)", "d)")

        questions.forEachIndexed { idx, q ->
            val qNum = AppCopy.formatNumber(lang, idx + 1)
            val qMarks = customMarks[q.id] ?: q.marks
            val marksBadge = if (paper.showMarksPerQuestion) {
                "  [${AppCopy.formatMarks(lang, qMarks)}]"
            } else ""

            if (mode == DocumentMode.ANSWER_SHEET) {
                val ansText = buildAnswerText(q, lang)
                drawLayout("$qNum. ${q.stemText.take(90)}${if (q.stemText.length > 90) "..." else ""}", boldBodyPaint, contentWidth, margin)
                drawLayout(ansText, answerPaint, contentWidth - 16, margin + 12f)
                y += 6f
            } else {
                drawLayout("$qNum. ${q.stemText}$marksBadge", boldBodyPaint, contentWidth, margin)

                if (q.questionType == QuestionType.MCQ.name || q.questionType == QuestionType.MATCHING.name || q.questionType == QuestionType.TRUE_FALSE.name) {
                    val options = QuestionSerialization.decodeOptions(q.optionsJoined)
                    options.forEachIndexed { oIdx, opt ->
                        val prefix = if (q.questionType == QuestionType.MCQ.name) {
                            if (lang == AppLanguage.BANGLA) optPrefixBn.getOrElse(oIdx) { "${oIdx + 1})" }
                            else optPrefixEn.getOrElse(oIdx) { "${oIdx + 1})" }
                        } else "•"
                        drawLayout("    $prefix $opt", bodyPaint, contentWidth - 16, margin + 8f)
                    }
                } else if (q.questionType == QuestionType.CREATIVE.name) {
                    val parts = QuestionSerialization.decodeCreativeParts(q.creativePartsJson)
                    parts.forEach { part ->
                        val lbl = if (lang == AppLanguage.BANGLA) part.labelBn else part.labelEn
                        val partMarks = if (paper.showMarksPerQuestion) "  [${AppCopy.formatMarks(lang, part.marks)}]" else ""
                        drawLayout("   ($lbl) ${part.questionText}$partMarks", bodyPaint, contentWidth - 16, margin + 8f)
                    }
                }

                if (mode == DocumentMode.WITH_ANSWERS) {
                    y += 2f
                    drawLayout(buildAnswerText(q, lang), answerPaint, contentWidth - 16, margin + 12f)
                }
                y += 6f
            }
        }

        drawFooter(canvas, paper, pageWidth, pageHeight, margin, pageNum, lang, bodyPaint, rulePaint)
        document.finishPage(currentPage)
        return document
    }

    private fun buildAnswerText(q: QuestionEntity, lang: AppLanguage): String {
        val parts = QuestionSerialization.decodeCreativeParts(q.creativePartsJson)
        return buildString {
            append(AppCopy.pick(lang, "উত্তর: ", "Answer: "))
            if (parts.isNotEmpty()) {
                parts.forEach { p ->
                    val lbl = if (lang == AppLanguage.BANGLA) p.labelBn else p.labelEn
                    append("\n  ($lbl) ${p.answerText}")
                }
            } else {
                append(q.correctAnswer.ifBlank { AppCopy.pick(lang, "প্রদত্ত নয়", "Not specified") })
            }
            if (q.explanation.isNotBlank()) {
                append("\n  ${AppCopy.pick(lang, "ব্যাখ্যা", "Explanation")}: ${q.explanation}")
            }
        }
    }

    private fun drawFooter(
        canvas: Canvas,
        paper: QuestionPaperEntity,
        pageWidth: Int,
        pageHeight: Int,
        margin: Float,
        pageNum: Int,
        lang: AppLanguage,
        paint: TextPaint,
        rulePaint: Paint,
    ) {
        val footerY = pageHeight - margin + 6f
        canvas.drawLine(margin, footerY - 8f, pageWidth - margin, footerY - 8f, rulePaint)
        val leftText = paper.footerNote.ifBlank {
            AppCopy.pick(lang, "স্মার্ট প্রশ্ন মেকার বিডি", "Smart Question Maker BD")
        }
        val rightText = AppCopy.pick(
            lang,
            "পৃষ্ঠা ${AppCopy.formatNumber(lang, pageNum)}",
            "Page $pageNum",
        )
        canvas.drawText(leftText, margin, footerY + 6f, paint)
        val rightWidth = paint.measureText(rightText)
        canvas.drawText(rightText, pageWidth - margin - rightWidth, footerY + 6f, paint)
    }
}
