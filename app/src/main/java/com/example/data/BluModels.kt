package com.example.data

import androidx.compose.runtime.Immutable
import java.util.concurrent.atomic.AtomicLong

enum class CurrencyUnit(val label: String, val divisor: Long) {
    TOMAN("تومان", 10L),
    RIAL("ریال", 1L)
}

enum class FlowFilter(val label: String) {
    ALL("واریز و برداشت"),
    DEPOSIT("فقط واریزی‌ها (+)"),
    WITHDRAW("فقط برداشت‌ها (-)")
}

enum class SortOrder(val label: String) {
    DATE_DESC("جدیدترین به قدیمی‌ترین"),
    DATE_ASC("قدیمی‌ترین به جدیدترین"),
    AMOUNT_DESC("بیشترین مبلغ"),
    AMOUNT_ASC("کمترین مبلغ")
}

enum class QuickRange(val key: String, val label: String) {
    ALL("all", "کل دوره"),
    TODAY("today", "آخرین روز"),
    DAYS_3("3days", "۳ روز اخیر"),
    DAYS_7("7days", "۷ روز اخیر"),
    DAYS_15("15days", "۱۵ روز اخیر"),
    DAYS_30("30days", "۳۰ روز اخیر"),
    CUSTOM("custom", "دلخواه")
}

enum class MainChartMode(val label: String) {
    BAR("میله‌ای"),
    LINE("روند موجودی")
}

enum class PieChartMode(val label: String) {
    WITHDRAW("برداشت"),
    DEPOSIT("واریز")
}

@Immutable
data class BluAccountMeta(
    val owner: String = "حساب بلوبانک",
    val branch: String = "—",
    val openDate: String = "—",
    val sheba: String = "—",
    val period: String = "—",
    val initialBalance: Long = 0L,
    val finalBalance: Long = 0L,
    val avgBalance: Long = 0L,
    val isEmpty: Boolean = true,
    val fileName: String = ""
) {
    val avatarInitials: String
        get() {
            if (isEmpty) return "ب‌ل"
            val parts = owner.split(" ").filter { it.isNotBlank() }
            return if (parts.size >= 2) {
                "${parts[0].first()}‌${parts[1].first()}"
            } else {
                owner.take(2).ifBlank { "ب‌ل" }
            }
        }
}

@Immutable
data class RawTransaction(
    val id: Int,
    val date: String,
    val doc: String,
    val desc: String,
    val type: String,
    val deposit: Long,
    val withdraw: Long,
    val balance: Long
)

@Immutable
data class EnrichedTransaction(
    val id: Int,
    val date: String,
    val dateOnly: String,
    val timeOnly: String,
    val hour: Int,
    val doc: String,
    val desc: String,
    val type: String,
    val deposit: Long,
    val withdraw: Long,
    val balance: Long,
    val entity: String,
    val rawPersonName: String,
    val isPerson: Boolean,
    val isSelfTransfer: Boolean,
    val accountId: String,
    val personKey: String,
    val canonicalName: String,
    val searchIndex: String,
    val extractedAccounts: List<ExtractedBankAccount> = emptyList(),
    val primaryBankInfo: IranianBankInfo? = null
)

@Immutable
data class CounterpartySummary(
    val key: String,
    val displayName: String,
    val searchTerm: String,
    val total: Long,
    val count: Int,
    val accountsCount: Int,
    val isSelf: Boolean,
    val knownAccounts: List<ExtractedBankAccount> = emptyList()
)

@Immutable
data class DailyFlowPoint(
    val dateOnly: String,
    val shortLabel: String,
    val deposit: Long,
    val withdraw: Long,
    val endBalance: Long
)

@Immutable
data class CategorySlice(
    val typeName: String,
    val amount: Long,
    val percentage: Int
)

@Immutable
data class KpiSummary(
    val totalDeposit: Long = 0L,
    val totalWithdraw: Long = 0L,
    val netBalance: Long = 0L,
    val depositCount: Int = 0,
    val withdrawCount: Int = 0,
    val totalCount: Int = 0,
    val maxDeposit: Long = 0L,
    val maxWithdraw: Long = 0L,
    val totalFees: Long = 0L,
    val avgBalance: Long = 0L,
    val peakBalance: Long = 0L,
    val minBalance: Long = 0L
)

@Immutable
private val chatIdGenerator = AtomicLong(System.nanoTime())

fun nextChatId(): Long = chatIdGenerator.getAndIncrement()

data class ChatMessage(
    val id: Long = nextChatId(),
    val role: ChatRole,
    val text: String,
    val isError: Boolean = false
)

enum class ChatRole {
    USER, MODEL, SYSTEM
}
