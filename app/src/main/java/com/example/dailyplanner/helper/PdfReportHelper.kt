package com.example.dailyplanner.helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.dailyplanner.modeldata.CurrentMonthlyEvaluationData
import java.io.File
import java.io.FileOutputStream

object PdfReportHelper {

    private const val PAGE_WIDTH = 595 // A4 width (pt)
    private const val PAGE_HEIGHT = 842 // A4 height (pt)
    private const val MARGIN_X = 40f
    private const val MARGIN_TOP = 48f
    private const val MARGIN_BOTTOM = 48f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2

    private val MONTH_NAMES = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    /**
     * Membuat laporan evaluasi bulanan lokal (.pdf) di context.filesDir.
     * Catatan: Tidak menampilkan rincian skor 4 pilar, wajib memuat tabel semua
     * aktivitas 1 bulan + umpan balik AI lengkap.
     */
    fun generateMonthlyReportPdf(
        context: Context,
        data: CurrentMonthlyEvaluationData
    ): Result<File> {
        return try {
            val eval = data.evaluation
                ?: return Result.failure(Exception("Data evaluasi bulanan belum tersedia."))

            val pdfDocument = PdfDocument()
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var y = MARGIN_TOP

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 10f
            }
            val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            fun newPageIfNeeded(requiredHeight: Float) {
                if (y + requiredHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                    pdfDocument.finishPage(page)
                    pageNumber += 1
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = MARGIN_TOP
                }
            }

            fun drawWrappedText(text: String, paint: Paint, maxWidth: Float, lineHeight: Float) {
                val paragraphs = text.split("\n")
                for (paragraph in paragraphs) {
                    if (paragraph.isBlank()) {
                        y += lineHeight * 0.6f
                        continue
                    }
                    val words = paragraph.split(" ")
                    var currentLine = StringBuilder()
                    for (word in words) {
                        val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                        if (paint.measureText(candidate) <= maxWidth) {
                            currentLine = StringBuilder(candidate)
                        } else {
                            newPageIfNeeded(lineHeight)
                            canvas.drawText(currentLine.toString(), MARGIN_X, y, paint)
                            y += lineHeight
                            currentLine = StringBuilder(word)
                        }
                    }
                    if (currentLine.isNotEmpty()) {
                        newPageIfNeeded(lineHeight)
                        canvas.drawText(currentLine.toString(), MARGIN_X, y, paint)
                        y += lineHeight
                    }
                }
            }

            val monthLabel = MONTH_NAMES.getOrElse(data.month - 1) { "Bulan ${data.month}" }

            // Header
            canvas.drawText("Laporan Evaluasi Bulanan — DailyPlanner", MARGIN_X, y, titlePaint)
            y += 22f
            canvas.drawText("Periode: $monthLabel ${data.year}", MARGIN_X, y, bodyPaint)
            y += 14f
            canvas.drawText(
                "Tren: ${eval.trendStatus}   |   Total Skor: ${eval.totalScore}   |   Completion Rate: ${eval.completionRate}%",
                MARGIN_X,
                y,
                boldBodyPaint
            )
            y += 12f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
            y += 20f

            // Ringkasan Aktivitas
            val s = data.activitySummary
            canvas.drawText("Ringkasan Aktivitas", MARGIN_X, y, headingPaint)
            y += 16f
            drawWrappedText(
                "Total: ${s.total}  |  Selesai: ${s.completed}  |  Terlambat: ${s.late}  |  " +
                    "Tidak Mengumpulkan: ${s.unsubmitted}  |  Belum Selesai: ${s.pending}",
                bodyPaint,
                CONTENT_WIDTH,
                14f
            )
            drawWrappedText(
                "Total Durasi Lari: ${s.runMinutes} menit  |  Overtime Hiburan: ${s.overtimeMinutes} menit",
                bodyPaint,
                CONTENT_WIDTH,
                14f
            )
            y += 12f

            // Umpan Balik AI (4 bagian lengkap)
            newPageIfNeeded(30f)
            canvas.drawText("Umpan Balik AI", MARGIN_X, y, headingPaint)
            y += 16f
            drawWrappedText(eval.aiFeedback, bodyPaint, CONTENT_WIDTH, 14f)
            y += 14f

            // Tabel Seluruh Aktivitas 1 Bulan
            newPageIfNeeded(40f)
            canvas.drawText("Daftar Aktivitas Bulan $monthLabel ${data.year}", MARGIN_X, y, headingPaint)
            y += 18f

            val colDate = MARGIN_X
            val colTime = MARGIN_X + 70f
            val colTitle = MARGIN_X + 145f
            val colCategory = MARGIN_X + 330f
            val colStatus = MARGIN_X + 430f

            fun drawTableHeader(c: Canvas, yPos: Float) {
                c.drawText("Tanggal", colDate, yPos, boldBodyPaint)
                c.drawText("Jam", colTime, yPos, boldBodyPaint)
                c.drawText("Judul", colTitle, yPos, boldBodyPaint)
                c.drawText("Kategori", colCategory, yPos, boldBodyPaint)
                c.drawText("Status", colStatus, yPos, boldBodyPaint)
                c.drawLine(MARGIN_X, yPos + 5f, PAGE_WIDTH - MARGIN_X, yPos + 5f, linePaint)
            }

            drawTableHeader(canvas, y)
            y += 16f

            if (data.activities.isEmpty()) {
                canvas.drawText("Tidak ada aktivitas tercatat pada bulan ini.", MARGIN_X, y, bodyPaint)
            } else {
                for (task in data.activities) {
                    if (y + 18f > PAGE_HEIGHT - MARGIN_BOTTOM) {
                        pdfDocument.finishPage(page)
                        pageNumber += 1
                        pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        y = MARGIN_TOP
                        drawTableHeader(canvas, y)
                        y += 16f
                    }
                    val dateText = task.scheduledDate ?: "-"
                    val timeText = if (!task.startTime.isNullOrBlank() && !task.endTime.isNullOrBlank()) {
                        "${task.startTime.take(5)}-${task.endTime.take(5)}"
                    } else "-"
                    val titleText = task.title.take(28)
                    val catText = task.category.take(16)
                    val statusText = task.status.take(18)

                    canvas.drawText(dateText, colDate, y, bodyPaint)
                    canvas.drawText(timeText, colTime, y, bodyPaint)
                    canvas.drawText(titleText, colTitle, y, bodyPaint)
                    canvas.drawText(catText, colCategory, y, bodyPaint)
                    canvas.drawText(statusText, colStatus, y, bodyPaint)
                    y += 15f
                }
            }

            pdfDocument.finishPage(page)

            val fileName = "laporan_evaluasi_${data.year}_${String.format("%02d", data.month)}.pdf"
            val outputFile = File(context.filesDir, fileName)
            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal membuat laporan PDF: ${e.message}"))
        }
    }
}
