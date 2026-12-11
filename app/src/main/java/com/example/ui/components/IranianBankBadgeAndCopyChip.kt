package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BankAccountNumberType
import com.example.data.ExtractedBankAccount
import com.example.data.IranianBankInfo
import com.example.data.IranianBankLogoShape
import com.example.data.PersianTextUtils
import com.example.ui.theme.BluMint
import com.example.ui.theme.BluMintDark
import com.example.ui.theme.BluPrimary
import kotlinx.coroutines.delay

/**
 * Crisp, custom-rendered vector emblem for Iranian banks.
 */
@Composable
fun IranianBankLogoIcon(
    bankInfo: IranianBankInfo?,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    if (bankInfo == null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.32f))
                .background(BluPrimary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = "بانک",
                tint = BluPrimary,
                modifier = Modifier.size(size * 0.62f)
            )
        }
        return
    }

    val primaryColor = Color(bankInfo.primaryColorHex)
    val secondaryColor = Color(bankInfo.secondaryColorHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.34f))
            .background(
                Brush.linearGradient(
                    colors = listOf(primaryColor, secondaryColor)
                )
            )
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(size * 0.34f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.64f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val strokeW = (w * 0.14f).coerceAtLeast(1.8f)

            when (bankInfo.logoShape) {
                IranianBankLogoShape.BLU -> {
                    val path = Path().apply {
                        moveTo(w * 0.28f, h * 0.16f)
                        lineTo(w * 0.28f, h * 0.65f)
                        cubicTo(w * 0.28f, h * 0.82f, w * 0.42f, h * 0.88f, w * 0.56f, h * 0.88f)
                        cubicTo(w * 0.72f, h * 0.88f, w * 0.82f, h * 0.75f, w * 0.82f, h * 0.60f)
                        cubicTo(w * 0.82f, h * 0.45f, w * 0.70f, h * 0.38f, w * 0.52f, h * 0.38f)
                        lineTo(w * 0.28f, h * 0.38f)
                    }
                    drawPath(path, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    drawCircle(Color(0xFF00BD92), radius = w * 0.11f, center = Offset(w * 0.76f, h * 0.22f))
                }

                IranianBankLogoShape.SAMAN -> {
                    // Saman 8-point geometric star / diamond
                    rotate(45f, Offset(cx, cy)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(w * 0.22f, h * 0.22f),
                            size = Size(w * 0.56f, h * 0.56f),
                            cornerRadius = CornerRadius(w * 0.08f),
                            style = Stroke(width = strokeW * 0.85f)
                        )
                    }
                    drawCircle(Color.White, radius = w * 0.14f, center = Offset(cx, cy))
                }

                IranianBankLogoShape.MELLI -> {
                    // Melli iconic arch dome + inner pillar
                    val arch = Path().apply {
                        moveTo(w * 0.20f, h * 0.82f)
                        lineTo(w * 0.20f, h * 0.45f)
                        cubicTo(w * 0.20f, h * 0.22f, w * 0.50f, h * 0.12f, w * 0.50f, h * 0.12f)
                        cubicTo(w * 0.50f, h * 0.12f, w * 0.80f, h * 0.22f, w * 0.80f, h * 0.45f)
                        lineTo(w * 0.80f, h * 0.82f)
                    }
                    drawPath(arch, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    drawCircle(Color(0xFFFDE68A), radius = w * 0.13f, center = Offset(cx, h * 0.54f))
                }

                IranianBankLogoShape.MELLAT -> {
                    // Mellat 3-flame / chevron crown
                    val flame = Path().apply {
                        moveTo(w * 0.50f, h * 0.14f)
                        lineTo(w * 0.82f, h * 0.55f)
                        lineTo(w * 0.50f, h * 0.86f)
                        lineTo(w * 0.18f, h * 0.55f)
                        close()
                    }
                    drawPath(flame, Color.White, style = Stroke(width = strokeW, join = StrokeJoin.Round))
                    drawCircle(Color(0xFFFDE047), radius = w * 0.13f, center = Offset(cx, cy))
                }

                IranianBankLogoShape.SADERAT -> {
                    // Saderat iconic double wing + center globe
                    drawCircle(Color.White, radius = w * 0.17f, center = Offset(cx, cy))
                    drawArc(
                        color = Color.White,
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(w * 0.10f, h * 0.16f),
                        size = Size(w * 0.80f, h * 0.68f),
                        style = Stroke(width = strokeW * 0.9f, cap = StrokeCap.Round)
                    )
                }

                IranianBankLogoShape.TEJARAT -> {
                    // Tejarat stylized T waves
                    drawArc(
                        color = Color.White,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.16f, h * 0.18f),
                        size = Size(w * 0.68f, h * 0.50f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(cx, h * 0.35f),
                        end = Offset(cx, h * 0.86f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }

                IranianBankLogoShape.SEPAH -> {
                    // Sepah interlocking coin rings
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.25f,
                        center = Offset(w * 0.38f, cy),
                        style = Stroke(width = strokeW * 0.85f)
                    )
                    drawCircle(
                        color = Color(0xFFFED7AA),
                        radius = w * 0.25f,
                        center = Offset(w * 0.62f, cy),
                        style = Stroke(width = strokeW * 0.85f)
                    )
                }

                IranianBankLogoShape.MASKAN -> {
                    // Maskan house roof & square
                    val roof = Path().apply {
                        moveTo(w * 0.14f, h * 0.52f)
                        lineTo(w * 0.50f, h * 0.16f)
                        lineTo(w * 0.86f, h * 0.52f)
                        lineTo(w * 0.72f, h * 0.52f)
                        lineTo(w * 0.72f, h * 0.84f)
                        lineTo(w * 0.28f, h * 0.84f)
                        lineTo(w * 0.28f, h * 0.52f)
                        close()
                    }
                    drawPath(roof, Color.White, style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round))
                }

                IranianBankLogoShape.KESHAVARZI -> {
                    // Keshavarzi wheat leaf / sprout
                    drawLine(
                        color = Color.White,
                        start = Offset(cx, h * 0.86f),
                        end = Offset(cx, h * 0.16f),
                        strokeWidth = strokeW * 0.9f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFDE047),
                        start = Offset(cx, h * 0.62f),
                        end = Offset(w * 0.80f, h * 0.36f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFDE047),
                        start = Offset(cx, h * 0.50f),
                        end = Offset(w * 0.20f, h * 0.26f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                }

                IranianBankLogoShape.PASARGAD -> {
                    // Pasargad lotus / twin columns
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.20f, h * 0.24f),
                        size = Size(w * 0.22f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.06f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.58f, h * 0.24f),
                        size = Size(w * 0.22f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.06f)
                    )
                    drawCircle(Color(0xFFFDE047), radius = w * 0.13f, center = Offset(cx, h * 0.24f))
                }

                IranianBankLogoShape.PARSIAN -> {
                    // Parsian lotus flower
                    drawCircle(Color.White, radius = w * 0.28f, center = Offset(cx, cy), style = Stroke(width = strokeW * 0.9f))
                    drawCircle(Color(0xFFFDE047), radius = w * 0.11f, center = Offset(cx, cy))
                }

                IranianBankLogoShape.AYANDEH,
                IranianBankLogoShape.SHAHR,
                IranianBankLogoShape.RESALAT,
                IranianBankLogoShape.MEHR_IRAN -> {
                    // Modern geometric diamond + dot
                    val dPath = Path().apply {
                        moveTo(cx, h * 0.12f)
                        lineTo(w * 0.88f, cy)
                        lineTo(cx, h * 0.88f)
                        lineTo(w * 0.12f, cy)
                        close()
                    }
                    drawPath(dPath, Color.White, style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round))
                    drawCircle(Color.White, radius = w * 0.12f, center = Offset(cx, cy))
                }

                else -> {
                    // Classic banking columns emblem
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.16f, h * 0.30f),
                        end = Offset(w * 0.50f, h * 0.14f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.50f, h * 0.14f),
                        end = Offset(w * 0.84f, h * 0.30f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                    for (xFactor in listOf(0.26f, 0.50f, 0.74f)) {
                        drawLine(
                            color = Color.White,
                            start = Offset(w * xFactor, h * 0.38f),
                            end = Offset(w * xFactor, h * 0.76f),
                            strokeWidth = strokeW * 0.8f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.16f, h * 0.84f),
                        end = Offset(w * 0.84f, h * 0.84f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Compact, sleek badge showing the bank logo + bank name (or account type).
 */
@Composable
fun IranianBankMiniBadge(
    bankInfo: IranianBankInfo,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(bankInfo.primaryColorHex)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(primaryColor.copy(alpha = 0.11f))
            .border(0.8.dp, primaryColor.copy(alpha = 0.30f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IranianBankLogoIcon(bankInfo = bankInfo, size = 15.dp)
        Text(
            text = bankInfo.shortNameFa,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            ),
            color = primaryColor,
            maxLines = 1
        )
    }
}

/**
 * Interactive one-tap copy chip for a detected Card Number, Sheba (IBAN), or Deposit Account Number,
 * featuring the detected Iranian bank logo, bank name, formatted number, and instant copy feedback.
 */
@Composable
fun CopyableBankAccountChip(
    account: ExtractedBankAccount,
    onCopiedToast: ((String) -> Unit)? = null,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var justCopied by remember { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    val bank = account.bankInfo
    val bankColor = if (bank != null) Color(bank.primaryColorHex) else BluPrimary

    val displayNumber = when (account.type) {
        BankAccountNumberType.CARD -> PersianTextUtils.toPersianDigits(account.formattedValue)
        BankAccountNumberType.SHEBA -> account.formattedValue
        BankAccountNumberType.DEPOSIT -> PersianTextUtils.toPersianDigits(account.formattedValue)
    }

    Surface(
        shape = RoundedCornerShape(if (compact) 12.dp else 14.dp),
        color = if (justCopied) {
            BluMint.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        },
        modifier = modifier
            .border(
                width = 1.dp,
                color = if (justCopied) BluMint else bankColor.copy(alpha = 0.28f),
                shape = RoundedCornerShape(if (compact) 12.dp else 14.dp)
            )
            .clickable {
                clipboard.setText(AnnotatedString(account.rawValue))
                justCopied = true
                val bankTitle = bank?.nameFa ?: ""
                onCopiedToast?.invoke(
                    "${account.typeLabelFa} ${if (bankTitle.isNotEmpty()) "($bankTitle) " else ""}کپی شد: ${account.rawValue}"
                )
            }
            .testTag("copy_account_chip_${account.rawValue}")
    ) {
        Row(
            modifier = Modifier
                .padding(
                    horizontal = if (compact) 10.dp else 12.dp,
                    vertical = if (compact) 7.dp else 9.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Bank Logo + Bank Name + Account Type Label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                IranianBankLogoIcon(
                    bankInfo = bank,
                    size = if (compact) 24.dp else 28.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = bank?.nameFa ?: account.typeLabelFa,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (bank != null) bankColor else MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (bank != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(bankColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = account.typeLabelFa,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = bankColor
                                )
                            }
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = displayNumber,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Copy Pill Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (justCopied) BluMint else bankColor.copy(alpha = 0.14f)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (justCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = "کپی شماره",
                    tint = if (justCopied) Color.White else bankColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (justCopied) "کپی شد" else "کپی",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = if (justCopied) Color.White else bankColor
                )
            }
        }
    }
}
