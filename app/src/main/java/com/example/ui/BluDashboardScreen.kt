package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.data.PersianTextUtils
import com.example.data.ReceiptPrintHelper
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BluAppTab
import com.example.viewmodel.BluDashboardViewModel

@Composable
fun BluDashboardScreen(viewModel: BluDashboardViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Return to HOME tab on back press from secondary tabs
    if (state.currentTab != BluAppTab.HOME) {
        BackHandler {
            viewModel.selectTab(BluAppTab.HOME)
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
            viewModel.clearToastMessage()
        }
    }

    val openExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.loadExcelFromUri(uri)
        }
    }

    val exportExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            viewModel.exportFilteredExcelToUri(uri)
        }
    }

    val launchExcelPicker = {
        openExcelLauncher.launch(
            arrayOf(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/vnd.ms-excel",
                "text/csv",
                "text/comma-separated-values",
                "*/*"
            )
        )
    }

    val launchExcelExport = {
        if (state.filteredTransactions.isNotEmpty()) {
            val cleanStart = state.selectedStartDate.replace("/", "")
            val cleanEnd = state.selectedEndDate.replace("/", "")
            exportExcelLauncher.launch("blubank_${cleanStart}_${cleanEnd}.xlsx")
        }
    }

    val allTxDateSet = remember(state.allTransactions) {
        state.allTransactions.map { it.dateOnly }.toSet()
    }
    val recentHomeTransactions = remember(state.filteredTransactions) {
        state.filteredTransactions.take(5)
    }
    val homeListState = rememberLazyListState()
    val txListState = rememberLazyListState()
    val analyticsListState = rememberLazyListState()

    // Reset the transaction list instantly when filters change (no animation,
    // which would compose extra frames while the new page is loading).
    LaunchedEffect(
        state.quickRange,
        state.selectedType,
        state.selectedFlow,
        state.searchQuery,
        state.sortOrder,
        state.hideFees,
        state.minAmountInput
    ) {
        if (txListState.firstVisibleItemIndex > 0) txListState.scrollToItem(0)
    }

    Scaffold(
        contentWindowInsets = WindowInsets.systemBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                BluTopBar(
                    currentTabTitle = state.currentTab.label,
                    currencyUnit = state.currencyUnit,
                    onCurrencyUnitChange = viewModel::setCurrencyUnit,
                    fontChoice = state.fontChoice,
                    onToggleFont = viewModel::toggleFontChoice,
                    isDarkTheme = state.isDarkTheme,
                    onToggleTheme = viewModel::toggleDarkTheme,
                    hasLoadedFile = !state.meta.isEmpty,
                    totalTxCount = state.allTransactions.size,
                    hasValidApiKey = state.hasValidApiKey,
                    onPickExcelFile = launchExcelPicker,
                    onClearFile = viewModel::clearLoadedExcel,
                    onOpenApiSettings = viewModel::openApiSettingsModal,
                    onExportExcel = launchExcelExport
                )
            }
        },
        bottomBar = {
            // Hidden on the chat page so its composer can sit flush above the keyboard.
            if (state.currentTab != BluAppTab.AI_AGENT) {
            BluBottomNavigationBar(
                currentTab = state.currentTab,
                txCountBadge = state.filteredTransactions.size,
                hasValidApiKey = state.hasValidApiKey,
                onSelectTab = viewModel::selectTab
            )
            }
        }
    ) { innerPadding ->
        // Heavy screens are switched directly instead of Crossfade: animating
        // between two data-heavy tabs composed both of them at once and caused
        // jank on large statements.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = if (state.currentTab == BluAppTab.AI_AGENT) {
                        0.dp
                    } else {
                        innerPadding.calculateBottomPadding()
                    }
                )
        ) {
            when (state.currentTab) {
                // ==========================================
                // TAB 1: پیشخوان (HOME OVERVIEW)
                // ==========================================
                BluAppTab.HOME -> {
                    LazyColumn(
                        state = homeListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "home_hero_card") {
                            BluAccountHeroCard(
                                meta = state.meta,
                                totalTxCount = state.allTransactions.size,
                                currencyUnit = state.currencyUnit
                            )
                        }

                        item(key = "home_dropzone_card") {
                            BluExcelDropZoneCard(
                                meta = state.meta,
                                totalTxCount = state.allTransactions.size,
                                isLoading = state.isFileLoading,
                                statusNotice = state.statusNotice,
                                onPickExcelFile = launchExcelPicker,
                                onLoadSampleDataset = viewModel::loadSampleDataset,
                                onClearFile = viewModel::clearLoadedExcel
                            )
                        }

                        item(key = "home_kpis") {
                            BluKpiCardsGrid(
                                kpi = state.kpiSummary,
                                currencyUnit = state.currencyUnit
                            )
                        }

                        // Quick Navigation Action Cards
                        item(key = "home_quick_shortcuts") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HomeQuickShortcutCard(
                                    title = "تحلیل هوش مصنوعی",
                                    subtitle = "گفتگو با بلو ایجنت",
                                    icon = Icons.Default.AutoAwesome,
                                    accentColor = BluMint,
                                    onClick = { viewModel.selectTab(BluAppTab.AI_AGENT) },
                                    modifier = Modifier.weight(1f)
                                )
                                HomeQuickShortcutCard(
                                    title = "چاپ دسته‌جمعی رسید",
                                    subtitle = "${PersianTextUtils.toPersianDigits(state.filteredTransactions.size)} تراکنش بازه",
                                    icon = Icons.Default.Print,
                                    accentColor = BluPrimary,
                                    onClick = { viewModel.openBatchReceiptsModal(useAllFiltered = true) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Recent 5 Transactions Preview Card
                        if (state.filteredTransactions.isNotEmpty()) {
                            item(key = "home_recent_tx_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "آخرین تراکنش‌های صورت‌حساب",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(onClick = { viewModel.selectTab(BluAppTab.TRANSACTIONS) }) {
                                        Text(
                                            text = "مشاهده همه (${PersianTextUtils.toPersianDigits(state.filteredTransactions.size)})",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = BluPrimary
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ChevronLeft,
                                            contentDescription = null,
                                            tint = BluPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            item(key = "home_recent_tx_list") {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        recentHomeTransactions.forEach { tx ->
                                            BluTransactionItemRow(
                                                tx = tx,
                                                isSelected = state.selectedTxIds.contains(tx.id),
                                                currencyUnit = state.currencyUnit,
                                                onToggleSelect = { viewModel.toggleTxSelection(tx.id) },
                                                onOpenReceipt = { viewModel.openSingleReceiptModal(tx) },
                                                onCopiedAccountToast = viewModel::showToastMessage
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // TAB 2: تراکنش‌ها (TRANSACTIONS & FILTERS)
                // ==========================================
                BluAppTab.TRANSACTIONS -> {
                    val txPagingItems = viewModel.pagedTransactions.collectAsLazyPagingItems()
                    val allFilteredSelected = remember(state.filteredTransactions, state.selectedTxIds) {
                        state.filteredTransactions.isNotEmpty() &&
                            state.filteredTransactions.all { state.selectedTxIds.contains(it.id) }
                    }

                    LazyColumn(
                        state = txListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        item(key = "tx_filters_section") {
                            BluFiltersAndAuditSection(
                                quickRange = state.quickRange,
                                onQuickRangeSelect = viewModel::setQuickRange,
                                selectedStartDate = state.selectedStartDate,
                                selectedEndDate = state.selectedEndDate,
                                onOpenCalendarPicker = viewModel::openCalendarPicker,
                                availableTypes = state.availableTypes,
                                selectedType = state.selectedType,
                                onSelectType = viewModel::setTypeFilter,
                                selectedFlow = state.selectedFlow,
                                onSelectFlow = viewModel::setFlowFilter,
                                searchQuery = state.searchQuery,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                hideFees = state.hideFees,
                                onHideFeesChange = viewModel::setHideFees,
                                minAmountInput = state.minAmountInput,
                                onMinAmountChange = viewModel::setMinAmountInput,
                                onResetAllFilters = viewModel::resetAllFilters,
                                kpiSummary = state.kpiSummary,
                                currencyUnit = state.currencyUnit,
                                searchedAccounts = state.searchedQueryAccounts,
                                onCopiedAccountToast = viewModel::showToastMessage,
                                onOpenPersonBatchReceipts = { viewModel.openBatchReceiptsModal(useAllFiltered = true) }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        item(key = "tx_list_header") {
                            BluTransactionsListHeaderCard(
                                totalFilteredCount = state.filteredTransactions.size,
                                selectedCount = state.selectedTxIds.size,
                                allFilteredSelected = allFilteredSelected,
                                sortOrder = state.sortOrder,
                                onSortOrderChange = viewModel::setSortOrder,
                                onOpenBatchReceipts = { viewModel.openBatchReceiptsModal(useAllFiltered = false) },
                                onToggleSelectAllFiltered = viewModel::toggleSelectAllFiltered
                            )
                        }

                        if (txPagingItems.itemCount == 0) {
                            item(key = "tx_empty_state") {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(0.5.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 40.dp, horizontal = 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (state.meta.isEmpty) {
                                                "هنوز فایل اکسلی بارگذاری نشده است."
                                            } else {
                                                "هیچ تراکنشی با این فیلترها پیدا نشد."
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        if (state.meta.isEmpty) {
                                            OutlinedButton(onClick = viewModel::loadSampleDataset) {
                                                Text("بارگذاری نمونه صورت‌حساب تستی")
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(
                                count = txPagingItems.itemCount,
                                key = txPagingItems.itemKey { "tx_page_${it.id}" },
                                contentType = { "blu_tx_item" }
                            ) { index ->
                                val tx = txPagingItems[index] ?: return@items
                                BluTransactionItemRow(
                                    tx = tx,
                                    isSelected = state.selectedTxIds.contains(tx.id),
                                    currencyUnit = state.currencyUnit,
                                    onToggleSelect = { viewModel.toggleTxSelection(tx.id) },
                                    onOpenReceipt = { viewModel.openSingleReceiptModal(tx) },
                                    onCopiedAccountToast = viewModel::showToastMessage
                                )
                            }
                        }

                        when (txPagingItems.loadState.append) {
                            is LoadState.Loading -> item(key = "tx_append_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                }
                            }
                            is LoadState.Error -> item(key = "tx_append_error") {
                                TextButton(
                                    onClick = { txPagingItems.retry() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("خطا در بارگذاری تراکنشها — تلاش مجدد")
                                }
                            }
                            else -> Unit
                        }

                        item(key = "tx_total_footer") {
                            Text(
                                text = "مجموع تراکنشهای بازه: ${PersianTextUtils.toPersianDigits(state.filteredTransactions.size)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // ==========================================
                // TAB 3: تحلیل و نمودار (ANALYTICS & CHARTS)
                // ==========================================
                BluAppTab.ANALYTICS -> {
                    LazyColumn(
                        state = analyticsListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "analytics_kpis") {
                            BluKpiCardsGrid(
                                kpi = state.kpiSummary,
                                currencyUnit = state.currencyUnit
                            )
                        }

                        item(key = "analytics_daily_and_category_charts") {
                            BluAnalyticsChartsSection(
                                dailyFlowPoints = state.dailyFlowPoints,
                                mainChartMode = state.mainChartMode,
                                onMainChartModeChange = viewModel::setMainChartMode,
                                categorySlices = state.categorySlices,
                                pieChartMode = state.pieChartMode,
                                onPieChartModeChange = viewModel::setPieChartMode,
                                currencyUnit = state.currencyUnit
                            )
                        }

                        item(key = "analytics_counterparties_and_hourly") {
                            BluTopCounterpartiesAndHourlySection(
                                topRecipients = state.topRecipients,
                                topSenders = state.topSenders,
                                hourlyCounts = state.hourlyCounts,
                                peakHourText = state.peakHourText,
                                busierDayText = state.busierDayText,
                                currencyUnit = state.currencyUnit,
                                onQuickSearchPerson = viewModel::inspectPersonTransactions
                            )
                        }
                    }
                }

                // ==========================================
                // TAB 4: بلو ایجنت (FULL-SCREEN GEMINI AI AGENT)
                // ==========================================
                BluAppTab.AI_AGENT -> {
                    BluAiAgentFullPage(
                        chatMessages = state.chatMessages,
                        isAiLoading = state.isAiLoading,
                        hasValidApiKey = state.hasValidApiKey,
                        selectedStartDate = state.selectedStartDate,
                        selectedEndDate = state.selectedEndDate,
                        filteredCount = state.filteredTransactions.size,
                        onSendQuestion = viewModel::sendAiQuestion,
                        onRunAutoSummary = viewModel::runAutoAiSummary,
                        onOpenApiSettings = viewModel::openApiSettingsModal,
                        onClearChat = viewModel::clearAiChat,
                        onBack = { viewModel.selectTab(BluAppTab.HOME) }
                    )
                }

                // ==========================================
                // TAB 5: افراد و تنظیمات (PEOPLE AUDIT & SETTINGS)
                // ==========================================
                BluAppTab.PEOPLE_SETTINGS -> {
                    BluPeopleAndSettingsPage(
                        allRecipients = state.allRecipients,
                        allSenders = state.allSenders,
                        currencyUnit = state.currencyUnit,
                        onCurrencyUnitChange = viewModel::setCurrencyUnit,
                        fontChoice = state.fontChoice,
                        onFontChoiceChange = viewModel::setFontChoice,
                        isDarkTheme = state.isDarkTheme,
                        onToggleDarkTheme = viewModel::toggleDarkTheme,
                        hasValidApiKey = state.hasValidApiKey,
                        onOpenApiSettings = viewModel::openApiSettingsModal,
                        onExportExcel = launchExcelExport,
                        onInspectPersonInTransactions = viewModel::inspectPersonTransactions,
                        onOpenPersonReceiptsDirectly = viewModel::openPersonBatchReceiptsDirectly,
                        onCopiedAccountToast = viewModel::showToastMessage
                    )
                }
            }
        }
    }

    // Modal 1: User Gemini API Key Settings Dialog
    if (state.showApiSettingsModal) {
        BluApiKeySettingsDialog(
            currentApiKey = state.geminiApiKey,
            onSaveApiKey = viewModel::saveGeminiApiKey,
            onRemoveApiKey = viewModel::removeGeminiApiKey,
            onDismiss = viewModel::closeApiSettingsModal
        )
    }

    // Modal 2: Single Transaction Receipt Dialog
    state.activeSingleReceiptTx?.let { activeTx ->
        BluSingleReceiptDialog(
            tx = activeTx,
            ownerName = state.meta.owner,
            currencyUnit = state.currencyUnit,
            onSaveReceiptImage = { viewModel.saveSingleReceiptAsImage(activeTx) },
            onShareReceiptImage = { viewModel.shareSingleReceiptAsImage(activeTx) },
            onCopiedAccountToast = viewModel::showToastMessage,
            onPrintReceipt = {
                ReceiptPrintHelper.printTransactionsReport(
                    context = context,
                    title = "رسید تراکنش بلوبانک - ${activeTx.entity}",
                    subtitle = "تاریخ: ${PersianTextUtils.toPersianDigits(activeTx.date)} • صاحب حساب: ${state.meta.owner}",
                    meta = state.meta,
                    transactions = listOf(activeTx),
                    unit = state.currencyUnit
                )
            },
            onDismiss = viewModel::closeSingleReceiptModal
        )
    }

    // Modal 3: Batch Receipts Preview & Print Dialog
    state.batchReceiptsList?.let { batchList ->
        BluBatchReceiptsDialog(
            title = state.batchModalTitle,
            subtitle = state.batchModalSubtitle,
            transactions = batchList,
            currencyUnit = state.currencyUnit,
            onSaveBatchImage = { viewModel.saveBatchReceiptsAsImage(batchList) },
            onShareBatchImage = { viewModel.shareBatchReceiptsAsImage(batchList) },
            onCopiedAccountToast = viewModel::showToastMessage,
            onPrintBatch = {
                ReceiptPrintHelper.printTransactionsReport(
                    context = context,
                    title = state.batchModalTitle,
                    subtitle = state.batchModalSubtitle,
                    meta = state.meta,
                    transactions = batchList,
                    unit = state.currencyUnit
                )
            },
            onDismiss = viewModel::closeBatchReceiptsModal
        )
    }

    // Modal 4: Custom Jalali Calendar Popover Dialog
    state.activeCalendarPicker?.let { target ->
        BluJalaliCalendarDialog(
            target = target,
            selectedStartDate = state.selectedStartDate,
            selectedEndDate = state.selectedEndDate,
            allTransactionDates = allTxDateSet,
            onSelectDate = { dateStr -> viewModel.selectCalendarDate(target, dateStr) },
            onDismiss = viewModel::closeCalendarPicker
        )
    }
}

@Composable
private fun BluBottomNavigationBar(
    currentTab: BluAppTab,
    txCountBadge: Int,
    hasValidApiKey: Boolean,
    onSelectTab: (BluAppTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple(BluAppTab.HOME, Icons.Default.AccountBalanceWallet, "nav_tab_home"),
                    Triple(BluAppTab.TRANSACTIONS, Icons.AutoMirrored.Filled.ReceiptLong, "nav_tab_transactions"),
                    Triple(BluAppTab.ANALYTICS, Icons.Default.BarChart, "nav_tab_analytics"),
                    Triple(BluAppTab.AI_AGENT, Icons.Default.AutoAwesome, "nav_tab_ai_agent"),
                    Triple(BluAppTab.PEOPLE_SETTINGS, Icons.Default.PeopleAlt, "nav_tab_people")
                )

                tabs.forEach { (tab, icon, tag) ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (tab == BluAppTab.TRANSACTIONS && txCountBadge > 0) {
                                        Badge(
                                            containerColor = BluPrimary,
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = PersianTextUtils.toPersianDigits(
                                                    if (txCountBadge > 999) "+۹۹۹" else txCountBadge
                                                ),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    } else if (tab == BluAppTab.AI_AGENT) {
                                        Badge(
                                            containerColor = if (hasValidApiKey) BluMint else BluAmber
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.navLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BluPrimary,
                            selectedTextColor = BluPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(tag)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeQuickShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
