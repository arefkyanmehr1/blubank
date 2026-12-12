package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.InvalidatingPagingSourceFactory
import androidx.paging.cachedIn
import com.example.data.*
import com.example.ui.theme.BluFontChoice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val Context.bluDataStore by preferencesDataStore(name = "blubank_agent_prefs")

enum class BluAppTab(val label: String, val navLabel: String) {
    HOME("حساب بلوبانک", "پیشخوان"),
    TRANSACTIONS("تراکنش‌ها", "تراکنش‌ها"),
    ANALYTICS("تحلیل و نمودار", "تحلیل"),
    AI_AGENT("بلو ایجنت", "بلو ایجنت"),
    PEOPLE_SETTINGS("افراد و تنظیمات", "افراد")
}

@Immutable
data class BluUiState(
    val currentTab: BluAppTab = BluAppTab.HOME,
    val isDarkTheme: Boolean = false,
    val fontChoice: BluFontChoice = BluFontChoice.IRANYEKAN_X,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val meta: BluAccountMeta = BluAccountMeta(),
    val allTransactions: List<EnrichedTransaction> = emptyList(),
    val filteredTransactions: List<EnrichedTransaction> = emptyList(),
    val allFilteredSelected: Boolean = false,
    val availableTypes: List<String> = emptyList(),

    // Filters
    val quickRange: QuickRange = QuickRange.ALL,
    val selectedStartDate: String = "",
    val selectedEndDate: String = "",
    val selectedType: String = "ALL",
    val selectedFlow: FlowFilter = FlowFilter.ALL,
    val searchQuery: String = "",
    val hideFees: Boolean = false,
    val minAmountInput: String = "",
    val sortOrder: SortOrder = SortOrder.DATE_DESC,

    // Pagination & Selection
    val currentPage: Int = 1,
    val pageSize: Int = 25,
    val selectedTxIds: Set<Int> = emptySet(),

    // Analytics & Charts
    val kpiSummary: KpiSummary = KpiSummary(),
    val mainChartMode: MainChartMode = MainChartMode.BAR,
    val pieChartMode: PieChartMode = PieChartMode.WITHDRAW,
    val dailyFlowPoints: List<DailyFlowPoint> = emptyList(),
    val categorySlices: List<CategorySlice> = emptyList(),
    val hourlyCounts: List<Int> = List(24) { 0 },
    val peakHourText: String = "—",
    val busierDayText: String = "—",
    val topRecipients: List<CounterpartySummary> = emptyList(),
    val topSenders: List<CounterpartySummary> = emptyList(),
    val allRecipients: List<CounterpartySummary> = emptyList(),
    val allSenders: List<CounterpartySummary> = emptyList(),
    val searchedQueryAccounts: List<ExtractedBankAccount> = emptyList(),

    // File Status
    val isFileLoading: Boolean = false,
    val statusNotice: String? = null,
    val toastMessage: String? = null,

    // AI Agent & User API Key
    val geminiApiKey: String = "",
    val isAiLoading: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            role = ChatRole.MODEL,
            text = "سلام! من **بلو ایجنت** هستم. کل تراکنش‌های بازه انتخابی شما (حتی اگر یک سال کامل باشد) را بررسی می‌کنم. هر سوالی درباره خریدها، انتقال‌ها یا افراد دارید بپرسید.\n* نکته: برای اتصال به جمنای در ایران، **فیلترشکن (VPN)** را روشن کرده و کلید API شخصی خود را از دکمه تنظیمات API وارد کنید."
        )
    ),

    // Modals
    val showApiSettingsModal: Boolean = false,
    val activeSingleReceiptTx: EnrichedTransaction? = null,
    val batchReceiptsList: List<EnrichedTransaction>? = null,
    val batchModalTitle: String = "",
    val batchModalSubtitle: String = "",
    val activeCalendarPicker: CalendarPickerTarget? = null
) {
    val hasValidApiKey: Boolean
        get() = geminiApiKey.trim().length >= 16
}

@Immutable
data class BluThemeState(
    val isDarkTheme: Boolean,
    val fontChoice: BluFontChoice
)

enum class CalendarPickerTarget {
    START, END
}

class BluDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val apiKeyPref = stringPreferencesKey("blubank_gemini_api_key")
    private val darkThemePref = booleanPreferencesKey("blubank_dark_theme")
    private val currencyUnitPref = stringPreferencesKey("blubank_currency_unit")
    private val fontChoicePref = stringPreferencesKey("blubank_font_choice")

    private val _uiState = MutableStateFlow(
        BluUiState(isFileLoading = BluStatementLocalStore.hasSavedStatement(application))
    )
    val uiState: StateFlow<BluUiState> = _uiState.asStateFlow()

    private val _listSnapshot = MutableStateFlow<List<EnrichedTransaction>>(emptyList())

    /**
     * A single PagingSource is reused and invalidated when filters change,
     * instead of building a brand-new Pager on every keystroke.
     */
    private val pagingSourceFactory = InvalidatingPagingSourceFactory {
        BluTransactionPagingSource { _listSnapshot.value }
    }

    val pagedTransactions: Flow<PagingData<EnrichedTransaction>> = Pager(
        config = PagingConfig(
            pageSize = 25,
            prefetchDistance = 60,
            enablePlaceholders = false,
            initialLoadSize = 60,
            maxSize = 300
        ),
        pagingSourceFactory = pagingSourceFactory
    ).flow.cachedIn(viewModelScope)

    private fun publishList(sorted: List<EnrichedTransaction>) {
        _listSnapshot.value = sorted
        pagingSourceFactory.invalidate()
    }

    val themeState: StateFlow<BluThemeState> = _uiState
        .map { BluThemeState(it.isDarkTheme, it.fontChoice) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BluThemeState(false, BluFontChoice.IRANYEKAN_X)
        )

    private val aiHistoryLock = Any()
    private val aiConversationHistory = mutableListOf<Pair<String, String>>()
    private var recalculateJob: Job? = null
    private var analyticsJob: Job? = null
    private var statementJob: Job? = null
    private var aiCooldownUntilMs = 0L

    init {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val prefs = appContext.bluDataStore.data.first()
            val savedKey = prefs[apiKeyPref].orEmpty()
            val savedDark = prefs[darkThemePref] ?: false
            val savedUnit = if (prefs[currencyUnitPref] == CurrencyUnit.RIAL.name) {
                CurrencyUnit.RIAL
            } else {
                CurrencyUnit.TOMAN
            }
            val savedFont = if (prefs[fontChoicePref] == BluFontChoice.VAZIRMATN.name) {
                BluFontChoice.VAZIRMATN
            } else {
                BluFontChoice.IRANYEKAN_X
            }
            _uiState.update {
                it.copy(
                    geminiApiKey = savedKey,
                    isDarkTheme = savedDark,
                    currencyUnit = savedUnit,
                    fontChoice = savedFont
                )
            }
        }

        statementJob = viewModelScope.launch {
            val hasSavedStatement = withContext(Dispatchers.IO) {
                BluStatementLocalStore.hasSavedStatement(appContext)
            }
            if (hasSavedStatement) {
                _uiState.update { it.copy(isFileLoading = true) }
                val restored = withContext(Dispatchers.IO) {
                    BluStatementLocalStore.load(appContext)
                }
                if (restored != null) {
                    applyParsedStatement(restored, persistToDisk = false)
                } else {
                    _uiState.update { it.copy(isFileLoading = false) }
                }
            } else {
                _uiState.update { it.copy(isFileLoading = false) }
            }
        }
    }

    fun selectTab(tab: BluAppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setFontChoice(font: BluFontChoice) {
        if (_uiState.value.fontChoice == font) return
        _uiState.update {
            it.copy(
                fontChoice = font,
                toastMessage = "فونت به «${font.title}» تغییر کرد"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().bluDataStore.edit { prefs ->
                prefs[fontChoicePref] = font.name
            }
        }
    }

    fun toggleFontChoice() {
        val next = if (_uiState.value.fontChoice == BluFontChoice.IRANYEKAN_X) {
            BluFontChoice.VAZIRMATN
        } else {
            BluFontChoice.IRANYEKAN_X
        }
        setFontChoice(next)
    }

    fun toggleDarkTheme() {
        val nextDark = !_uiState.value.isDarkTheme
        _uiState.update { it.copy(isDarkTheme = nextDark) }
        viewModelScope.launch {
            getApplication<Application>().bluDataStore.edit { prefs ->
                prefs[darkThemePref] = nextDark
            }
        }
    }

    fun setCurrencyUnit(unit: CurrencyUnit) {
        if (_uiState.value.currencyUnit == unit) return
        val needsRecalc = _uiState.value.minAmountInput.isNotEmpty()
        _uiState.update { it.copy(currencyUnit = unit) }
        viewModelScope.launch {
            getApplication<Application>().bluDataStore.edit { prefs ->
                prefs[currencyUnitPref] = unit.name
            }
        }
        if (needsRecalc) {
            recalculateFilteredAndAnalytics(resetPage = false)
        }
    }

    fun showToastMessage(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearToastMessage() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun openApiSettingsModal() {
        _uiState.update { it.copy(showApiSettingsModal = true) }
    }

    fun closeApiSettingsModal() {
        _uiState.update { it.copy(showApiSettingsModal = false) }
    }

    fun saveGeminiApiKey(newKey: String) {
        val trimmed = newKey.trim()
        _uiState.update {
            it.copy(
                geminiApiKey = trimmed,
                showApiSettingsModal = false,
                toastMessage = if (trimmed.isNotEmpty()) "کلید API جمنای با موفقیت ذخیره شد" else "کلید API خالی است"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().bluDataStore.edit { prefs ->
                prefs[apiKeyPref] = trimmed
            }
        }
        addSystemChatNotice(
            if (trimmed.isNotEmpty()) {
                "کلید API جمنای ذخیره شد. اکنون می‌توانید سوالات مالی خود را بپرسید."
            } else {
                "کلید API خالی است."
            }
        )
    }

    fun removeGeminiApiKey() {
        _uiState.update {
            it.copy(
                geminiApiKey = "",
                showApiSettingsModal = false,
                toastMessage = "کلید API جمنای حذف شد"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().bluDataStore.edit { prefs ->
                prefs.remove(apiKeyPref)
            }
        }
        addSystemChatNotice("کلید API جمنای از حافظه دستگاه حذف شد.")
    }

    fun loadExcelFromUri(uri: Uri) {
        statementJob?.cancel()
        statementJob = viewModelScope.launch {
            _uiState.update { it.copy(isFileLoading = true, statusNotice = null) }
            val context = getApplication<Application>()
            val displayName = resolveFileName(context, uri)
            val parseResult = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BluExcelParser.parseFile(stream, displayName)
                    } ?: throw IllegalArgumentException("امکان باز کردن فایل انتخاب شده وجود ندارد.")
                }
            }

            parseResult.onSuccess { statement ->
                applyParsedStatement(statement)
                _uiState.update {
                    it.copy(
                        toastMessage = "فایل «${statement.meta.fileName}» با ${PersianTextUtils.toPersianDigits(statement.transactions.size)} تراکنش بارگذاری و ذخیره شد"
                    )
                }
                addSystemChatNotice(
                    "فایل «${statement.meta.fileName}» با موفقیت پردازش و در حافظه ذخیره شد! تعداد کل ${PersianTextUtils.toPersianDigits(statement.transactions.size)} تراکنش خوانده شد."
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isFileLoading = false,
                        statusNotice = err.message ?: "خطا در پردازش فایل اکسل",
                        toastMessage = "خطا: ${err.message}"
                    )
                }
                addSystemChatNotice("خطا در خواندن فایل اکسل: ${err.message}")
            }
        }
    }

    fun loadSampleDataset() {
        statementJob?.cancel()
        statementJob = viewModelScope.launch {
            _uiState.update { it.copy(isFileLoading = true, statusNotice = null) }
            val sample = withContext(Dispatchers.Default) {
                SampleBluStatementGenerator.createSampleStatement()
            }
            applyParsedStatement(sample)
            _uiState.update {
                it.copy(
                    toastMessage = "نمونه صورت‌حساب بلوبانک با ${PersianTextUtils.toPersianDigits(sample.transactions.size)} تراکنش بارگذاری و ذخیره شد"
                )
            }
            addSystemChatNotice(
                "نمونه صورت‌حساب بلوبانک با ${PersianTextUtils.toPersianDigits(sample.transactions.size)} تراکنش بارگذاری و در حافظه ذخیره شد. می‌توانید صفحات مختلف، نمودارها، چاپ/عکس رسید و دستیار هوش مصنوعی را آزمایش کنید."
            )
        }
    }

    private suspend fun applyParsedStatement(
        statement: BluExcelParser.ParsedStatement,
        persistToDisk: Boolean = true
    ) {
        if (persistToDisk) {
            val appContext = getApplication<Application>()
            withContext(Dispatchers.IO) {
                runCatching {
                    BluStatementLocalStore.save(appContext, statement)
                }
            }
        }

        val (enriched, startDate, endDate, types) = withContext(Dispatchers.Default) {
            val list = PersianTextUtils.enrichTransactions(
                rawList = statement.transactions,
                ownerName = statement.meta.owner
            )
            val sortedDates = list.map { it.dateOnly }.filter { it.isNotEmpty() }.sorted()
            val s = sortedDates.firstOrNull().orEmpty()
            val e = sortedDates.lastOrNull().orEmpty()
            val t = list.map { it.type }.distinct().sorted()
            Quadruple(list, s, e, t)
        }

        synchronized(aiHistoryLock) { aiConversationHistory.clear() }

        _uiState.update {
            it.copy(
                meta = statement.meta,
                allTransactions = enriched,
                availableTypes = types,
                quickRange = QuickRange.ALL,
                selectedStartDate = startDate,
                selectedEndDate = endDate,
                selectedType = "ALL",
                selectedFlow = FlowFilter.ALL,
                searchQuery = "",
                hideFees = false,
                minAmountInput = "",
                sortOrder = SortOrder.DATE_DESC,
                selectedTxIds = emptySet(),
                currentPage = 1,
                isFileLoading = false,
                statusNotice = null
            )
        }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    fun clearLoadedExcel() {
        statementJob?.cancel()
        recalculateJob?.cancel()
        synchronized(aiHistoryLock) { aiConversationHistory.clear() }
        val appContext = getApplication<Application>()
        statementJob = viewModelScope.launch(Dispatchers.IO) {
            BluStatementLocalStore.clear(appContext)
        }
        _listSnapshot.value = emptyList()
        _uiState.update {
            it.copy(
                meta = BluAccountMeta(),
                allTransactions = emptyList(),
                filteredTransactions = emptyList(),
                availableTypes = emptyList(),
                quickRange = QuickRange.ALL,
                selectedStartDate = "",
                selectedEndDate = "",
                selectedType = "ALL",
                selectedFlow = FlowFilter.ALL,
                searchQuery = "",
                hideFees = false,
                minAmountInput = "",
                sortOrder = SortOrder.DATE_DESC,
                selectedTxIds = emptySet(),
                currentPage = 1,
                isFileLoading = false,
                statusNotice = null,
                kpiSummary = KpiSummary(),
                dailyFlowPoints = emptyList(),
                categorySlices = emptyList(),
                hourlyCounts = List(24) { 0 },
                peakHourText = "—",
                busierDayText = "—",
                topRecipients = emptyList(),
                topSenders = emptyList(),
                allRecipients = emptyList(),
                allSenders = emptyList(),
                searchedQueryAccounts = emptyList(),
                toastMessage = "فایل اکسل و داده‌های آن از حافظه پاک شد"
            )
        }
        addSystemChatNotice("فایل اکسل و داده‌های آن از حافظه پاک شد. اکنون می‌توانید فایل جدیدی بارگذاری کنید.")
    }

    fun exportFilteredExcelToUri(uri: Uri) {
        val list = _uiState.value.filteredTransactions
        if (list.isEmpty()) return
        viewModelScope.launch {
            val context = getApplication<Application>()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        BluExcelParser.writeFilteredXlsx(out, list)
                    }
                }
            }
            result.onSuccess {
                _uiState.update { it.copy(toastMessage = "فایل اکسل فیلترشده ذخیره شد") }
                addSystemChatNotice("فایل اکسل فیلترشده با موفقیت در حافظه ذخیره شد.")
            }.onFailure { e ->
                _uiState.update { it.copy(toastMessage = "خطا در ذخیره خروجی اکسل") }
                addSystemChatNotice("خطا در ذخیره خروجی اکسل: ${e.message}")
            }
        }
    }

    fun saveSingleReceiptAsImage(tx: EnrichedTransaction) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val s = _uiState.value
            val result = withContext(Dispatchers.Default) {
                val bmp = ReceiptImageExporter.renderSingleReceiptBitmap(
                    context = context,
                    tx = tx,
                    ownerName = s.meta.owner,
                    unit = s.currencyUnit
                )
                ReceiptImageExporter.saveBitmapToGallery(context, bmp, "BluReceipt_${tx.doc}")
            }
            result.onSuccess { msg ->
                showToastMessage(msg)
            }.onFailure { err ->
                showToastMessage("خطا در ذخیره عکس رسید: ${err.message}")
            }
        }
    }

    fun shareSingleReceiptAsImage(tx: EnrichedTransaction) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val s = _uiState.value
            val bmp = withContext(Dispatchers.Default) {
                ReceiptImageExporter.renderSingleReceiptBitmap(
                    context = context,
                    tx = tx,
                    ownerName = s.meta.owner,
                    unit = s.currencyUnit
                )
            }
            ReceiptImageExporter.shareBitmapImage(
                context = context,
                bitmap = bmp,
                title = "رسید تراکنش بلوبانک - ${tx.entity}"
            )
        }
    }

    fun saveBatchReceiptsAsImage(transactions: List<EnrichedTransaction>) {
        if (transactions.isEmpty()) return
        viewModelScope.launch {
            val context = getApplication<Application>()
            val s = _uiState.value
            val result = withContext(Dispatchers.Default) {
                val bmp = ReceiptImageExporter.renderBatchReceiptsBitmap(
                    context = context,
                    title = s.batchModalTitle,
                    subtitle = s.batchModalSubtitle,
                    meta = s.meta,
                    transactions = transactions,
                    unit = s.currencyUnit
                )
                ReceiptImageExporter.saveBitmapToGallery(context, bmp, "BluBatchReceipts")
            }
            result.onSuccess { msg ->
                showToastMessage(msg)
            }.onFailure { err ->
                showToastMessage("خطا در ذخیره تصویر دسته‌جمعی: ${err.message}")
            }
        }
    }

    fun shareBatchReceiptsAsImage(transactions: List<EnrichedTransaction>) {
        if (transactions.isEmpty()) return
        viewModelScope.launch {
            val context = getApplication<Application>()
            val s = _uiState.value
            val bmp = withContext(Dispatchers.Default) {
                ReceiptImageExporter.renderBatchReceiptsBitmap(
                    context = context,
                    title = s.batchModalTitle,
                    subtitle = s.batchModalSubtitle,
                    meta = s.meta,
                    transactions = transactions,
                    unit = s.currencyUnit
                )
            }
            ReceiptImageExporter.shareBitmapImage(
                context = context,
                bitmap = bmp,
                title = s.batchModalTitle
            )
        }
    }

    fun setQuickRange(range: QuickRange) {
        val uniqueDates = _uiState.value.allTransactions.map { it.dateOnly }.filter { it.isNotEmpty() }.distinct().sorted()
        if (uniqueDates.isEmpty()) {
            _uiState.update { it.copy(quickRange = range) }
            return
        }
        val minDate = uniqueDates.first()
        val maxDate = uniqueDates.last()

        val newStart = when (range) {
            QuickRange.ALL -> minDate
            QuickRange.TODAY -> maxDate
            QuickRange.DAYS_3 -> JalaliCalendarUtils.subtractJalaliDays(maxDate, 2).coerceAtLeast(minDate)
            QuickRange.DAYS_7 -> JalaliCalendarUtils.subtractJalaliDays(maxDate, 6).coerceAtLeast(minDate)
            QuickRange.DAYS_15 -> JalaliCalendarUtils.subtractJalaliDays(maxDate, 14).coerceAtLeast(minDate)
            QuickRange.DAYS_30 -> JalaliCalendarUtils.subtractJalaliDays(maxDate, 29).coerceAtLeast(minDate)
            QuickRange.CUSTOM -> _uiState.value.selectedStartDate.ifEmpty { minDate }
        }

        _uiState.update {
            it.copy(
                quickRange = range,
                selectedStartDate = newStart,
                selectedEndDate = maxDate
            )
        }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun openCalendarPicker(target: CalendarPickerTarget) {
        _uiState.update { it.copy(activeCalendarPicker = target) }
    }

    fun closeCalendarPicker() {
        _uiState.update { it.copy(activeCalendarPicker = null) }
    }

    fun selectCalendarDate(target: CalendarPickerTarget, dateStr: String) {
        _uiState.update { state ->
            var s = state.selectedStartDate
            var e = state.selectedEndDate
            if (target == CalendarPickerTarget.START) {
                s = dateStr
                if (e.isNotEmpty() && s > e) e = dateStr
            } else {
                e = dateStr
                if (s.isNotEmpty() && e < s) s = dateStr
            }
            state.copy(
                selectedStartDate = s,
                selectedEndDate = e,
                quickRange = QuickRange.CUSTOM,
                activeCalendarPicker = null
            )
        }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun setTypeFilter(type: String) {
        _uiState.update { it.copy(selectedType = type) }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun setFlowFilter(flow: FlowFilter) {
        _uiState.update { it.copy(selectedFlow = flow) }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        // Typing only refreshes the visible window. Charts and counterparties
        // are recomputed once the user stops typing.
        recalculateFilteredAndAnalytics(resetPage = true, debounceMs = 300L, lightweight = true)
        analyticsJob?.cancel()
        analyticsJob = viewModelScope.launch(Dispatchers.Default) {
            delay(900L)
            recalculateFilteredAndAnalytics(resetPage = false, lightweight = false)
        }
    }

    fun inspectPersonTransactions(personName: String) {
        _uiState.update {
            it.copy(
                searchQuery = personName,
                currentTab = BluAppTab.TRANSACTIONS
            )
        }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun setHideFees(hide: Boolean) {
        _uiState.update { it.copy(hideFees = hide) }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun setMinAmountInput(input: String) {
        val clean = PersianTextUtils.toEnglishDigits(input).filter { it.isDigit() }.take(12)
        _uiState.update { it.copy(minAmountInput = clean) }
        recalculateFilteredAndAnalytics(resetPage = true, debounceMs = 300L)
    }

    fun setSortOrder(order: SortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
        // Sorting does not change KPIs, charts or counterparties, so only
        // re-sort the already filtered list and feed the pager.
        viewModelScope.launch(Dispatchers.Default) {
            val current = _uiState.value.filteredTransactions
            val sorted = when (order) {
                SortOrder.DATE_DESC -> current.sortedWith(compareByDescending<EnrichedTransaction> { it.date }.thenBy { it.id })
                SortOrder.DATE_ASC -> current.sortedWith(compareBy<EnrichedTransaction> { it.date }.thenByDescending { it.id })
                SortOrder.AMOUNT_DESC -> current.sortedByDescending { max(it.deposit, it.withdraw) }
                SortOrder.AMOUNT_ASC -> current.sortedBy { max(it.deposit, it.withdraw) }
            }
            _listSnapshot.value = sorted
            _uiState.update { it.copy(filteredTransactions = sorted, currentPage = 1) }
        }
    }

    fun resetAllFilters() {
        val uniqueDates = _uiState.value.allTransactions.map { it.dateOnly }.filter { it.isNotEmpty() }.distinct().sorted()
        val minDate = uniqueDates.firstOrNull().orEmpty()
        val maxDate = uniqueDates.lastOrNull().orEmpty()
        _uiState.update {
            it.copy(
                quickRange = QuickRange.ALL,
                selectedStartDate = minDate,
                selectedEndDate = maxDate,
                selectedType = "ALL",
                selectedFlow = FlowFilter.ALL,
                searchQuery = "",
                hideFees = false,
                minAmountInput = "",
                sortOrder = SortOrder.DATE_DESC
            )
        }
        recalculateFilteredAndAnalytics(resetPage = true)
    }

    fun setMainChartMode(mode: MainChartMode) {
        _uiState.update { it.copy(mainChartMode = mode) }
    }

    fun setPieChartMode(mode: PieChartMode) {
        _uiState.update { it.copy(pieChartMode = mode) }
        recalculateFilteredAndAnalytics(resetPage = false)
    }

    fun goToPage(page: Int) {
        val total = _uiState.value.filteredTransactions.size
        val maxPages = max(1, (total + _uiState.value.pageSize - 1) / _uiState.value.pageSize)
        val coerced = page.coerceIn(1, maxPages)
        _uiState.update { it.copy(currentPage = coerced) }
    }

    fun toggleTxSelection(txId: Int) {
        _uiState.update { state ->
            val next = state.selectedTxIds.toMutableSet()
            if (next.contains(txId)) next.remove(txId) else next.add(txId)
            state.copy(
                selectedTxIds = next,
                allFilteredSelected = state.filteredTransactions.isNotEmpty() &&
                    state.filteredTransactions.all { it.id in next }
            )
        }
    }

    fun toggleSelectAllFiltered() {
        _uiState.update { state ->
            val filteredIds = state.filteredTransactions.map { it.id }
            val allSelected = filteredIds.isNotEmpty() && filteredIds.all { state.selectedTxIds.contains(it) }
            val next = state.selectedTxIds.toMutableSet()
            if (allSelected) {
                next.removeAll(filteredIds.toSet())
            } else {
                next.addAll(filteredIds)
            }
            state.copy(
                selectedTxIds = next,
                allFilteredSelected = state.filteredTransactions.isNotEmpty() && next.containsAll(filteredIds)
            )
        }
    }

    fun openSingleReceiptModal(tx: EnrichedTransaction) {
        _uiState.update { it.copy(activeSingleReceiptTx = tx) }
    }

    fun closeSingleReceiptModal() {
        _uiState.update { it.copy(activeSingleReceiptTx = null) }
    }

    fun openBatchReceiptsModal(useAllFiltered: Boolean) {
        val state = _uiState.value
        val targetList = if (!useAllFiltered && state.selectedTxIds.isNotEmpty()) {
            state.allTransactions.filter { state.selectedTxIds.contains(it.id) }
        } else {
            state.filteredTransactions
        }
        if (targetList.isEmpty()) return

        val searchLabel = state.searchQuery.trim()
        val title = if (searchLabel.isNotEmpty()) {
            "رسیدهای تراکنش مربوط به «$searchLabel» (${PersianTextUtils.toPersianDigits(targetList.size)} رسید)"
        } else {
            "رسیدهای تراکنش بلوبانک (${PersianTextUtils.toPersianDigits(targetList.size)} رسید)"
        }
        val subtitle = "بازه زمانی: ${PersianTextUtils.toPersianDigits(state.selectedStartDate)} تا ${PersianTextUtils.toPersianDigits(state.selectedEndDate)} • صاحب حساب: ${state.meta.owner}"

        _uiState.update {
            it.copy(
                batchReceiptsList = targetList,
                batchModalTitle = title,
                batchModalSubtitle = subtitle
            )
        }
    }

    fun openPersonBatchReceiptsDirectly(personSearchTerm: String) {
        val state = _uiState.value
        val normSearch = PersianTextUtils.normalizePersianText(personSearchTerm, removeZwnj = true)
            .lowercase(Locale.ROOT)
        val targetList = state.filteredTransactions.filter { tx ->
            tx.searchIndex.contains(normSearch)
        }
        if (targetList.isEmpty()) return

        val title = "رسیدهای تراکنش مربوط به «$personSearchTerm» (${PersianTextUtils.toPersianDigits(targetList.size)} رسید)"
        val subtitle = "بازه زمانی: ${PersianTextUtils.toPersianDigits(state.selectedStartDate)} تا ${PersianTextUtils.toPersianDigits(state.selectedEndDate)} • صاحب حساب: ${state.meta.owner}"

        _uiState.update {
            it.copy(
                batchReceiptsList = targetList,
                batchModalTitle = title,
                batchModalSubtitle = subtitle
            )
        }
    }

    fun closeBatchReceiptsModal() {
        _uiState.update { it.copy(batchReceiptsList = null) }
    }

    fun clearAiChat() {
        synchronized(aiHistoryLock) { aiConversationHistory.clear() }
        _uiState.update {
            it.copy(
                chatMessages = listOf(
                    ChatMessage(
                        role = ChatRole.SYSTEM,
                        text = "تاریخچه گفتگو پاک شد. سوال جدید خود را بپرسید."
                    )
                )
            )
        }
    }

    private fun addSystemChatNotice(msg: String) {
        _uiState.update { state ->
            state.copy(
                chatMessages = (state.chatMessages + ChatMessage(
                    role = ChatRole.SYSTEM,
                    text = msg
                )).takeLast(60)
            )
        }
    }

    fun sendAiQuestion(questionText: String) {
        val q = questionText.trim()
        if (q.isEmpty()) return

        val nowMs = System.currentTimeMillis()
        if (nowMs < aiCooldownUntilMs) {
            val remaining = ((aiCooldownUntilMs - nowMs) / 1000L).coerceAtLeast(1)
            showToastMessage(
                "محدودیت درخواست جمنای فعال است. لطفاً ${PersianTextUtils.toPersianDigits(remaining)} ثانیه صبر کنید."
            )
            return
        }

        val currentState = _uiState.value
        if (currentState.geminiApiKey.trim().isEmpty()) {
            openApiSettingsModal()
            return
        }

        val userMsg = ChatMessage(role = ChatRole.USER, text = q)
        _uiState.update {
            it.copy(
                chatMessages = (it.chatMessages + userMsg).takeLast(60),
                isAiLoading = true
            )
        }

        synchronized(aiHistoryLock) {
            aiConversationHistory.add("user" to q)
            while (aiConversationHistory.size > 12) aiConversationHistory.removeAt(0)
        }

        viewModelScope.launch {
            val s = _uiState.value
            val systemContext = withContext(Dispatchers.Default) {
                GeminiRestClient.buildFullContextForGemini(
                    meta = s.meta,
                    filteredTransactions = s.filteredTransactions,
                    selectedStartDate = s.selectedStartDate,
                    selectedEndDate = s.selectedEndDate,
                    currencyUnit = s.currencyUnit
                )
            }

            val result = GeminiRestClient.sendChatRequest(
                apiKey = s.geminiApiKey,
                systemContext = systemContext,
                conversationHistory = aiConversationHistory.toList()
            )

            result.onSuccess { reply ->
                synchronized(aiHistoryLock) {
                    aiConversationHistory.add("model" to reply)
                    while (aiConversationHistory.size > 12) aiConversationHistory.removeAt(0)
                }
                _uiState.update { state ->
                    state.copy(
                        isAiLoading = false,
                        chatMessages = (state.chatMessages + ChatMessage(
                            role = ChatRole.MODEL,
                            text = reply
                        )).takeLast(60)
                    )
                }
            }.onFailure { err ->
                synchronized(aiHistoryLock) {
                    if (aiConversationHistory.isNotEmpty()) {
                        aiConversationHistory.removeAt(aiConversationHistory.lastIndex)
                    }
                }
                val msg = err.message.orEmpty()
                val isQuota = msg.contains("محدودیت تعداد درخواست", ignoreCase = true) ||
                    msg.contains("quota", ignoreCase = true) ||
                    msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true)
                if (isQuota) {
                    aiCooldownUntilMs = System.currentTimeMillis() + 60_000L
                }
                val friendly = if (isQuota) {
                    "محدودیت نرخ درخواست کلید جمنای پر شده است. حدود یک دقیقه صبر کنید یا کلید API دیگری از پروژه دیگری وارد کنید."
                } else {
                    "خطا: ${msg.ifBlank { "خطا در ارتباط با سرور جمنای" }}"
                }
                _uiState.update { state ->
                    state.copy(
                        isAiLoading = false,
                        chatMessages = (state.chatMessages + ChatMessage(
                            role = ChatRole.MODEL,
                            text = friendly,
                            isError = true
                        )).takeLast(60)
                    )
                }
            }
        }
    }

    fun runAutoAiSummary() {
        _uiState.update { it.copy(currentTab = BluAppTab.AI_AGENT) }
        sendAiQuestion(
            "لطفاً یک گزارش جامع، دقیق و تحلیلی از وضعیت مالی، مخارج، واریزها، مهم‌ترین طرف‌حساب‌ها و پیشنهاد مدیریت مالی من در کل این بازه زمانی ارائه بده."
        )
    }

    private fun recalculateFilteredAndAnalytics(
        resetPage: Boolean,
        debounceMs: Long = 0L,
        lightweight: Boolean = false
    ) {
        recalculateJob?.cancel()
        recalculateJob = viewModelScope.launch(Dispatchers.Default) {
            if (debounceMs > 0L) {
                delay(debounceMs)
            }
            val snapshot = _uiState.value
            val searchNorm = PersianTextUtils.normalizePersianText(snapshot.searchQuery.trim(), removeZwnj = true)
                .lowercase(Locale.ROOT)
            val minAmountVal = snapshot.minAmountInput.toLongOrNull() ?: 0L
            val minRial = if (snapshot.currencyUnit == CurrencyUnit.TOMAN) minAmountVal * 10L else minAmountVal

            val filtered = snapshot.allTransactions.filter { tx ->
                if (snapshot.selectedStartDate.isNotEmpty() && tx.dateOnly < snapshot.selectedStartDate) return@filter false
                if (snapshot.selectedEndDate.isNotEmpty() && tx.dateOnly > snapshot.selectedEndDate) return@filter false
                if (snapshot.selectedType != "ALL" && tx.type != snapshot.selectedType) return@filter false
                if (snapshot.selectedFlow == FlowFilter.DEPOSIT && tx.deposit <= 0L) return@filter false
                if (snapshot.selectedFlow == FlowFilter.WITHDRAW && tx.withdraw <= 0L) return@filter false
                if (snapshot.hideFees && tx.type == "کارمزد") return@filter false

                val txAmount = max(tx.deposit, tx.withdraw)
                if (minRial > 0L && txAmount < minRial) return@filter false

                if (searchNorm.isNotEmpty() && !tx.searchIndex.contains(searchNorm)) return@filter false
                true
            }

            val sorted = when (snapshot.sortOrder) {
                SortOrder.DATE_DESC -> filtered.sortedWith(compareByDescending<EnrichedTransaction> { it.date }.thenBy { it.id })
                SortOrder.DATE_ASC -> filtered.sortedWith(compareBy<EnrichedTransaction> { it.date }.thenByDescending { it.id })
                SortOrder.AMOUNT_DESC -> filtered.sortedByDescending { max(it.deposit, it.withdraw) }
                SortOrder.AMOUNT_ASC -> filtered.sortedBy { max(it.deposit, it.withdraw) }
            }

            var totalDep = 0L
            var totalWit = 0L
            var depCount = 0
            var witCount = 0
            var maxDep = 0L
            var maxWit = 0L
            var totalFees = 0L
            var sumBal = 0.0
            var peakBal = Long.MIN_VALUE
            var minBal = Long.MAX_VALUE

            sorted.forEach { tx ->
                if (tx.deposit > 0) {
                    totalDep += tx.deposit
                    depCount++
                    if (tx.deposit > maxDep) maxDep = tx.deposit
                }
                if (tx.withdraw > 0) {
                    totalWit += tx.withdraw
                    witCount++
                    if (tx.withdraw > maxWit) maxWit = tx.withdraw
                }
                if (tx.type == "کارمزد") totalFees += tx.withdraw
                sumBal += tx.balance.toDouble()
                if (tx.balance > peakBal) peakBal = tx.balance
                if (tx.balance < minBal) minBal = tx.balance
            }

            val kpi = KpiSummary(
                totalDeposit = totalDep,
                totalWithdraw = totalWit,
                netBalance = totalDep - totalWit,
                depositCount = depCount,
                withdrawCount = witCount,
                totalCount = sorted.size,
                maxDeposit = maxDep,
                maxWithdraw = maxWit,
                totalFees = totalFees,
                avgBalance = if (sorted.isNotEmpty()) (sumBal / sorted.size).roundToLong() else 0L,
                peakBalance = if (sorted.isNotEmpty()) peakBal else 0L,
                minBalance = if (sorted.isNotEmpty()) minBal else 0L
            )

            val maxPagesForLight = max(1, (sorted.size + snapshot.pageSize - 1) / snapshot.pageSize)
            val nextPageForLight = if (resetPage) 1 else snapshot.currentPage.coerceIn(1, maxPagesForLight)

            if (lightweight) {
                publishList(sorted)
                _uiState.update { state ->
                    state.copy(
                        filteredTransactions = sorted,
                        allFilteredSelected = sorted.isNotEmpty() && sorted.all { it.id in state.selectedTxIds },
                        kpiSummary = kpi,
                        currentPage = nextPageForLight
                    )
                }
                return@launch
            }

            data class MutableDay(var dep: Long = 0L, var wit: Long = 0L, var endBal: Long = 0L)
            val dailyMap = linkedMapOf<String, MutableDay>()
            sorted.asReversed().forEach { tx ->
                if (tx.dateOnly.isNotEmpty()) {
                    val d = dailyMap.getOrPut(tx.dateOnly) { MutableDay(endBal = tx.balance) }
                    d.dep += tx.deposit
                    d.wit += tx.withdraw
                    d.endBal = tx.balance
                }
            }
            val dailyPoints = dailyMap.entries.sortedBy { it.key }.map { (dateStr, d) ->
                DailyFlowPoint(
                    dateOnly = dateStr,
                    shortLabel = PersianTextUtils.toPersianDigits(if (dateStr.length >= 5) dateStr.drop(5) else dateStr),
                    deposit = d.dep,
                    withdraw = d.wit,
                    endBalance = d.endBal
                )
            }

            val catMap = mutableMapOf<String, Long>()
            sorted.forEach { tx ->
                val v = if (snapshot.pieChartMode == PieChartMode.WITHDRAW) tx.withdraw else tx.deposit
                if (v > 0L) {
                    catMap[tx.type] = (catMap[tx.type] ?: 0L) + v
                }
            }
            val totalCat = catMap.values.sum()
            val categorySlices = catMap.entries.sortedByDescending { it.value }.map { (tName, amt) ->
                val pct = if (totalCat > 0L) ((amt.toDouble() / totalCat.toDouble()) * 100.0).roundToInt() else 0
                CategorySlice(typeName = tName, amount = amt, percentage = pct)
            }

            val hourly = IntArray(24)
            sorted.forEach { tx ->
                if (tx.hour in 0..23) hourly[tx.hour]++
            }
            val maxHourCount = hourly.maxOrNull() ?: 0
            val peakHourIdx = if (maxHourCount > 0) hourly.indexOfFirst { it == maxHourCount } else -1
            val peakHourText = if (peakHourIdx >= 0 && sorted.isNotEmpty()) {
                "ساعت ${PersianTextUtils.toPersianDigits(peakHourIdx)} تا ${PersianTextUtils.toPersianDigits((peakHourIdx + 1) % 24)}"
            } else {
                "—"
            }

            val busierDay = dailyPoints.maxByOrNull { it.deposit + it.withdraw }?.dateOnly
            val busierDayText = if (!busierDay.isNullOrEmpty()) PersianTextUtils.toPersianDigits(busierDay) else "—"

            data class MutablePerson(
                val key: String,
                val displayName: String,
                val searchTerm: String,
                var total: Long = 0L,
                var count: Int = 0,
                val accounts: MutableSet<String> = mutableSetOf(),
                val extractedMap: LinkedHashMap<String, ExtractedBankAccount> = linkedMapOf(),
                val isSelf: Boolean
            )

            val recipientsMap = mutableMapOf<String, MutablePerson>()
            val sendersMap = mutableMapOf<String, MutablePerson>()
            val searchedAccountsMap = linkedMapOf<String, ExtractedBankAccount>()

            sorted.forEach { tx ->
                if (searchNorm.isNotEmpty()) {
                    tx.extractedAccounts.forEach { acc ->
                        if (!searchedAccountsMap.containsKey(acc.rawValue)) {
                            searchedAccountsMap[acc.rawValue] = acc
                        }
                    }
                }
                if (!tx.isPerson) return@forEach
                val key = tx.personKey.ifEmpty { tx.entity }
                if (tx.withdraw > 0L) {
                    val p = recipientsMap.getOrPut(key) {
                        MutablePerson(
                            key = key,
                            displayName = tx.entity,
                            searchTerm = tx.rawPersonName.ifEmpty { tx.entity },
                            isSelf = tx.isSelfTransfer
                        )
                    }
                    p.total += tx.withdraw
                    p.count++
                    if (tx.accountId.isNotEmpty()) p.accounts.add(tx.accountId)
                    tx.extractedAccounts.forEach { acc ->
                        if (!p.extractedMap.containsKey(acc.rawValue)) {
                            p.extractedMap[acc.rawValue] = acc
                        }
                    }
                }
                if (tx.deposit > 0L) {
                    val p = sendersMap.getOrPut(key) {
                        MutablePerson(
                            key = key,
                            displayName = tx.entity,
                            searchTerm = tx.rawPersonName.ifEmpty { tx.entity },
                            isSelf = tx.isSelfTransfer
                        )
                    }
                    p.total += tx.deposit
                    p.count++
                    if (tx.accountId.isNotEmpty()) p.accounts.add(tx.accountId)
                    tx.extractedAccounts.forEach { acc ->
                        if (!p.extractedMap.containsKey(acc.rawValue)) {
                            p.extractedMap[acc.rawValue] = acc
                        }
                    }
                }
            }

            val allRec = recipientsMap.values.sortedByDescending { it.total }.map {
                CounterpartySummary(
                    key = it.key,
                    displayName = it.displayName,
                    searchTerm = it.searchTerm,
                    total = it.total,
                    count = it.count,
                    accountsCount = max(it.accounts.size, it.extractedMap.size),
                    isSelf = it.isSelf,
                    knownAccounts = it.extractedMap.values.toList()
                )
            }

            val allSnd = sendersMap.values.sortedByDescending { it.total }.map {
                CounterpartySummary(
                    key = it.key,
                    displayName = it.displayName,
                    searchTerm = it.searchTerm,
                    total = it.total,
                    count = it.count,
                    accountsCount = max(it.accounts.size, it.extractedMap.size),
                    isSelf = it.isSelf,
                    knownAccounts = it.extractedMap.values.toList()
                )
            }

            val maxPages = max(1, (sorted.size + snapshot.pageSize - 1) / snapshot.pageSize)
            val nextPage = if (resetPage) 1 else snapshot.currentPage.coerceIn(1, maxPages)

            publishList(sorted)
            _uiState.update {
                it.copy(
                    filteredTransactions = sorted,
                    allFilteredSelected = sorted.isNotEmpty() && sorted.all { it.id in snapshot.selectedTxIds },
                    kpiSummary = kpi,
                    dailyFlowPoints = dailyPoints,
                    categorySlices = categorySlices,
                    hourlyCounts = hourly.toList(),
                    peakHourText = peakHourText,
                    busierDayText = busierDayText,
                    topRecipients = allRec.take(5),
                    topSenders = allSnd.take(5),
                    allRecipients = allRec,
                    allSenders = allSnd,
                    searchedQueryAccounts = searchedAccountsMap.values.toList(),
                    currentPage = nextPage
                )
            }
        }
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        var name = "blubank_statement.xlsx"
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val found = cursor.getString(idx)
                        if (!found.isNullOrBlank()) name = found
                    }
                }
            }
        }
        return name
    }
}
