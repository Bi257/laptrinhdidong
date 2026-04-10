package com.example.baitapdidongcuoiki.export


import android.content.Context
import java.io.File
import java.io.FileOutputStream
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.example.baitapdidongcuoiki.domain.model.Transaction

object PdfExporter {

    fun export(context: Context, transactions: List<Transaction>): File {
        val file = File(context.getExternalFilesDir(null), "report.pdf")

        val writer = PdfWriter(FileOutputStream(file))
        val pdf = PdfDocument(writer)
        val document = Document(pdf)

        document.add(Paragraph("BÁO CÁO TÀI CHÍNH").setBold().setFontSize(18f))

        // Duyệt qua danh sách để in từng giao dịch
        transactions.forEach { transaction ->
            val typeText = if (transaction.type.equals("income", true)) "[Thu]" else "[Chi]"
            val line = "$typeText ${transaction.title}: ${transaction.amount} VND"
            document.add(Paragraph(line))
        }

        document.close()
        return file
    }
}