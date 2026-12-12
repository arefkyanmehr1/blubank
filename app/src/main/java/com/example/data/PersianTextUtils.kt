package com.example.data

import java.text.Normalizer
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object PersianTextUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: Any?): String {
        if (input == null) return ""
        val s = input.toString()
        val sb = StringBuilder(s.length)
        for (ch in s) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String?): String {
        if (input.isNullOrEmpty()) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append((ch - '۰').digitToChar())
                in '٠'..'٩' -> sb.append((ch - '٠').digitToChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizePersianText(input: String?, removeZwnj: Boolean = true): String {
        if (input.isNullOrEmpty()) return ""
        var s = Normalizer.normalize(input, Normalizer.Form.NFKC)
        s = toEnglishDigits(s)
        s = s.replace(Regex("[يۍېى]"), "ی").replace(Regex("[كڪګ]"), "ک")
        s = s.replace(Regex("[\\u200B-\\u200D\\uFEFF]"), if (removeZwnj) "" else " ")
        s = s.replace(Regex("\\s+"), " ").trim()
        return s
    }

    fun buildCanonicalNameKey(name: String?): String {
        val norm = normalizePersianText(name, removeZwnj = true)
            .replace(Regex("[*،,\\-–_().:;/\\\\]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (norm.isEmpty()) return ""
        return norm.split(" ").filter { it.isNotBlank() }.sorted().joinToString("")
    }

    fun formatMoney(rialAmount: Long, unit: CurrencyUnit, includeUnit: Boolean = false): String {
        val value = if (unit == CurrencyUnit.TOMAN) {
            (rialAmount.toDouble() / 10.0).roundToLong()
        } else {
            rialAmount
        }
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(abs(value))
        val sign = if (value < 0) "-" else ""
        val unitSuffix = if (includeUnit) " ${unit.label}" else ""
        return toPersianDigits("$sign$formatted") + unitSuffix
    }

    fun formatShortWords(rialAmount: Long, unit: CurrencyUnit): String {
        val valAbs = abs(
            if (unit == CurrencyUnit.TOMAN) (rialAmount.toDouble() / 10.0).roundToLong() else rialAmount
        )
        if (valAbs == 0L) return "۰ ${unit.label}"
        return when {
            valAbs >= 1_000_000_000L -> {
                val b = String.format(Locale.US, "%.2f", valAbs / 1_000_000_000.0).removeSuffix(".00")
                "${toPersianDigits(b)} میلیارد ${unit.label}"
            }
            valAbs >= 1_000_000L -> {
                val m = String.format(Locale.US, "%.2f", valAbs / 1_000_000.0).removeSuffix(".00")
                "${toPersianDigits(m)} میلیون ${unit.label}"
            }
            valAbs >= 1_000L -> {
                val k = NumberFormat.getNumberInstance(Locale.US).format((valAbs / 1000.0).roundToLong())
                "${toPersianDigits(k)} هزار ${unit.label}"
            }
            else -> "${toPersianDigits(valAbs)} ${unit.label}"
        }
    }

    fun parseNumberFromText(text: String?): Long {
        if (text.isNullOrBlank()) return 0L
        val eng = toEnglishDigits(text).replace(",", "").trim()
        eng.toDoubleOrNull()?.let { return it.roundToLong() }
        val match = Regex("[-+]?\\d+(?:\\.\\d+)?(?:[eE][-+]?\\d+)?").find(eng) ?: return 0L
        return match.value.toDoubleOrNull()?.roundToLong() ?: 0L
    }

    data class CounterpartyParseResult(
        val entity: String,
        val rawPersonName: String,
        val isPerson: Boolean,
        val isSelfTransfer: Boolean,
        val accountId: String,
        val personKey: String,
        val canonicalName: String
    )

    fun parseCounterpartyInfo(
        rawDesc: String,
        rawType: String,
        ownerName: String
    ): CounterpartyParseResult {
        val desc = toEnglishDigits(normalizePersianText(rawDesc, removeZwnj = false))
        val type = normalizePersianText(rawType, removeZwnj = false)
        val ownerCanon = buildCanonicalNameKey(ownerName)

        val shebaMatch = Regex("IR\\d{22,24}", RegexOption.IGNORE_CASE).find(desc)
        val depositAccMatch = Regex("(?:شماره\\s*سپرده|به\\s*سپرده|از\\s*سپرده)[:\\s]+(\\d{8,22})").find(desc)
        val cardMatch = Regex("(?:شماره|کارت)[:\\s]+(\\d{16})").find(desc)

        val accountId = when {
            shebaMatch != null -> shebaMatch.value.uppercase(Locale.US)
            depositAccMatch != null -> "ACC:${depositAccMatch.groupValues[1]}"
            cardMatch != null -> "CARD:${cardMatch.groupValues[1]}"
            else -> ""
        }

        val nonPersonTypes = setOf("کارمزد", "قبض", "اینترنت", "خرید اینترنتی", "خرید از فروشگاه")
        val isNonPersonType = type in nonPersonTypes ||
            desc.startsWith("خرید کالا و خدمات") ||
            desc.startsWith("پرداخت قبض") ||
            desc.contains("بابت خرید بسته اینترنتی") ||
            desc.contains("بابت خرید شارژ") ||
            desc.contains("بابت کارمزد")

        if (isNonPersonType) {
            val label = when {
                desc.contains("خرید کالا و خدمات") -> {
                    val pspMatch = Regex("(?:از اینترنت|از پایانه فروش)\\s+\\d+\\s+(.+?)(?:\\s+ش\\s*م|$)").find(desc)
                    if (pspMatch != null && pspMatch.groupValues[1].isNotBlank()) {
                        "درگاه / پایانه ${pspMatch.groupValues[1].trim()}"
                    } else {
                        "خرید فروشگاهی / اینترنتی"
                    }
                }
                type == "کارمزد" || desc.contains("بابت کارمزد") -> "کارمزد بانکی شتاب"
                type == "قبض" || desc.startsWith("پرداخت قبض") -> "پرداخت قبض"
                type == "اینترنت" || desc.contains("بسته اینترنتی") || desc.contains("خرید شارژ") -> "خرید بسته اینترنت / شارژ"
                else -> type.ifBlank { "تراکنش خدماتی" }
            }
            return CounterpartyParseResult(
                entity = label,
                rawPersonName = label,
                isPerson = false,
                isSelfTransfer = false,
                accountId = accountId,
                personKey = "",
                canonicalName = ""
            )
        }

        val benamMatch = Regex("بنام\\s*:?\\s*(.+?)(?=\\s+از\\s+درگاه|\\s+از\\s+کیوسک|\\s+-\\s+|\\s+ش\\s*م\\s*:|$)").find(desc)
        val extractedName = benamMatch?.groupValues?.getOrNull(1)
            ?.replace("*", "")
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            .orEmpty()

        if (extractedName.isNotEmpty()) {
            val canon = buildCanonicalNameKey(extractedName)
            val isSelf = ownerCanon.isNotEmpty() && canon.isNotEmpty() && canon == ownerCanon
            val displayEntity = if (isSelf) "$extractedName (حساب شخصی شما)" else extractedName
            return CounterpartyParseResult(
                entity = displayEntity,
                rawPersonName = extractedName,
                isPerson = true,
                isSelfTransfer = isSelf,
                accountId = accountId,
                personKey = canon.ifEmpty { accountId.ifEmpty { extractedName } },
                canonicalName = canon
            )
        }

        val fallback = type.ifBlank { "تراکنش بانکی" }
        return CounterpartyParseResult(
            entity = fallback,
            rawPersonName = fallback,
            isPerson = false,
            isSelfTransfer = false,
            accountId = accountId,
            personKey = "",
            canonicalName = ""
        )
    }

    fun enrichTransactions(rawList: List<RawTransaction>, ownerName: String): List<EnrichedTransaction> {
        val preliminary = rawList.mapIndexed { idx, item ->
            val cleanDate = toEnglishDigits(normalizePersianText(item.date)).trim()
            val parts = cleanDate.split(" ")
            val dateOnly = parts.getOrNull(0).orEmpty()
            val timeOnly = parts.getOrNull(1) ?: "00:00:00"
            val hour = timeOnly.split(":").getOrNull(0)?.toIntOrNull() ?: 0
            val normDesc = normalizePersianText(item.desc, removeZwnj = false)
            val normType = normalizePersianText(item.type.ifBlank { "سایر" }, removeZwnj = false)
            val cp = parseCounterpartyInfo(normDesc, normType, ownerName)
            val extractedAccounts = IranianBankDirectory.extractAccountsFromDescription(normDesc)
            val primaryBank = extractedAccounts.firstNotNullOfOrNull { it.bankInfo }
            val bankNamesForSearch = extractedAccounts.mapNotNull { it.bankInfo?.nameFa }.joinToString(" ")
            val accountsForSearch = extractedAccounts.joinToString(" ") { it.rawValue }

            val searchIndex = normalizePersianText(
                "$normDesc ${cp.entity} $normType ${item.doc} ${cp.accountId} $bankNamesForSearch $accountsForSearch",
                removeZwnj = true
            ).lowercase(Locale.ROOT)

            EnrichedTransaction(
                id = if (item.id > 0) item.id else (idx + 1),
                date = cleanDate,
                dateOnly = dateOnly,
                timeOnly = timeOnly,
                hour = hour.coerceIn(0, 23),
                doc = item.doc,
                desc = normDesc,
                type = normType,
                deposit = item.deposit,
                withdraw = item.withdraw,
                balance = item.balance,
                entity = cp.entity,
                rawPersonName = cp.rawPersonName,
                isPerson = cp.isPerson,
                isSelfTransfer = cp.isSelfTransfer,
                accountId = cp.accountId,
                personKey = cp.personKey,
                canonicalName = cp.canonicalName,
                searchIndex = searchIndex,
                extractedAccounts = extractedAccounts,
                primaryBankInfo = primaryBank
            )
        }

        val accountToCanon = mutableMapOf<String, String>()
        preliminary.forEach { tx ->
            if (tx.isPerson && tx.accountId.isNotEmpty() && tx.canonicalName.isNotEmpty()) {
                accountToCanon[tx.accountId] = tx.canonicalName
            }
        }

        return preliminary.map { tx ->
            if (tx.isPerson && tx.accountId.isNotEmpty() && accountToCanon.containsKey(tx.accountId)) {
                tx.copy(personKey = accountToCanon.getValue(tx.accountId))
            } else {
                tx
            }
        }
    }
}
