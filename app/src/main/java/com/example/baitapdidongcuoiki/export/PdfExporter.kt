package com.example.baitapdidongcuoiki.export


import android.content.Context
import java.io.File
import java.io.FileOutputStream
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph

object PdfExporter {

    fun export(context: Context, content: String): File {

        val file = File(context.getExternalFilesDir(null), "report.pdf")

        val writer = PdfWriter(FileOutputStream(file))
        val pdf = PdfDocument(writer)
        val document = Document(pdf)

        document.add(Paragraph("BÁO CÁO TÀI CHÍNH"))
        document.add(Paragraph(content))

        document.close()

        return file
    }
}