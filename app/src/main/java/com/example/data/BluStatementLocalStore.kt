package com.example.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonWriter
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/**
 * Atomic, streaming on-device storage for the parsed BluBank Excel statement.
 * Keeps the user's imported statement persisted in private app storage until
 * they explicitly choose to delete/clear the Excel file.
 */
object BluStatementLocalStore {

    private const val FILE_NAME = "saved_blu_statement.json"
    private const val TEMP_FILE_NAME = "saved_blu_statement.json.tmp"
    private val fileLock = Any()

    private fun statementFile(context: Context): File =
        File(context.applicationContext.filesDir, FILE_NAME)

    private fun tempFile(context: Context): File =
        File(context.applicationContext.filesDir, TEMP_FILE_NAME)

    fun hasSavedStatement(context: Context): Boolean = synchronized(fileLock) {
        val file = statementFile(context)
        file.exists() && file.length() > 0L
    }

    fun save(context: Context, statement: BluExcelParser.ParsedStatement) = synchronized(fileLock) {
        val target = statementFile(context)
        val tmp = tempFile(context)
        if (tmp.exists()) {
            tmp.delete()
        }

        FileOutputStream(tmp).use { fos ->
            BufferedWriter(OutputStreamWriter(fos, Charsets.UTF_8)).use { bw ->
                JsonWriter(bw).use { writer ->
                    writer.beginObject()

                    writer.name("meta")
                    writer.beginObject()
                    writer.name("owner").value(statement.meta.owner)
                    writer.name("branch").value(statement.meta.branch)
                    writer.name("openDate").value(statement.meta.openDate)
                    writer.name("sheba").value(statement.meta.sheba)
                    writer.name("period").value(statement.meta.period)
                    writer.name("initialBalance").value(statement.meta.initialBalance)
                    writer.name("finalBalance").value(statement.meta.finalBalance)
                    writer.name("avgBalance").value(statement.meta.avgBalance)
                    writer.name("isEmpty").value(statement.meta.isEmpty)
                    writer.name("fileName").value(statement.meta.fileName)
                    writer.endObject()

                    writer.name("transactions")
                    writer.beginArray()
                    for (tx in statement.transactions) {
                        writer.beginObject()
                        writer.name("id").value(tx.id)
                        writer.name("date").value(tx.date)
                        writer.name("doc").value(tx.doc)
                        writer.name("desc").value(tx.desc)
                        writer.name("type").value(tx.type)
                        writer.name("deposit").value(tx.deposit)
                        writer.name("withdraw").value(tx.withdraw)
                        writer.name("balance").value(tx.balance)
                        writer.endObject()
                    }
                    writer.endArray()

                    writer.endObject()
                    writer.flush()
                    bw.flush()
                    runCatching { fos.fd.sync() }
                }
            }
        }

        if (!tmp.renameTo(target)) {
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
        }
    }

    fun load(context: Context): BluExcelParser.ParsedStatement? = synchronized(fileLock) {
        val file = statementFile(context)
        if (!file.exists() || file.length() == 0L) return null

        return runCatching {
            var meta: BluAccountMeta? = null
            val transactions = ArrayList<RawTransaction>()

            FileInputStream(file).use { fis ->
                BufferedReader(InputStreamReader(fis, Charsets.UTF_8)).use { br ->
                    JsonReader(br).use { reader ->
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "meta" -> meta = readMeta(reader)
                                "transactions" -> {
                                    reader.beginArray()
                                    while (reader.hasNext()) {
                                        transactions.add(readTransaction(reader))
                                    }
                                    reader.endArray()
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                    }
                }
            }

            val parsedMeta = meta
            if (parsedMeta == null || parsedMeta.isEmpty || transactions.isEmpty()) {
                null
            } else {
                BluExcelParser.ParsedStatement(
                    meta = parsedMeta,
                    transactions = transactions
                )
            }
        }.onFailure {
            // Remove corrupted file if parsing fails
            runCatching { file.delete() }
        }.getOrNull()
    }

    fun clear(context: Context) = synchronized(fileLock) {
        runCatching { statementFile(context).delete() }
        runCatching { tempFile(context).delete() }
    }

    private fun readMeta(reader: JsonReader): BluAccountMeta {
        var owner = "حساب بلوبانک"
        var branch = "—"
        var openDate = "—"
        var sheba = "—"
        var period = "—"
        var initialBalance = 0L
        var finalBalance = 0L
        var avgBalance = 0L
        var isEmpty = true
        var fileName = ""

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "owner" -> owner = reader.nextString()
                "branch" -> branch = reader.nextString()
                "openDate" -> openDate = reader.nextString()
                "sheba" -> sheba = reader.nextString()
                "period" -> period = reader.nextString()
                "initialBalance" -> initialBalance = reader.nextLong()
                "finalBalance" -> finalBalance = reader.nextLong()
                "avgBalance" -> avgBalance = reader.nextLong()
                "isEmpty" -> isEmpty = reader.nextBoolean()
                "fileName" -> fileName = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return BluAccountMeta(
            owner = owner,
            branch = branch,
            openDate = openDate,
            sheba = sheba,
            period = period,
            initialBalance = initialBalance,
            finalBalance = finalBalance,
            avgBalance = avgBalance,
            isEmpty = isEmpty,
            fileName = fileName
        )
    }

    private fun readTransaction(reader: JsonReader): RawTransaction {
        var id = 0
        var date = ""
        var doc = ""
        var desc = ""
        var type = ""
        var deposit = 0L
        var withdraw = 0L
        var balance = 0L

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextInt()
                "date" -> date = reader.nextString()
                "doc" -> doc = reader.nextString()
                "desc" -> desc = reader.nextString()
                "type" -> type = reader.nextString()
                "deposit" -> deposit = reader.nextLong()
                "withdraw" -> withdraw = reader.nextLong()
                "balance" -> balance = reader.nextLong()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return RawTransaction(
            id = id,
            date = date,
            doc = doc,
            desc = desc,
            type = type,
            deposit = deposit,
            withdraw = withdraw,
            balance = balance
        )
    }
}
