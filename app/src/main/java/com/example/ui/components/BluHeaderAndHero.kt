package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BluAccountMeta
import com.example.data.CurrencyUnit
import com.example.data.IranianBankDirectory
import com.example.data.PersianTextUtils
import com.example.ui.theme.*

@Composable
fun BluTopBar(
    currentTabTitle: String,
    currencyUnit: CurrencyUnit,
    onCurrencyUnitChange: (CurrencyUnit) -> Unit,
    fontChoice: BluFontChoice,
    onToggleFont: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    hasLoadedFile: Boolean,
    totalTxCount: Int = 0,
    hasValidApiKey: Boolean,
    onPickExcelFile: () -> Unit,
    onClearFile: () -> Unit,
    onOpenApiSettings: () -> Unit,
    onExportExcel: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand SVG Logo + Vertical Column (Title + Status)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BluLogoBox(size = 34.dp)

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = currentTabTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (hasLoadedFile) BluMint else BluAmber)
                            )
                            Text(
                                text = if (hasLoadedFile) {
                                    "${PersianTextUtils.toPersianDigits(totalTxCount)} تراکنش فعال"
                                } else {
                                    "منتظر فایل اکسل"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Right Action Cluster with standard gap-2 (8.dp) spacing between Toman, AI pill, and 3-dots menu
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isToman = currencyUnit == CurrencyUnit.TOMAN
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f),
                        modifier = Modifier
                            .height(34.dp)
                            .border(
                                0.8.dp,
                                BluPrimary.copy(alpha = 0.22f),
                                RoundedCornerShape(11.dp)
                            )
                            .clip(RoundedCornerShape(11.dp))
                            .clickable {
                                onCurrencyUnitChange(
                                    if (isToman) CurrencyUnit.RIAL else CurrencyUnit.TOMAN
                                )
                            }
                            .testTag("unit_toman_btn")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currencyUnit.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BluPrimary
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // AI Pill with clean internal spacing and inline status dot (zero overlap with neighbors)
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        modifier = Modifier
                            .height(34.dp)
                            .border(
                                0.8.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                                RoundedCornerShape(11.dp)
                            )
                            .clip(RoundedCornerShape(11.dp))
                            .clickable(onClick = onOpenApiSettings)
                            .testTag("header_api_settings_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "تنظیمات هوش مصنوعی",
                                tint = BluPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "هوش مصنوعی",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (hasValidApiKey) BluMint else BluAmber)
                            )
                        }
                    }

                    // Clean 3-dot Overflow Menu Button
                    Box {
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(34.dp)
                                .border(
                                    0.8.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                                    RoundedCornerShape(11.dp)
                                )
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { menuExpanded = true }
                                .testTag("header_more_menu_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "منوی ابزارها",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = BluPrimary)
                                },
                                text = {
                                    Text(
                                        text = if (hasLoadedFile) "تغییر فایل اکسل (.xlsx)" else "بارگذاری فایل اکسل بلو",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onPickExcelFile()
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.FontDownload, contentDescription = null, tint = BluPrimary)
                                },
                                text = {
                                    val nextFontName = if (fontChoice == BluFontChoice.IRANYEKAN_X) "وزیرمتن" else "ایران‌یکان ایکس"
                                    Text(
                                        text = "تغییر فونت به $nextFontName",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleFont()
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.NightlightRound,
                                        contentDescription = null,
                                        tint = BluAmber
                                    )
                                },
                                text = {
                                    Text(
                                        text = if (isDarkTheme) "حالت روز (روشن)" else "حالت شب (تاریک)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleTheme()
                                }
                            )

                            if (hasLoadedFile) {
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Default.Download, contentDescription = null, tint = BluMintDark)
                                    },
                                    text = {
                                        Text(
                                            text = "دانلود اکسل فیلترشده (.xlsx)",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onExportExcel()
                                    }
                                )

                                HorizontalDivider()

                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = BluRose)
                                    },
                                    text = {
                                        Text(
                                            text = "حذف فایل اکسل فعلی",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = BluRose
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onClearFile()
                                    }
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                thickness = 0.6.dp
            )
        }
    }
}

@Composable
fun BluLogoBox(size: Dp = 36.dp) {
    BankLogo(
        bankName = "Blu",
        size = size,
        showContainer = true,
        containerColor = Color.White,
        borderColor = BluPrimary.copy(alpha = 0.24f),
        cornerRadius = size * 0.32f,
        iconPadding = size * 0.14f,
        contentDescription = "لوگوی بلوبانک",
        fallbackBankInfo = IranianBankDirectory.BLU_BANK
    )
}

@Composable
fun BluAccountHeroCard(
    meta: BluAccountMeta,
    totalTxCount: Int,
    currencyUnit: CurrencyUnit
) {
    val clipboard = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF3984E3), Color(0xFF1E58A8))
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.1f, size.height * 0.95f)
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = 55.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = 90.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = 125.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (meta.isEmpty) {
                    BankLogo(
                        bankName = "Blu",
                        size = 46.dp,
                        showContainer = true,
                        containerColor = Color.White.copy(alpha = 0.95f),
                        borderColor = Color.White.copy(alpha = 0.45f),
                        cornerRadius = 15.dp,
                        iconPadding = 7.dp,
                        contentDescription = "بلوبانک",
                        fallbackBankInfo = IranianBankDirectory.BLU_BANK
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = meta.avatarInitials,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        )
                    }
                }

                // Vertical Column (flex-col): Account Title + Status Badge + Branch Info
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = meta.owner,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.5.dp)
                                .clip(CircleShape)
                                .background(if (meta.isEmpty) Color(0xFFFCD34D) else BluMint)
                        )
                        Text(
                            text = if (meta.isEmpty) {
                                "منتظر فایل اکسل"
                            } else {
                                "${meta.fileName} (${PersianTextUtils.toPersianDigits(totalTxCount)} تراکنش)"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = if (meta.isEmpty) {
                            "فایل .xlsx خروجی صورت‌حساب بلو را بارگذاری کنید"
                        } else {
                            "شعبه: ${meta.branch} • افتتاح: ${PersianTextUtils.toPersianDigits(meta.openDate)}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp
                        ),
                        color = Color(0xFFDBEAFE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Sheba (IBAN) Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(15.dp))
                    .clickable(enabled = !meta.isEmpty && meta.sheba != "—") {
                        clipboard.setText(AnnotatedString(meta.sheba))
                    }
                    .padding(horizontal = 13.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "شماره شبا (IBAN)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color(0xFFDBEAFE)
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = meta.sheba,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!meta.isEmpty && meta.sheba != "—") {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "کپی شبا",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(16.dp)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.18f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroStatMiniCard(
                        label = "بازه کل فایل اکسل",
                        value = PersianTextUtils.toPersianDigits(meta.period),
                        valueColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatMiniCard(
                        label = "مانده ابتدای دوره",
                        value = if (meta.isEmpty) "—" else PersianTextUtils.formatMoney(meta.initialBalance, currencyUnit, true),
                        valueColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroStatMiniCard(
                        label = "مانده پایان دوره",
                        value = if (meta.isEmpty) "—" else PersianTextUtils.formatMoney(meta.finalBalance, currencyUnit, true),
                        valueColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatMiniCard(
                        label = "معدل موجودی دوره",
                        value = if (meta.isEmpty) "—" else PersianTextUtils.formatMoney(meta.avgBalance, currencyUnit, true),
                        valueColor = Color(0xFF6EE7B7),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatMiniCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(15.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Color(0xFFDBEAFE),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BluExcelDropZoneCard(
    meta: BluAccountMeta,
    totalTxCount: Int,
    isLoading: Boolean,
    statusNotice: String?,
    onPickExcelFile: () -> Unit,
    onLoadSampleDataset: () -> Unit,
    onClearFile: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(enabled = !isLoading) { onPickExcelFile() }
            .testTag("excel_dropzone_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = BluPrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.TableView,
                        contentDescription = null,
                        tint = BluPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Text(
                text = when {
                    isLoading -> "در حال پردازش فایل اکسل..."
                    statusNotice != null -> "خطا در شناسایی ساختار فایل"
                    !meta.isEmpty -> "فایل اکسل با موفقیت بارگذاری شد"
                    else -> "بارگذاری فایل اکسل بلوبانک"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = when {
                    isLoading -> "لطفاً چند لحظه صبر کنید..."
                    statusNotice != null -> statusNotice
                    !meta.isEmpty -> "${meta.fileName} — ${PersianTextUtils.toPersianDigits(totalTxCount)} تراکنش واقعی"
                    else -> "فایل .xlsx یا .csv خروجی اپلیکیشن بلو را انتخاب کنید (پردازش ۱۰۰٪ آفلاین روی گوشی شما)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    statusNotice != null -> BluRose
                    !meta.isEmpty -> BluMintDark
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPickExcelFile,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BluPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("select_excel_file_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (meta.isEmpty) "انتخاب فایل اکسل" else "تغییر فایل اکسل",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (meta.isEmpty) {
                    OutlinedButton(
                        onClick = onLoadSampleDataset,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        modifier = Modifier.testTag("load_sample_excel_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = BluMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "بارگذاری نمونه تستی",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BluMintDark
                        )
                    }
                } else {
                    Button(
                        onClick = onClearFile,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluRose.copy(alpha = 0.12f),
                            contentColor = BluRose
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        modifier = Modifier.testTag("remove_excel_file_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "حذف فایل",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
