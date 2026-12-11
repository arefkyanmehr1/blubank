package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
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
import com.example.data.PersianTextUtils
import com.example.ui.theme.BluMint
import com.example.ui.theme.BluPrimary
import kotlinx.coroutines.delay

/**
 * Renders the real Iranian bank SVG logo via BankLogo (jsDelivr CDN + Coil SVG),
 * with a clean Material icon placeholder if the bank is unknown.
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
                .clip(RoundedCornerShape(size * 0.30f))
                .background(BluPrimary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = "بانک",
                tint = BluPrimary,
                modifier = Modifier.size(size * 0.60f)
            )
        }
        return
    }

    val primaryColor = Color(bankInfo.primaryColorHex)
    BankLogo(
        bankName = bankInfo.svgName,
        size = size,
        modifier = modifier,
        showContainer = true,
        containerColor = Color.White,
        borderColor = primaryColor.copy(alpha = 0.25f),
        cornerRadius = size * 0.30f,
        iconPadding = (size * 0.13f).coerceAtLeast(1.5.dp),
        contentDescription = bankInfo.nameFa,
        fallbackBankInfo = bankInfo
    )
}

/**
 * Compact, sleek badge showing the real bank SVG logo + bank short name.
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
            .background(primaryColor.copy(alpha = 0.10f))
            .border(0.8.dp, primaryColor.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        BankLogo(
            bankName = bankInfo.svgName,
            size = 16.dp,
            showContainer = true,
            containerColor = Color.White,
            borderColor = primaryColor.copy(alpha = 0.20f),
            cornerRadius = 5.dp,
            iconPadding = 1.5.dp,
            contentDescription = bankInfo.nameFa,
            fallbackBankInfo = bankInfo
        )
        Text(
            text = bankInfo.shortNameFa,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            ),
            color = primaryColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Interactive one-tap copy chip for a detected Card Number, Sheba (IBAN), or Deposit Account Number,
 * featuring the real Iranian bank SVG logo, bank name, formatted number, and instant copy feedback.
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

    val displayNumber = remember(account.type, account.formattedValue) {
        when (account.type) {
            BankAccountNumberType.CARD -> PersianTextUtils.toPersianDigits(account.formattedValue)
            BankAccountNumberType.SHEBA -> account.formattedValue
            BankAccountNumberType.DEPOSIT -> PersianTextUtils.toPersianDigits(account.formattedValue)
        }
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
                color = if (justCopied) BluMint else bankColor.copy(alpha = 0.26f),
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
                    size = if (compact) 26.dp else 30.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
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
                                    color = bankColor,
                                    maxLines = 1,
                                    softWrap = false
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
                                letterSpacing = 0.4.sp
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
