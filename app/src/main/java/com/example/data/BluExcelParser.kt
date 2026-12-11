package com.example.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BluExcelParser {

    data class ParsedStatement(
        val meta: BluAccountMeta,
        val transactions: List<RawTransaction>
    )

    private data class ColumnMap(
        val id: Int = -1,
        val date: Int = -1,
        val doc: Int = -1,
        val desc: Int = -1,
        val type: Int = -1,
        val deposit: Int = -1,
        val withdraw: Int = -1,
        val balance: Int = -1
    ) {
        val isValid: Boolean get() = date >= 0 && desc >= 0
    }

    fun parseFile(inputStream: InputStream, fileName: String): ParsedStatement {
        val bytes = inputStream.readBytes()
        if (bytes.isEmpty()) {
            throw IllegalArgumentException("فایل انتخاب شده خالی است.")
        }

        // Check if ZIP (.xlsx) signature PK\x03\x04
        val isZip = bytes.size >= 4 &&
            bytes[0] == 0x50.toByte() &&
            bytes[1] == 0x4B.toByte() &&
            bytes[2] == 0x03.toByte() &&
            bytes[3] == 0x04.toByte()

        val allSheetsRows: List<List<List<String>>> = if (isZip) {
            parseXlsxSheets(bytes)
        } else {
            listOf(parseCsvRows(bytes))
        }

        return extractBluStatementFromSheets(allSheetsRows, fileName)
    }

    private fun parseXlsxSheets(bytes: ByteArray): List<List<List<String>>> {
        val zipEntries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val normName = entry.name.removePrefix("/")
                    zipEntries[normName] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStringsEntry = zipEntries.entries.firstOrNull {
            it.key.equals("xl/sharedStrings.xml", ignoreCase = true)
        }?.value
        val sharedStrings = sharedStringsEntry?.let { parseSharedStrings(it) } ?: emptyList()

        val sheetEntries = zipEntries.keys
            .filter {
                it.lowercase().startsWith("xl/worksheets/sheet") &&
                    it.lowercase().endsWith(".xml")
            }
            .sortedWith(compareBy { name ->
                Regex("sheet(\\d+)\\.xml", RegexOption.IGNORE_CASE)
                    .find(name)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            })

        if (sheetEntries.isEmpty()) {
            throw IllegalArgumentException("ساختار شیت‌های اکسل (.xlsx) در این فایل یافت نشد.")
        }

        return sheetEntries.map { sheetPath ->
            parseWorksheetXml(zipEntries.getValue(sheetPath), sharedStrings)
        }
    }

    private fun parseSharedStrings(xmlBytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

        var eventType = parser.eventType
        var inSi = false
        var inPhonetic = false
        var currentSiBuilder = StringBuilder()

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tagName = parser.name?.substringAfterLast(':').orEmpty()
                    when (tagName) {
                        "si" -> {
                            inSi = true
                            currentSiBuilder = StringBuilder()
                        }
                        "rPh" -> {
                            inPhonetic = true
                        }
                        "t" -> {
                            if (inSi && !inPhonetic) {
                                currentSiBuilder.append(readElementTextSafe(parser))
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tagName = parser.name?.substringAfterLast(':').orEmpty()
                    when (tagName) {
                        "rPh" -> inPhonetic = false
                        "si" -> {
                            if (inSi) {
                                result.add(currentSiBuilder.toString())
                                inSi = false
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return result
    }

    private fun parseWorksheetXml(xmlBytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

        var eventType = parser.eventType
        var currentRowMap = mutableMapOf<Int, String>()
        var maxColInRow = -1

        var currentCellCol = -1
        var currentCellType = ""
        var currentCellValue = StringBuilder()
        var inCell = false

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tagName = parser.name?.substringAfterLast(':').orEmpty()
                    when (tagName) {
                        "row" -> {
                            currentRowMap = mutableMapOf()
                            maxColInRow = -1
                        }
                        "c" -> {
                            inCell = true
                            val ref = parser.getAttributeValue(null, "r").orEmpty()
                            currentCellCol = columnRefToIndex(ref, maxColInRow + 1)
                            currentCellType = parser.getAttributeValue(null, "t").orEmpty()
                            currentCellValue = StringBuilder()
                        }
                        "v", "t" -> {
                            if (inCell) {
                                currentCellValue.append(readElementTextSafe(parser))
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tagName = parser.name?.substringAfterLast(':').orEmpty()
                    when (tagName) {
                        "c" -> {
                            if (inCell && currentCellCol >= 0) {
                                val rawVal = currentCellValue.toString()
                                val finalVal = if (currentCellType == "s") {
                                    val idx = rawVal.trim().toIntOrNull()
                                    if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else rawVal
                                } else {
                                    rawVal
                                }
                                currentRowMap[currentCellCol] = finalVal
                                if (currentCellCol > maxColInRow) {
                                    maxColInRow = currentCellCol
                                }
                            }
                            inCell = false
                        }
                        "row" -> {
                            if (maxColInRow >= 0) {
                                val rowList = MutableList(maxColInRow + 1) { colIdx ->
                                    currentRowMap[colIdx].orEmpty()
                                }
                                rows.add(rowList)
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return rows
    }

    private fun readElementTextSafe(parser: XmlPullParser): String {
        val sb = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> {
                    sb.append(parser.text.orEmpty())
                }
                XmlPullParser.START_TAG -> {
                    depth++
                }
                XmlPullParser.END_TAG -> {
                    depth--
                }
                XmlPullParser.END_DOCUMENT -> {
                    break
                }
            }
        }
        return sb.toString()
    }

    private fun columnRefToIndex(cellRef: String, fallback: Int): Int {
        if (cellRef.isEmpty()) return fallback
        var col = 0
        var hasLetters = false
        for (ch in cellRef) {
            if (ch in 'A'..'Z') {
                col = col * 26 + (ch - 'A' + 1)
                hasLetters = true
            } else if (ch in 'a'..'z') {
                col = col * 26 + (ch - 'a' + 1)
                hasLetters = true
            } else {
                break
            }
        }
        return if (hasLetters) col - 1 else fallback
    }

    private fun parseCsvRows(bytes: ByteArray): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        BufferedReader(InputStreamReader(ByteArrayInputStream(bytes), Charsets.UTF_8)).use { reader ->
            var line = reader.readLine()
            while (line != null) {
                val cleanLine = line.removePrefix("\uFEFF")
                if (cleanLine.isNotBlank()) {
                    rows.add(splitCsvLine(cleanLine))
                }
                line = reader.readLine()
            }
        }
        return rows
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                (ch == ',' || ch == ';' || ch == '\t') && !inQuotes -> {
                    result.add(sb.toString().trim())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
            i++
        }
        result.add(sb.toString().trim())
        return result
    }

    private fun detectBluHeaderColumns(row: List<String>): ColumnMap? {
        var idCol = -1
        var dateCol = -1
        var docCol = -1
        var descCol = -1
        var typeCol = -1
        var depCol = -1
        var witCol = -1
        var balCol = -1

        row.forEachIndexed { cIdx, cellVal ->
            val label = PersianTextUtils.normalizePersianText(cellVal)
            when {
                label == "ردیف" -> idCol = cIdx
                label == "تاریخ" || label.startsWith("تاریخ") -> dateCol = cIdx
                label == "شماره سند" || label.contains("شماره سند") -> docCol = cIdx
                label == "شرح سند" || label.contains("شرح سند") || label == "شرح" -> descCol = cIdx
                label == "نوع تراکنش" || label.contains("نوع تراکنش") -> typeCol = cIdx
                label.startsWith("واریز") -> depCol = cIdx
                label.startsWith("برداشت") -> witCol = cIdx
                label.startsWith("مانده") -> balCol = cIdx
            }
        }

        val map = ColumnMap(
            id = idCol,
            date = dateCol,
            doc = docCol,
            desc = descCol,
            type = typeCol,
            deposit = depCol,
            withdraw = witCol,
            balance = balCol
        )
        return if (map.isValid) map else null
    }

    private fun extractBluStatementFromSheets(
        sheets: List<List<List<String>>>,
        fileName: String
    ): ParsedStatement {
        var owner = "صاحب حساب بلوبانک"
        var branch = "بلوبانک (بانک سامان)"
        var openDate = "—"
        var sheba = "—"
        var period = "—"
        var initialBalance = 0L
        var finalBalance = 0L
        var avgBalance = 0L

        val parsedTx = mutableListOf<RawTransaction>()
        var foundAnyHeader = false

        for (rows in sheets) {
            var colMap: ColumnMap? = null

            for (r in rows.indices) {
                val row = rows[r]
                if (row.isEmpty()) continue

                val detected = detectBluHeaderColumns(row)
                if (detected != null) {
                    colMap = detected
                    foundAnyHeader = true
                    continue
                }

                if (colMap == null && r < 30) {
                    for (c in row.indices) {
                        val cellText = PersianTextUtils.normalizePersianText(row[c], removeZwnj = false)
                        if (cellText.isEmpty()) continue

                        fun extractMetaValue(prefix: String): String {
                            val afterColon = cellText.drop(prefix.length).trim().removePrefix(":").trim()
                            if (afterColon.isNotEmpty()) return afterColon
                            for (nc in (c + 1) until minOf(c + 6, row.size)) {
                                val nextVal = PersianTextUtils.normalizePersianText(row[nc], removeZwnj = false)
                                if (nextVal.isNotEmpty()) return nextVal
                            }
                            return ""
                        }

                        when {
                            cellText.startsWith("نام صاحب حساب") -> {
                                val v = extractMetaValue("نام صاحب حساب")
                                if (v.isNotEmpty()) owner = v
                            }
                            cellText.startsWith("شهر محل افتتاح حساب") -> {
                                val v = extractMetaValue("شهر محل افتتاح حساب")
                                if (v.isNotEmpty()) branch = v
                            }
                            cellText.startsWith("تاریخ افتتاح حساب") -> {
                                val v = extractMetaValue("تاریخ افتتاح حساب")
                                if (v.isNotEmpty()) openDate = v
                            }
                            cellText.startsWith("شماره شبا") -> {
                                val v = extractMetaValue("شماره شبا")
                                if (v.isNotEmpty()) sheba = v
                            }
                            cellText.startsWith("صورتحساب از تاریخ") -> {
                                val v = extractMetaValue("صورتحساب از تاریخ")
                                if (v.isNotEmpty()) period = v
                            }
                            cellText.startsWith("مانده از قبل") -> {
                                val v = extractMetaValue("مانده از قبل")
                                if (v.isNotEmpty()) initialBalance = PersianTextUtils.parseNumberFromText(v)
                            }
                            cellText.startsWith("معدل موجودی") -> {
                                val v = extractMetaValue("معدل موجودی")
                                if (v.isNotEmpty()) avgBalance = PersianTextUtils.parseNumberFromText(v)
                            }
                            cellText.startsWith("مانده:") || cellText == "مانده" -> {
                                val v = extractMetaValue("مانده")
                                if (v.isNotEmpty()) finalBalance = PersianTextUtils.parseNumberFromText(v)
                            }
                        }
                    }
                    continue
                }

                val activeMap = colMap ?: continue

                val dateStr = PersianTextUtils.toEnglishDigits(row.getOrNull(activeMap.date).orEmpty()).trim()
                val descStr = row.getOrNull(activeMap.desc).orEmpty().trim()
                if (dateStr.isEmpty() || descStr.isEmpty()) continue
                if (!Regex("^\\d{4}/\\d{2}/\\d{2}").containsMatchIn(dateStr)) continue

                val dep = PersianTextUtils.parseNumberFromText(row.getOrNull(activeMap.deposit))
                val wit = PersianTextUtils.parseNumberFromText(row.getOrNull(activeMap.withdraw))
                val bal = PersianTextUtils.parseNumberFromText(row.getOrNull(activeMap.balance))
                val docStr = row.getOrNull(activeMap.doc).orEmpty().trim()
                val typeStr = row.getOrNull(activeMap.type).orEmpty().trim().ifEmpty { "سایر" }

                parsedTx.add(
                    RawTransaction(
                        id = parsedTx.size + 1,
                        date = dateStr,
                        doc = docStr,
                        desc = descStr,
                        type = typeStr,
                        deposit = dep,
                        withdraw = wit,
                        balance = bal
                    )
                )
            }
        }

        if (!foundAnyHeader || parsedTx.isEmpty()) {
            throw IllegalArgumentException("ساختار جدول صورت‌حساب بلوبانک در این فایل یافت نشد یا ردیف تراکنشی وجود نداشت.")
        }

        if (finalBalance == 0L && parsedTx.isNotEmpty()) {
            finalBalance = parsedTx.first().balance
        }

        if (period == "—" && parsedTx.isNotEmpty()) {
            val allDates = parsedTx.map { it.date.split(" ").firstOrNull().orEmpty() }.filter { it.isNotEmpty() }.sorted()
            if (allDates.isNotEmpty()) {
                period = "${allDates.first()} تا ${allDates.last()}"
            }
        }

        val meta = BluAccountMeta(
            owner = owner,
            branch = branch,
            openDate = openDate,
            sheba = sheba,
            period = period,
            initialBalance = initialBalance,
            finalBalance = finalBalance,
            avgBalance = avgBalance,
            isEmpty = false,
            fileName = fileName
        )

        return ParsedStatement(meta = meta, transactions = parsedTx)
    }

    /**
     * Generates a valid .xlsx file containing the filtered transactions.
     */
    fun writeFilteredXlsx(outputStream: OutputStream, transactions: List<EnrichedTransaction>) {
        ZipOutputStream(outputStream).use { zos ->
            zos.putNextEntry(ZipEntry("[Content_Types].xml"))
            zos.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>""".toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("_rels/.rels"))
            zos.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("xl/workbook.xml"))
            zos.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="تراکنش‌های فیلترشده" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>""".toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zos.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val sb = StringBuilder()
            sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetViews><sheetView rightToLeft="1" workbookViewId="0"/></sheetViews><sheetData>""")

            val headers = listOf(
                "ردیف",
                "تاریخ",
                "نوع تراکنش",
                "طرف حساب",
                "شرح سند",
                "شماره سند",
                "واریز (ریال)",
                "برداشت (ریال)",
                "مانده (ریال)"
            )
            sb.append("""<row r="1">""")
            headers.forEachIndexed { idx, h ->
                val colLetter = ('A' + idx)
                sb.append("""<c r="${colLetter}1" t="inlineStr"><is><t>${escapeXml(h)}</t></is></c>""")
            }
            sb.append("""</row>""")

            transactions.forEachIndexed { rIdx, tx ->
                val rowNum = rIdx + 2
                sb.append("""<row r="$rowNum">""")
                sb.append("""<c r="A$rowNum"><v>${tx.id}</v></c>""")
                sb.append("""<c r="B$rowNum" t="inlineStr"><is><t>${escapeXml(tx.date)}</t></is></c>""")
                sb.append("""<c r="C$rowNum" t="inlineStr"><is><t>${escapeXml(tx.type)}</t></is></c>""")
                sb.append("""<c r="D$rowNum" t="inlineStr"><is><t>${escapeXml(tx.entity)}</t></is></c>""")
                sb.append("""<c r="E$rowNum" t="inlineStr"><is><t>${escapeXml(tx.desc)}</t></is></c>""")
                sb.append("""<c r="F$rowNum" t="inlineStr"><is><t>${escapeXml(tx.doc)}</t></is></c>""")
                sb.append("""<c r="G$rowNum"><v>${tx.deposit}</v></c>""")
                sb.append("""<c r="H$rowNum"><v>${tx.withdraw}</v></c>""")
                sb.append("""<c r="I$rowNum"><v>${tx.balance}</v></c>""")
                sb.append("""</row>""")
            }

            sb.append("""</sheetData></worksheet>""")
            zos.write(sb.toString().toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
