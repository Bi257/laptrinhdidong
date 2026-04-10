package com.example.baitapdidongcuoiki.export

import android.content.Context
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

object ExcelExporter {

    fun export(context: Context) {

        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Report")

        val row = sheet.createRow(0)
        row.createCell(0).setCellValue("Tên")
        row.createCell(1).setCellValue("Số tiền")

        val file = File(context.getExternalFilesDir(null), "report.xlsx")

        val fos = FileOutputStream(file)
        workbook.write(fos)

        fos.close()
        workbook.close()
    }
}