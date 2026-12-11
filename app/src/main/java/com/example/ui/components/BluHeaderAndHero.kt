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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BluAccountMeta
import com.example.data.CurrencyUnit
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
                    .height(56.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Logo + Active Screen Title + Subtle Status Dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BluLogoBox(size = 34.dp)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = currentTabTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasLoadedFile) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(BluMint)
                            )
                        }
                    }
                }

                // Minimal Right Action Cluster: [Toman/Rial Single-Tap Pill] + [AI Key Status] + [Menu]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isToman = currencyUnit == CurrencyUnit.TOMAN
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier
                            .height(34.dp)
                            .clickable {
                                onCurrencyUnitChange(
                                    if (isToman) CurrencyUnit.RIAL else CurrencyUnit.TOMAN
                                )
                            }
                            .testTag("unit_toman_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currencyUnit.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BluPrimary
                                )
                            )
                        }
                    }

                    // Gemini API Key Button with Status Dot
                    Box(modifier = Modifier.size(34.dp)) {
                        IconButton(
                            onClick = onOpenApiSettings,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(11.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                .testTag("header_api_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "تنظیمات API جمنای",
                                tint = BluPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = (-1).dp, y = 1.dp)
                                .clip(CircleShape)
                                .background(if (hasValidApiKey) BluMint else BluAmber)
                                .border(1.2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }

                    // Clean Dropdown Overflow Menu for Secondary Actions
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                .testTag("header_more_menu_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "منوی ابزارها",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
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
fun BluLogoBox(size: androidx.compose.ui.unit.Dp = 36.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.34f))
            .background(
                Brush.linearGradient(
                    colors = listOf(BluPrimary, BluDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.34f, h * 0.22f)
                lineTo(w * 0.34f, h * 0.62f)
                cubicTo(
                    w * 0.34f, h * 0.75f,
                    w * 0.44f, h * 0.82f,
                    w * 0.56f, h * 0.82f
                )
                cubicTo(
                    w * 0.68f, h * 0.82f,
                    w * 0.76f, h * 0.72f,
                    w * 0.76f, h * 0.60f
                )
                cubicTo(
                    w * 0.76f, h * 0.48f,
                    w * 0.68f, h * 0.42f,
                    w * 0.54f, h * 0.42f
                )
                lineTo(w * 0.34f, h * 0.42f)
            }
            drawPath(
                path = path,
                color = Color.White,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = BluMint,
                radius = 2.2.dp.toPx(),
                center = Offset(w * 0.74f, h * 0.26f)
            )
        }
    }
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.20f))
                        .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = meta.avatarInitials,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = meta.owner,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.20f))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (meta.isEmpty) Color(0xFFFCD34D) else BluMint)
                        )
                        Text(
                            text = if (meta.isEmpty) {
                                "بدون فایل بارگذاری‌شده"
                            } else {
                                "${meta.fileName} (${PersianTextUtils.toPersianDigits(totalTxCount)} تراکنش)"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = if (meta.isEmpty) {
                            "لطفاً فایل .xlsx خروجی صورت‌حساب بلو را بارگذاری کنید"
                        } else {
                            "شعبه: ${meta.branch} • افتتاح: ${PersianTextUtils.toPersianDigits(meta.openDate)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                }
            }

            // Sheba (IBAN) Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                    .clickable(enabled = !meta.isEmpty && meta.sheba != "—") {
                        clipboard.setText(AnnotatedString(meta.sheba))
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "شماره شبا (IBAN)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFDBEAFE)
                    )
                    Text(
                        text = meta.sheba,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
                if (!meta.isEmpty && meta.sheba != "—") {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "کپی شبا",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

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
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFDBEAFE)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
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
