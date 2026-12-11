package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.PersonRemoveAlt1
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlin.math.max

@Composable
fun BluKpiCardsGrid(
    kpi: KpiSummary,
    currencyUnit: CurrencyUnit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Total Deposits
            KpiStatCard(
                title = "مجموع واریزی‌های بازه",
                amountText = PersianTextUtils.formatMoney(kpi.totalDeposit, currencyUnit),
                unitLabel = currencyUnit.label,
                amountColor = BluMint,
                icon = Icons.Default.CallReceived,
                iconBgColor = BluMint.copy(alpha = 0.15f),
                iconTint = BluMint,
                subRight = "${PersianTextUtils.toPersianDigits(kpi.depositCount)} تراکنش (${PersianTextUtils.formatShortWords(kpi.totalDeposit, currencyUnit)})",
                subLeft = "سقف: ${PersianTextUtils.formatShortWords(kpi.maxDeposit, currencyUnit)}",
                subLeftColor = BluMint,
                modifier = Modifier.weight(1f)
            )

            // 2. Total Withdrawals
            KpiStatCard(
                title = "مجموع برداشت‌های بازه",
                amountText = PersianTextUtils.formatMoney(kpi.totalWithdraw, currencyUnit),
                unitLabel = currencyUnit.label,
                amountColor = BluRose,
                icon = Icons.Default.CallMade,
                iconBgColor = BluRose.copy(alpha = 0.14f),
                iconTint = BluRose,
                subRight = "${PersianTextUtils.toPersianDigits(kpi.withdrawCount)} تراکنش (${PersianTextUtils.formatShortWords(kpi.totalWithdraw, currencyUnit)})",
                subLeft = "سقف: ${PersianTextUtils.formatShortWords(kpi.maxWithdraw, currencyUnit)}",
                subLeftColor = BluRose,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 3. Net Balance
            val isNetPositive = kpi.netBalance >= 0L
            val netSign = if (kpi.netBalance > 0L) "+" else ""
            KpiStatCard(
                title = "تراز خالص (واریز - برداشت)",
                amountText = netSign + PersianTextUtils.formatMoney(kpi.netBalance, currencyUnit),
                unitLabel = currencyUnit.label,
                amountColor = if (isNetPositive) BluMint else BluRose,
                icon = Icons.Default.Balance,
                iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = BluPrimary,
                subRight = "${PersianTextUtils.toPersianDigits(kpi.totalCount)} تراکنش (${PersianTextUtils.formatShortWords(kpi.netBalance, currencyUnit)})",
                subLeft = "کارمزد: ${PersianTextUtils.formatShortWords(kpi.totalFees, currencyUnit)}",
                subLeftColor = BluAmber,
                modifier = Modifier.weight(1f)
            )

            // 4. Average Balance in Period
            KpiStatCard(
                title = "میانگین موجودی در بازه",
                amountText = PersianTextUtils.formatMoney(kpi.avgBalance, currencyUnit),
                unitLabel = currencyUnit.label,
                amountColor = MaterialTheme.colorScheme.onSurface,
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconBgColor = BluAmber.copy(alpha = 0.15f),
                iconTint = BluAmber,
                subRight = "سقف: ${if (kpi.totalCount > 0) PersianTextUtils.formatShortWords(kpi.peakBalance, currencyUnit) else "۰"}",
                subLeft = "کف: ${if (kpi.totalCount > 0) PersianTextUtils.formatShortWords(kpi.minBalance, currencyUnit) else "۰"}",
                subLeftColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    amountText: String,
    unitLabel: String,
    amountColor: Color,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    subRight: String,
    subLeft: String,
    subLeftColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = amountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = unitLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = subRight,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subLeft,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = subLeftColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BluAnalyticsChartsSection(
    dailyFlowPoints: List<DailyFlowPoint>,
    mainChartMode: MainChartMode,
    onMainChartModeChange: (MainChartMode) -> Unit,
    categorySlices: List<CategorySlice>,
    pieChartMode: PieChartMode,
    onPieChartModeChange: (PieChartMode) -> Unit,
    currencyUnit: CurrencyUnit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Daily Comparison Bar / Balance Trend Line Chart Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نمودار مقایسه روزانه گردش مالی",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "نمایش واریزها و برداشت‌های روزانه در بازه انتخابی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Mode Switcher
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(3.dp)
                    ) {
                        MainChartMode.entries.forEach { mode ->
                            val selected = mainChartMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) BluPrimary else Color.Transparent)
                                    .clickable { onMainChartModeChange(mode) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Legend Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mainChartMode == MainChartMode.BAR) {
                        ChartLegendDot(label = "واریز", color = BluMint)
                        ChartLegendDot(label = "برداشت", color = BluRose)
                    } else {
                        ChartLegendDot(label = "مانده پایان روز", color = BluPrimary)
                    }
                }

                if (dailyFlowPoints.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "داده‌ای برای نمایش نمودار روزانه وجود ندارد",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    DailyCanvasChart(
                        points = dailyFlowPoints,
                        mode = mainChartMode,
                        gridColor = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        // 2. Category Share Doughnut Chart Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سهم انواع تراکنش",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تفکیک درصد و مبلغ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(3.dp)
                    ) {
                        val isWit = pieChartMode == PieChartMode.WITHDRAW
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isWit) BluRose else Color.Transparent)
                                .clickable { onPieChartModeChange(PieChartMode.WITHDRAW) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "برداشت",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isWit) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (!isWit) BluMint else Color.Transparent)
                                .clickable { onPieChartModeChange(PieChartMode.DEPOSIT) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "واریز",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (!isWit) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (categorySlices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "داده‌ای یافت نشد",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Doughnut Canvas
                        Box(
                            modifier = Modifier.size(135.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                val total = categorySlices.sumOf { it.amount }.coerceAtLeast(1L)
                                var startAngle = -90f
                                val strokeWidth = 22.dp.toPx()

                                categorySlices.forEachIndexed { idx, slice ->
                                    val sweep = (slice.amount.toFloat() / total.toFloat()) * 360f
                                    drawArc(
                                        color = ChartPalette[idx % ChartPalette.size],
                                        startAngle = startAngle,
                                        sweepAngle = max(2f, sweep - 1.5f),
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth)
                                    )
                                    startAngle += sweep
                                }
                            }
                            Text(
                                text = "${PersianTextUtils.toPersianDigits(categorySlices.size)} دسته",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Category Legend List
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categorySlices.forEachIndexed { idx, slice ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(ChartPalette[idx % ChartPalette.size])
                                        )
                                        Text(
                                            text = slice.typeName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${PersianTextUtils.toPersianDigits(slice.percentage)}٪",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = PersianTextUtils.formatMoney(slice.amount, currencyUnit),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DailyCanvasChart(
    points: List<DailyFlowPoint>,
    mode: MainChartMode,
    gridColor: Color
) {
    val displayPoints = if (points.size > 30) {
        val step = (points.size / 25).coerceAtLeast(1)
        points.filterIndexed { index, _ -> index % step == 0 || index == points.lastIndex }
    } else {
        points
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
        ) {
            val w = size.width
            val h = size.height
            val padBottom = 8.dp.toPx()
            val padTop = 10.dp.toPx()
            val chartH = (h - padBottom - padTop).coerceAtLeast(10f)

            // Horizontal Grid Lines
            for (i in 0..3) {
                val y = padTop + (chartH * i / 3f)
                drawLine(
                    color = gridColor.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (mode == MainChartMode.BAR) {
                val maxVal = displayPoints.maxOfOrNull { max(it.deposit, it.withdraw) }?.coerceAtLeast(1L) ?: 1L
                val slotWidth = w / displayPoints.size.coerceAtLeast(1)
                val barWidth = (slotWidth * 0.34f).coerceIn(3.dp.toPx(), 16.dp.toPx())

                displayPoints.forEachIndexed { idx, pt ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val depH = (pt.deposit.toFloat() / maxVal.toFloat()) * chartH
                    val witH = (pt.withdraw.toFloat() / maxVal.toFloat()) * chartH

                    if (depH > 1f) {
                        drawRoundRect(
                            color = BluMint,
                            topLeft = Offset(centerX - barWidth - 1.dp.toPx(), padTop + chartH - depH),
                            size = Size(barWidth, depH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    if (witH > 1f) {
                        drawRoundRect(
                            color = BluRose,
                            topLeft = Offset(centerX + 1.dp.toPx(), padTop + chartH - witH),
                            size = Size(barWidth, witH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            } else {
                val maxBal = displayPoints.maxOfOrNull { it.endBalance } ?: 1L
                val minBal = displayPoints.minOfOrNull { it.endBalance } ?: 0L
                val range = (maxBal - minBal).coerceAtLeast(1L)

                val linePath = Path()
                val fillPath = Path()
                val count = displayPoints.size

                displayPoints.forEachIndexed { idx, pt ->
                    val x = if (count <= 1) w / 2f else (w * idx / (count - 1).toFloat())
                    val norm = (pt.endBalance - minBal).toFloat() / range.toFloat()
                    val y = padTop + chartH * (1f - norm)

                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, padTop + chartH)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }

                    if (idx == count - 1) {
                        fillPath.lineTo(x, padTop + chartH)
                        fillPath.close()
                    }
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(BluPrimary.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    color = BluPrimary,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )

                displayPoints.forEachIndexed { idx, pt ->
                    val x = if (count <= 1) w / 2f else (w * idx / (count - 1).toFloat())
                    val norm = (pt.endBalance - minBal).toFloat() / range.toFloat()
                    val y = padTop + chartH * (1f - norm)
                    drawCircle(
                        color = BluPrimary,
                        radius = 3.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }

        // X-Axis Date Labels (First, Middle, Last)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val firstLabel = displayPoints.firstOrNull()?.shortLabel.orEmpty()
            val midLabel = displayPoints.getOrNull(displayPoints.size / 2)?.shortLabel.orEmpty()
            val lastLabel = displayPoints.lastOrNull()?.shortLabel.orEmpty()

            Text(text = firstLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (displayPoints.size > 2) {
                Text(text = midLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (displayPoints.size > 1) {
                Text(text = lastLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun BluTopCounterpartiesAndHourlySection(
    topRecipients: List<CounterpartySummary>,
    topSenders: List<CounterpartySummary>,
    hourlyCounts: List<Int>,
    peakHourText: String,
    busierDayText: String,
    currencyUnit: CurrencyUnit,
    onQuickSearchPerson: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Top Recipients Card
        CounterpartyRankingCard(
            title = "بیشترین انتقال به افراد",
            subtitle = "ادغام هوشمند حساب‌های هر شخص • لمس برای مشاهده",
            icon = Icons.Default.PersonRemoveAlt1,
            iconBg = BluRose.copy(alpha = 0.14f),
            iconTint = BluRose,
            barColor = BluRose,
            items = topRecipients,
            emptyText = "انتقال شخصی در این بازه ثبت نشده است",
            currencyUnit = currencyUnit,
            onItemClick = onQuickSearchPerson
        )

        // 2. Top Senders Card
        CounterpartyRankingCard(
            title = "بیشترین دریافت از مبدا",
            subtitle = "پایا، پل، ساتنا و انتقال بلو (تفکیک‌یافته)",
            icon = Icons.Default.PersonAddAlt1,
            iconBg = BluMint.copy(alpha = 0.15f),
            iconTint = BluMint,
            barColor = BluMint,
            items = topSenders,
            emptyText = "واریز از مبدا مشخصی در این بازه ثبت نشده است",
            currencyUnit = currencyUnit,
            onItemClick = onQuickSearchPerson
        )

        // 3. Hourly Pattern & Smart Insights Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = BluPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "الگوی ساعتی تراکنش‌ها",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "ساعات پرتراکنش در شبانه‌روز",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 24-Hour Canvas Bar Chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val maxCount = (hourlyCounts.maxOrNull() ?: 1).coerceAtLeast(1)
                    val slotW = w / 24f
                    val barW = (slotW * 0.62f).coerceAtLeast(2.dp.toPx())

                    hourlyCounts.forEachIndexed { hr, cnt ->
                        val barH = (cnt.toFloat() / maxCount.toFloat()) * (h - 10.dp.toPx())
                        val x = slotW * hr + (slotW - barW) / 2f
                        drawRoundRect(
                            color = if (cnt > 0) BluPrimary else BluPrimary.copy(alpha = 0.15f),
                            topLeft = Offset(x, h - max(3.dp.toPx(), barH)),
                            size = Size(barW, max(3.dp.toPx(), barH)),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("۰۰", "۰۶", "۱۲", "۱۸", "۲۳").forEach { hrLabel ->
                        Text(
                            text = hrLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Smart Insights Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ساعت اوج تراکنش‌ها:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = peakHourText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = BluPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "پرحجم‌ترین روز مالی:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = busierDayText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CounterpartyRankingCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    barColor: Color,
    items: List<CounterpartySummary>,
    emptyText: String,
    currencyUnit: CurrencyUnit,
    onItemClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (items.isEmpty()) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                )
            } else {
                val maxTotal = items.first().total.coerceAtLeast(1L)
                items.forEach { info ->
                    val progress = (info.total.toFloat() / maxTotal.toFloat()).coerceIn(0.04f, 1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onItemClick(info.searchTerm) }
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = info.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (info.isSelf) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BluAmber.copy(alpha = 0.16f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "حساب خودتان",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BluAmber
                                        )
                                    }
                                }
                                if (info.accountsCount > 1) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "${PersianTextUtils.toPersianDigits(info.accountsCount)} حساب",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BluPrimary
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = PersianTextUtils.formatMoney(info.total, currencyUnit),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = barColor
                                )
                                Text(
                                    text = "(${PersianTextUtils.toPersianDigits(info.count)} بار)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}
