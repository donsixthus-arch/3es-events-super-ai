package com.example.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import androidx.core.graphics.toColorInt
import com.example.data.local.CustomerEntity
import com.example.data.local.GeneratedDocEntity
import java.io.File
import java.io.FileOutputStream

object ExportUtils {

    private fun exportsDir(context: Context): File {
        val dir = File(context.filesDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createBrandedPdf(
        context: Context,
        title: String,
        docTypeLabel: String,
        clientName: String,
        bodyText: String,
        businessName: String = "3ES EVENTS PALACE & SCHOOL",
        businessLocation: String = "Moniya, Ibadan, Oyo State, Nigeria",
    ): File {
        val pageWidth = 595 // A4 at 72 dpi
        val pageHeight = 842
        val margin = 44f
        val contentWidth = pageWidth - margin * 2

        val pdfDocument = PdfDocument()

        val headerPaint = Paint().apply {
            color = "#111111".toColorInt()
            style = Paint.Style.FILL
        }
        val goldPaint = Paint().apply {
            color = "#C59B27".toColorInt()
            style = Paint.Style.FILL
        }
        val brandTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val brandSubPaint = Paint().apply {
            color = "#E6D49A".toColorInt()
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val docBadgePaint = Paint().apply {
            color = "#B68B1B".toColorInt()
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val docTitlePaint = Paint().apply {
            color = "#111111".toColorInt()
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val metaPaint = Paint().apply {
            color = "#57524A".toColorInt()
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = "#111111".toColorInt()
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = "#222222".toColorInt()
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val footerPaint = Paint().apply {
            color = "#7A7367".toColorInt()
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }

        // Wrap body text into lines
        val wrappedLines = mutableListOf<Pair<String, Boolean>>() // text to isHeading
        bodyText.replace("\r\n", "\n").split("\n").forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                wrappedLines.add("" to false)
            } else {
                val isHeading = trimmed.startsWith("#") ||
                    (trimmed.endsWith(":") && trimmed.length < 48) ||
                    (trimmed.startsWith("**") && trimmed.endsWith("**"))
                val cleanLine = trimmed
                    .removePrefix("### ").removePrefix("## ").removePrefix("# ")
                    .replace("**", "")
                val paintToUse = if (isHeading) headingPaint else bodyPaint
                val words = cleanLine.split(" ")
                var currentLine = ""
                for (word in words) {
                    val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                    if (paintToUse.measureText(candidate) <= contentWidth) {
                        currentLine = candidate
                    } else {
                        if (currentLine.isNotEmpty()) wrappedLines.add(currentLine to isHeading)
                        currentLine = word
                    }
                }
                if (currentLine.isNotEmpty()) wrappedLines.add(currentLine to isHeading)
            }
        }

        var pageNumber = 1
        var lineIndex = 0
        val lineHeight = 16f
        val maxY = pageHeight - 54f

        val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").take(36).trim('_')
            .ifEmpty { "document" }
        val file = File(exportsDir(context), "3ES_${safeName}_${System.currentTimeMillis()}.pdf")

        try {
            while (lineIndex < wrappedLines.size || pageNumber == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas: Canvas = page.canvas

                var y: Float
                if (pageNumber == 1) {
                    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 88f, headerPaint)
                    canvas.drawRect(0f, 88f, pageWidth.toFloat(), 92f, goldPaint)
                    canvas.drawText(businessName.uppercase(), margin, 36f, brandTitlePaint)
                    canvas.drawText(
                        "3ES EVENTS SUPER AI  •  $businessLocation",
                        margin,
                        56f,
                        brandSubPaint
                    )
                    canvas.drawText(
                        "EVERYTHING EVENTS. LEARN. CREATE. MANAGE. EARN.",
                        margin,
                        72f,
                        brandSubPaint
                    )

                    y = 122f
                    canvas.drawText(docTypeLabel.uppercase(), margin, y, docBadgePaint)
                    y += 22f
                    canvas.drawText(title, margin, y, docTitlePaint)
                    y += 18f
                    val clientLine = if (clientName.isNotBlank()) "Prepared for: $clientName  •  " else ""
                    canvas.drawText(
                        "${clientLine}Date: ${CurrencyUtils.formatDate(System.currentTimeMillis())}",
                        margin,
                        y,
                        metaPaint
                    )
                    y += 12f
                    canvas.drawRect(margin, y, pageWidth - margin, y + 1.2f, goldPaint)
                    y += 22f
                } else {
                    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 4f, goldPaint)
                    canvas.drawText("$businessName — $title (Cont.)", margin, 32f, metaPaint)
                    y = 56f
                }

                while (lineIndex < wrappedLines.size && y <= maxY) {
                    val (line, isHeading) = wrappedLines[lineIndex]
                    if (line.isNotEmpty()) {
                        canvas.drawText(line, margin, y, if (isHeading) headingPaint else bodyPaint)
                    }
                    y += if (isHeading) lineHeight + 3f else lineHeight
                    lineIndex++
                }

                canvas.drawText(
                    "$businessName • $businessLocation • Page $pageNumber",
                    margin,
                    pageHeight - 24f,
                    footerPaint
                )

                pdfDocument.finishPage(page)
                pageNumber++
                if (lineIndex >= wrappedLines.size) break
            }

            FileOutputStream(file).use { out -> pdfDocument.writeTo(out) }
        } finally {
            pdfDocument.close()
        }
        return file
    }

    fun printDocument(context: Context, doc: GeneratedDocEntity, businessName: String, location: String) {
        val pdfFile = createBrandedPdf(
            context = context,
            title = doc.title,
            docTypeLabel = doc.docType.replace("_", " "),
            clientName = doc.clientName,
            bodyText = doc.content,
            businessName = businessName,
            businessLocation = location
        )
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                val fd = destination?.fileDescriptor
                if (fd == null) {
                    callback?.onWriteFailed("Invalid print destination")
                    return
                }
                try {
                    pdfFile.inputStream().use { input ->
                        FileOutputStream(fd).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print("3ES_${doc.title}", adapter, null)
    }

    fun exportCustomersCsv(context: Context, customers: List<CustomerEntity>): File {
        fun esc(value: String): String {
            val escaped = value.replace("\"", "\"\"")
            return "\"$escaped\""
        }

        val sb = StringBuilder()
        sb.appendLine("ID,Client Name,Phone,Email,Event Type,Event Date,Venue,Total Fee (NGN),Amount Paid (NGN),Balance (NGN),Status,Requests/Notes")
        customers.forEach { c ->
            val balance = (c.totalFeeNgn - c.amountPaidNgn).coerceAtLeast(0.0)
            sb.appendLine(
                listOf(
                    c.id.toString(),
                    esc(c.fullName),
                    esc(c.phone),
                    esc(c.email),
                    esc(c.eventType),
                    esc(c.eventDate),
                    esc(c.venueLocation),
                    c.totalFeeNgn.toLong().toString(),
                    c.amountPaidNgn.toLong().toString(),
                    balance.toLong().toString(),
                    esc(c.paymentStatus),
                    esc(c.requestsNotes)
                ).joinToString(",")
            )
        }
        val file = File(exportsDir(context), "3ES_Customers_${System.currentTimeMillis()}.csv")
        file.writeText(sb.toString())
        return file
    }

    fun exportBackupFile(context: Context, jsonContent: String): File {
        val file = File(exportsDir(context), "3ES_Backup_${System.currentTimeMillis()}.json")
        file.writeText(jsonContent)
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            // No compatible share target installed on device
        }
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            val chooser = Intent.createChooser(intent, "Share $title").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            // No compatible share target installed on device
        }
    }
}
