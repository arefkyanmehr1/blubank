package com.example.data

import androidx.compose.runtime.Immutable
import java.util.Locale

enum class IranianBankLogoShape {
    BLU,
    SAMAN,
    MELLI,
    MELLAT,
    SADERAT,
    TEJARAT,
    SEPAH,
    MASKAN,
    KESHAVARZI,
    PASARGAD,
    PARSIAN,
    EGHTESAD_NOVIN,
    AYANDEH,
    SHAHR,
    SINA,
    KARAFARIN,
    GARDESHGARI,
    RESALAT,
    REFAH,
    POST_BANK,
    KHAVARMIANEH,
    SARMAYEH,
    DEY,
    IRANZAMIN,
    MEHR_IRAN,
    TOSEE_TAAVON,
    SANAT_MADAN,
    CENTRAL_BANK,
    GENERIC
}

@Immutable
data class IranianBankInfo(
    val code: String,
    val nameFa: String,
    val shortNameFa: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val logoShape: IranianBankLogoShape
)

@Immutable
data class ExtractedBankAccount(
    val type: BankAccountNumberType,
    val rawValue: String,
    val formattedValue: String,
    val bankInfo: IranianBankInfo?
) {
    val typeLabelFa: String
        get() = when (type) {
            BankAccountNumberType.CARD -> "شماره کارت"
            BankAccountNumberType.SHEBA -> "شماره شبا"
            BankAccountNumberType.DEPOSIT -> "شماره سپرده"
        }
}

enum class BankAccountNumberType {
    CARD,
    SHEBA,
    DEPOSIT
}

object IranianBankDirectory {

    val BLU_BANK = IranianBankInfo(
        code = "BLU",
        nameFa = "بلوبانک (سامان)",
        shortNameFa = "بلوبانک",
        primaryColorHex = 0xFF3984E3,
        secondaryColorHex = 0xFF1E58A8,
        logoShape = IranianBankLogoShape.BLU
    )

    val SAMAN = IranianBankInfo(
        code = "SAMAN",
        nameFa = "بانک سامان",
        shortNameFa = "سامان",
        primaryColorHex = 0xFF0072BC,
        secondaryColorHex = 0xFF00A8E8,
        logoShape = IranianBankLogoShape.SAMAN
    )

    val MELLI = IranianBankInfo(
        code = "MELLI",
        nameFa = "بانک ملی ایران",
        shortNameFa = "ملی",
        primaryColorHex = 0xFFD97706,
        secondaryColorHex = 0xFF1E3A8A,
        logoShape = IranianBankLogoShape.MELLI
    )

    val MELLAT = IranianBankInfo(
        code = "MELLAT",
        nameFa = "بانک ملت",
        shortNameFa = "ملت",
        primaryColorHex = 0xFFDC2626,
        secondaryColorHex = 0xFFF59E0B,
        logoShape = IranianBankLogoShape.MELLAT
    )

    val SADERAT = IranianBankInfo(
        code = "SADERAT",
        nameFa = "بانک صادرات ایران",
        shortNameFa = "صادرات",
        primaryColorHex = 0xFF1D4ED8,
        secondaryColorHex = 0xFF1E3A8A,
        logoShape = IranianBankLogoShape.SADERAT
    )

    val TEJARAT = IranianBankInfo(
        code = "TEJARAT",
        nameFa = "بانک تجارت",
        shortNameFa = "تجارت",
        primaryColorHex = 0xFF2563EB,
        secondaryColorHex = 0xFF0284C7,
        logoShape = IranianBankLogoShape.TEJARAT
    )

    val SEPAH = IranianBankInfo(
        code = "SEPAH",
        nameFa = "بانک سپه",
        shortNameFa = "سپه",
        primaryColorHex = 0xFFEA580C,
        secondaryColorHex = 0xFF9A3412,
        logoShape = IranianBankLogoShape.SEPAH
    )

    val MASKAN = IranianBankInfo(
        code = "MASKAN",
        nameFa = "بانک مسکن",
        shortNameFa = "مسکن",
        primaryColorHex = 0xFFEA580C,
        secondaryColorHex = 0xFFC2410C,
        logoShape = IranianBankLogoShape.MASKAN
    )

    val KESHAVARZI = IranianBankInfo(
        code = "KESHAVARZI",
        nameFa = "بانک کشاورزی",
        shortNameFa = "کشاورزی",
        primaryColorHex = 0xFF15803D,
        secondaryColorHex = 0xFFCA8A04,
        logoShape = IranianBankLogoShape.KESHAVARZI
    )

    val PASARGAD = IranianBankInfo(
        code = "PASARGAD",
        nameFa = "بانک پاسارگاد",
        shortNameFa = "پاسارگاد",
        primaryColorHex = 0xFFB45309,
        secondaryColorHex = 0xFF1E293B,
        logoShape = IranianBankLogoShape.PASARGAD
    )

    val PARSIAN = IranianBankInfo(
        code = "PARSIAN",
        nameFa = "بانک پارسیان",
        shortNameFa = "پارسیان",
        primaryColorHex = 0xFFB91C1C,
        secondaryColorHex = 0xFFD97706,
        logoShape = IranianBankLogoShape.PARSIAN
    )

    val EGHTESAD_NOVIN = IranianBankInfo(
        code = "ENBANK",
        nameFa = "بانک اقتصاد نوین",
        shortNameFa = "اقتصاد نوین",
        primaryColorHex = 0xFF6D28D9,
        secondaryColorHex = 0xFF4C1D95,
        logoShape = IranianBankLogoShape.EGHTESAD_NOVIN
    )

    val AYANDEH = IranianBankInfo(
        code = "AYANDEH",
        nameFa = "بانک آینده",
        shortNameFa = "آینده",
        primaryColorHex = 0xFF92400E,
        secondaryColorHex = 0xFF0D9488,
        logoShape = IranianBankLogoShape.AYANDEH
    )

    val SHAHR = IranianBankInfo(
        code = "SHAHR",
        nameFa = "بانک شهر",
        shortNameFa = "شهر",
        primaryColorHex = 0xFFE11D48,
        secondaryColorHex = 0xFF0284C7,
        logoShape = IranianBankLogoShape.SHAHR
    )

    val SINA = IranianBankInfo(
        code = "SINA",
        nameFa = "بانک سینا",
        shortNameFa = "سینا",
        primaryColorHex = 0xFF1E40AF,
        secondaryColorHex = 0xFFEAB308,
        logoShape = IranianBankLogoShape.SINA
    )

    val KARAFARIN = IranianBankInfo(
        code = "KARAFARIN",
        nameFa = "بانک کارآفرین",
        shortNameFa = "کارآفرین",
        primaryColorHex = 0xFF047857,
        secondaryColorHex = 0xFF065F46,
        logoShape = IranianBankLogoShape.KARAFARIN
    )

    val GARDESHGARI = IranianBankInfo(
        code = "GARDESHGARI",
        nameFa = "بانک گردشگری",
        shortNameFa = "گردشگری",
        primaryColorHex = 0xFFbe123c,
        secondaryColorHex = 0xFF475569,
        logoShape = IranianBankLogoShape.GARDESHGARI
    )

    val RESALAT = IranianBankInfo(
        code = "RESALAT",
        nameFa = "بانک قرض‌الحسنه رسالت",
        shortNameFa = "رسالت",
        primaryColorHex = 0xFF0284C7,
        secondaryColorHex = 0xFF0D9488,
        logoShape = IranianBankLogoShape.RESALAT
    )

    val REFAH = IranianBankInfo(
        code = "REFAH",
        nameFa = "بانک رفاه کارگران",
        shortNameFa = "رفاه",
        primaryColorHex = 0xFF1D4ED8,
        secondaryColorHex = 0xFF0F766E,
        logoShape = IranianBankLogoShape.REFAH
    )

    val POST_BANK = IranianBankInfo(
        code = "POST",
        nameFa = "پست بانک ایران",
        shortNameFa = "پست بانک",
        primaryColorHex = 0xFF15803D,
        secondaryColorHex = 0xFF1E40AF,
        logoShape = IranianBankLogoShape.POST_BANK
    )

    val KHAVARMIANEH = IranianBankInfo(
        code = "MIDDLE_EAST",
        nameFa = "بانک خاورمیانه",
        shortNameFa = "خاورمیانه",
        primaryColorHex = 0xFFB45309,
        secondaryColorHex = 0xFF0F172A,
        logoShape = IranianBankLogoShape.KHAVARMIANEH
    )

    val SARMAYEH = IranianBankInfo(
        code = "SARMAYEH",
        nameFa = "بانک سرمایه",
        shortNameFa = "سرمایه",
        primaryColorHex = 0xFF334155,
        secondaryColorHex = 0xFF0284C7,
        logoShape = IranianBankLogoShape.SARMAYEH
    )

    val DEY = IranianBankInfo(
        code = "DEY",
        nameFa = "بانک دی",
        shortNameFa = "دی",
        primaryColorHex = 0xFF0891B2,
        secondaryColorHex = 0xFF155E75,
        logoShape = IranianBankLogoShape.DEY
    )

    val IRANZAMIN = IranianBankInfo(
        code = "IRANZAMIN",
        nameFa = "بانک ایران زمین",
        shortNameFa = "ایران زمین",
        primaryColorHex = 0xFF0D9488,
        secondaryColorHex = 0xFF6D28D9,
        logoShape = IranianBankLogoShape.IRANZAMIN
    )

    val MEHR_IRAN = IranianBankInfo(
        code = "MEHR_IRAN",
        nameFa = "بانک قرض‌الحسنه مهر ایران",
        shortNameFa = "مهر ایران",
        primaryColorHex = 0xFF16A34A,
        secondaryColorHex = 0xFF059669,
        logoShape = IranianBankLogoShape.MEHR_IRAN
    )

    val TOSEE_TAAVON = IranianBankInfo(
        code = "TOSEE_TAAVON",
        nameFa = "بانک توسعه تعاون",
        shortNameFa = "توسعه تعاون",
        primaryColorHex = 0xFF0369A1,
        secondaryColorHex = 0xFF0F766E,
        logoShape = IranianBankLogoShape.TOSEE_TAAVON
    )

    val SANAT_MADAN = IranianBankInfo(
        code = "SANAT_MADAN",
        nameFa = "بانک صنعت و معدن",
        shortNameFa = "صنعت و معدن",
        primaryColorHex = 0xFF1E3A8A,
        secondaryColorHex = 0xFFD97706,
        logoShape = IranianBankLogoShape.SANAT_MADAN
    )

    val CENTRAL_BANK = IranianBankInfo(
        code = "CBI",
        nameFa = "بانک مرکزی ج.ا.ا",
        shortNameFa = "بانک مرکزی",
        primaryColorHex = 0xFF1E3A8A,
        secondaryColorHex = 0xFFB45309,
        logoShape = IranianBankLogoShape.CENTRAL_BANK
    )

    val MELAL = IranianBankInfo(
        code = "MELAL",
        nameFa = "موسسه اعتباری ملل",
        shortNameFa = "ملل",
        primaryColorHex = 0xFF1E40AF,
        secondaryColorHex = 0xFFD97706,
        logoShape = IranianBankLogoShape.GENERIC
    )

    val NOOR = IranianBankInfo(
        code = "NOOR",
        nameFa = "موسسه اعتباری نور",
        shortNameFa = "نور",
        primaryColorHex = 0xFF0284C7,
        secondaryColorHex = 0xFFEAB308,
        logoShape = IranianBankLogoShape.GENERIC
    )

    val TOSEE_SADERAT = IranianBankInfo(
        code = "EDBI",
        nameFa = "بانک توسعه صادرات",
        shortNameFa = "توسعه صادرات",
        primaryColorHex = 0xFF047857,
        secondaryColorHex = 0xFF065F46,
        logoShape = IranianBankLogoShape.GENERIC
    )

    // 1. 6-Digit Card BIN Prefixes (پریفیکس ۶ رقمی شماره کارت شبکه شتاب)
    private val cardBinToBankMap: Map<String, IranianBankInfo> = mapOf(
        // بلوبانک (پریفیکس‌های اختصاصی نئوبانک سامان)
        "62198619" to BLU_BANK,
        "62198618" to BLU_BANK,
        // بانک سامان
        "621986" to SAMAN,
        // بانک ملی ایران
        "603799" to MELLI,
        // بانک ملت
        "610433" to MELLAT,
        "991975" to MELLAT,
        // بانک صادرات ایران
        "603769" to SADERAT,
        "903769" to SADERAT,
        // بانک تجارت
        "627353" to TEJARAT,
        "585983" to TEJARAT,
        // بانک سپه (شامل بانک‌های ادغامی انصار، قوامین، حکمت، مهر اقتصاد، کوثر)
        "589210" to SEPAH,
        "627381" to SEPAH, // انصار سابق
        "639599" to SEPAH, // قوامین سابق
        "636949" to SEPAH, // حکمت سابق
        "639370" to SEPAH, // مهر اقتصاد سابق
        "505801" to SEPAH, // کوثر سابق
        // بانک مسکن
        "628023" to MASKAN,
        // بانک کشاورزی
        "603770" to KESHAVARZI,
        "639217" to KESHAVARZI,
        // بانک پاسارگاد (و ویپاد)
        "502229" to PASARGAD,
        "639347" to PASARGAD,
        // بانک پارسیان
        "622106" to PARSIAN,
        "639194" to PARSIAN,
        "627884" to PARSIAN,
        // بانک اقتصاد نوین
        "627412" to EGHTESAD_NOVIN,
        // بانک آینده
        "636214" to AYANDEH,
        // بانک شهر
        "502806" to SHAHR,
        "504706" to SHAHR,
        // بانک سینا
        "639346" to SINA,
        // بانک کارآفرین
        "627488" to KARAFARIN,
        "502910" to KARAFARIN,
        // بانک گردشگری
        "505416" to GARDESHGARI,
        "505426" to GARDESHGARI,
        // بانک قرض‌الحسنه رسالت
        "504172" to RESALAT,
        // بانک رفاه کارگران
        "589463" to REFAH,
        // پست بانک ایران
        "627760" to POST_BANK,
        // بانک خاورمیانه
        "585947" to KHAVARMIANEH,
        // بانک سرمایه
        "639607" to SARMAYEH,
        // بانک دی
        "502938" to DEY,
        // بانک ایران زمین
        "505785" to IRANZAMIN,
        // بانک قرض‌الحسنه مهر ایران
        "606373" to MEHR_IRAN,
        // بانک توسعه تعاون
        "502908" to TOSEE_TAAVON,
        // بانک صنعت و معدن
        "627961" to SANAT_MADAN,
        // بانک توسعه صادرات
        "627648" to TOSEE_SADERAT,
        "207177" to TOSEE_SADERAT,
        // موسسه ملل
        "606256" to MELAL,
        // موسسه نور
        "507677" to NOOR,
        // بانک مرکزی
        "636795" to CENTRAL_BANK
    )

    // 2. 3-Digit Iranian IBAN (Sheba) Bank Identifier Codes (IRxx [BBB] ...)
    private val shebaBankCodeMap: Map<String, IranianBankInfo> = mapOf(
        "010" to CENTRAL_BANK,
        "011" to SANAT_MADAN,
        "012" to MELLAT,
        "013" to REFAH,
        "014" to MASKAN,
        "015" to SEPAH,
        "016" to KESHAVARZI,
        "017" to MELLI,
        "018" to TEJARAT,
        "019" to SADERAT,
        "020" to TOSEE_SADERAT,
        "021" to POST_BANK,
        "022" to TOSEE_TAAVON,
        "053" to KARAFARIN,
        "054" to PARSIAN,
        "055" to EGHTESAD_NOVIN,
        "056" to SAMAN,
        "057" to PASARGAD,
        "058" to SARMAYEH,
        "059" to SINA,
        "060" to MEHR_IRAN,
        "061" to SHAHR,
        "062" to AYANDEH,
        "063" to SEPAH, // انصار سابق
        "064" to GARDESHGARI,
        "065" to SEPAH, // حکمت سابق
        "066" to DEY,
        "069" to IRANZAMIN,
        "070" to RESALAT,
        "073" to SEPAH, // کوثر سابق
        "075" to MELAL,
        "078" to KHAVARMIANEH,
        "079" to SEPAH, // مهر اقتصاد سابق
        "080" to NOOR
    )

    /**
     * Detects the Iranian bank from a 16-digit card number (checks 8-digit Blu prefix first, then 6-digit BIN).
     */
    fun detectFromCardNumber(cardNumber: String): IranianBankInfo? {
        val digits = PersianTextUtils.toEnglishDigits(cardNumber).filter { it.isDigit() }
        if (digits.length < 6) return null
        if (digits.length >= 8) {
            cardBinToBankMap[digits.substring(0, 8)]?.let { return it }
        }
        return cardBinToBankMap[digits.substring(0, 6)]
    }

    /**
     * Detects the Iranian bank from a 26-character Iranian Sheba/IBAN (IR + 2 check digits + 3 bank code digits + ...).
     * Also recognizes BluBank's Saman branch codes (0560611 / 05600845) inside Saman IBANs.
     */
    fun detectFromSheba(sheba: String): IranianBankInfo? {
        val clean = PersianTextUtils.toEnglishDigits(sheba)
            .uppercase(Locale.US)
            .replace(Regex("[^A-Z0-9]"), "")
        if (!clean.startsWith("IR") || clean.length < 7) return null
        val bankCode3 = clean.substring(4, 7)
        if (bankCode3 == "056" && clean.length >= 11) {
            val subCode = clean.substring(4, 11)
            if (subCode.startsWith("0560611")) {
                return BLU_BANK
            }
        }
        return shebaBankCodeMap[bankCode3]
    }

    /**
     * Detects bank from deposit account number or transaction description context.
     */
    fun detectFromDepositOrContext(depositNumber: String, rawDesc: String): IranianBankInfo? {
        val normDesc = PersianTextUtils.normalizePersianText(rawDesc, removeZwnj = false)
        // Check explicit bank names in description if any
        when {
            normDesc.contains("بلوبانک") || normDesc.contains("بلو بانک") -> return BLU_BANK
            normDesc.contains("بانک سامان") -> return SAMAN
            normDesc.contains("بانک ملی") -> return MELLI
            normDesc.contains("بانک ملت") -> return MELLAT
            normDesc.contains("بانک صادرات") -> return SADERAT
            normDesc.contains("بانک تجارت") -> return TEJARAT
            normDesc.contains("بانک سپه") -> return SEPAH
            normDesc.contains("بانک پاسارگاد") -> return PASARGAD
            normDesc.contains("بانک پارسیان") -> return PARSIAN
            normDesc.contains("بانک مسکن") -> return MASKAN
            normDesc.contains("بانک کشاورزی") -> return KESHAVARZI
            normDesc.contains("بانک رسالت") -> return RESALAT
            normDesc.contains("بانک مهر") -> return MEHR_IRAN
            normDesc.contains("بانک آینده") -> return AYANDEH
            normDesc.contains("بانک شهر") -> return SHAHR
            normDesc.contains("بانک رفاه") -> return REFAH
        }
        if (depositNumber.isNotEmpty()) {
            return BLU_BANK
        }
        return null
    }

    fun formatCardNumberLtr(card16: String): String {
        val digits = PersianTextUtils.toEnglishDigits(card16).filter { it.isDigit() }
        return digits.chunked(4).joinToString("-")
    }

    fun formatShebaLtr(sheba: String): String {
        val clean = PersianTextUtils.toEnglishDigits(sheba)
            .uppercase(Locale.US)
            .replace(Regex("[^A-Z0-9]"), "")
        return clean
    }

    /**
     * Extracts all card numbers (16 digits), Sheba/IBANs (IR + 24 digits), and deposit account numbers
     * from a BluBank transaction description, along with automatic Iranian bank recognition.
     */
    fun extractAccountsFromDescription(rawDesc: String): List<ExtractedBankAccount> {
        val desc = PersianTextUtils.normalizePersianText(rawDesc, removeZwnj = false)
        val result = mutableListOf<ExtractedBankAccount>()
        val seenRaw = mutableSetOf<String>()

        // 1. Extract all Sheba / IBANs (IR followed by 22..24 digits)
        Regex("IR\\d{22,24}", RegexOption.IGNORE_CASE).findAll(desc).forEach { match ->
            val rawSheba = match.value.uppercase(Locale.US)
            if (seenRaw.add(rawSheba)) {
                val bank = detectFromSheba(rawSheba)
                result.add(
                    ExtractedBankAccount(
                        type = BankAccountNumberType.SHEBA,
                        rawValue = rawSheba,
                        formattedValue = formatShebaLtr(rawSheba),
                        bankInfo = bank
                    )
                )
            }
        }

        // 2. Extract all 16-digit card numbers (either after "کارت" / "شماره" or standalone 16 digits not inside an IR sheba)
        val descWithoutSheba = desc.replace(Regex("IR\\d{22,24}", RegexOption.IGNORE_CASE), " ")
        Regex("\\b(\\d{16})\\b").findAll(descWithoutSheba).forEach { match ->
            val card16 = match.groupValues[1]
            val bank = detectFromCardNumber(card16)
            // Accept if it matches a known Iranian bank BIN or is preceded by کارت / شماره
            if (bank != null || desc.contains("کارت")) {
                if (seenRaw.add(card16)) {
                    result.add(
                        ExtractedBankAccount(
                            type = BankAccountNumberType.CARD,
                            rawValue = card16,
                            formattedValue = formatCardNumberLtr(card16),
                            bankInfo = bank
                        )
                    )
                }
            }
        }

        // 3. Extract deposit account numbers (شماره سپرده / حساب)
        Regex("(?:شماره\\s*سپرده|به\\s*سپرده|از\\s*سپرده|شماره\\s*حساب)[:\\s]+([0-9.\\-]{8,22})").findAll(descWithoutSheba).forEach { match ->
            val rawAcc = match.groupValues[1].trim()
            val digitsOnly = rawAcc.filter { it.isDigit() }
            if (digitsOnly.length in 8..22 && seenRaw.add(digitsOnly)) {
                val bank = detectFromDepositOrContext(digitsOnly, desc)
                result.add(
                    ExtractedBankAccount(
                        type = BankAccountNumberType.DEPOSIT,
                        rawValue = rawAcc,
                        formattedValue = rawAcc,
                        bankInfo = bank
                    )
                )
            }
        }

        return result
    }
}
