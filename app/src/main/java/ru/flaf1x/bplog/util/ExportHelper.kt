package ru.flaf1x.bplog.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import ru.flaf1x.bplog.data.BPEntry
import ru.flaf1x.bplog.R
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ExportHelper(private val context: Context) {

    fun exportToPdf(entries: List<BPEntry>): File? {
        val document = PdfDocument()
        val titlePaint = Paint().apply {
            textSize = 24f
            color = Color.BLACK
            isFakeBoldText = true
        }
        val headerPaint = Paint().apply {
            textSize = 12f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            textSize = 12f
            isFakeBoldText = false
        }

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = 50f

        // Draw Title on first page
        canvas.drawText(context.getString(R.string.pdf_report_title), 50f, y, titlePaint)
        y += 20f
        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        canvas.drawText("${context.getString(R.string.pdf_generated_at)}$now", 50f, y, textPaint)
        y += 40f

        // Columns
        val xDate = 50f
        val xPeriod = 160f
        val xSys = 230f
        val xDia = 280f
        val xPulse = 330f
        val xNote = 380f

        fun drawHeader(c: Canvas, currentY: Float) {
            c.drawText(context.getString(R.string.pdf_header_datetime), xDate, currentY, headerPaint)
            c.drawText(context.getString(R.string.pdf_header_period), xPeriod, currentY, headerPaint)
            c.drawText(context.getString(R.string.pdf_header_sys), xSys, currentY, headerPaint)
            c.drawText(context.getString(R.string.pdf_header_dia), xDia, currentY, headerPaint)
            c.drawText(context.getString(R.string.pdf_header_pulse), xPulse, currentY, headerPaint)
            c.drawText(context.getString(R.string.pdf_header_note), xNote, currentY, headerPaint)
            c.drawLine(40f, currentY + 5f, 555f, currentY + 5f, headerPaint)
        }

        drawHeader(canvas, y)
        y += 20f

        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

        for (entry in entries) {
            if (y > 800f) {
                document.finishPage(page)
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = 50f
                drawHeader(canvas, y)
                y += 20f
            }

            val dateStr = try {
                LocalDateTime.parse(entry.timestamp).format(dateFormatter)
            } catch (e: Exception) { entry.timestamp }

            canvas.drawText(dateStr, xDate, y, textPaint)
            canvas.drawText(entry.period, xPeriod, y, textPaint)
            canvas.drawText(entry.systolic.toString(), xSys, y, textPaint)
            canvas.drawText(entry.diastolic.toString(), xDia, y, textPaint)
            canvas.drawText(entry.pulse.toString(), xPulse, y, textPaint)
            
            val note = if (entry.note.length > 20) entry.note.take(20) + "..." else entry.note
            canvas.drawText(note, xNote, y, textPaint)

            y += 20f
        }

        document.finishPage(page)

        val file = File(context.cacheDir, "bp_report.pdf")
        try {
            document.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            document.close()
        }
        return file
    }
}
