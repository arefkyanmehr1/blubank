package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.IranianBankDirectory
import com.example.data.IranianBankInfo
import com.example.ui.theme.BluPrimary
import java.io.File

/**
 * Shared Coil ImageLoader pre-configured with SvgDecoder, memory cache, and disk cache
 * so Iranian bank SVG logos load once and render smoothly at 60/120fps in LazyColumns.
 */
object BankSvgImageLoader {
    @Volatile
    private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        return instance ?: synchronized(this) {
            instance ?: ImageLoader.Builder(context.applicationContext)
                .components {
                    add(SvgDecoder.Factory())
                }
                .memoryCache {
                    MemoryCache.Builder(context.applicationContext)
                        .maxSizePercent(0.20)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(context.applicationContext.cacheDir, "bank_svg_cache"))
                        .maxSizeBytes(32L * 1024L * 1024L)
                        .build()
                }
                .respectCacheHeaders(false)
                .crossfade(120)
                .build()
                .also { instance = it }
        }
    }
}

/**
 * Displays the official SVG logo for any Iranian bank from the jsDelivr CDN:
 * https://cdn.jsdelivr.net/gh/zegond/logos-per-banks@master/SVG%20Assets/{BankName}.svg
 *
 * Supported bank names:
 * Ayandeh, Blu, Caspian, Dey, EghtesadNovin, Gardeshgari, Ghavamin, Hekmat,
 * IranZamin, Karafarin, Keshavarzi, Khavarmianeh, Kosar, Markazi, Maskan,
 * MehrEghtesad, MehrIran, Melal, Mellat, Melli, Noor, Parsian, Pasargad,
 * PostBank, Refah, Resalat, Saderat, Saman, SanatMadan, Sarmayeh, Sepah,
 * Shahr, Sina, Tejarat, ToseeSaderat, ToseeTaavon
 */
@Composable
fun BankLogo(
    bankName: String,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
    showContainer: Boolean = true,
    containerColor: Color = Color.White,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
    cornerRadius: Dp = size * 0.30f,
    iconPadding: Dp = size * 0.14f,
    contentDescription: String? = null,
    fallbackBankInfo: IranianBankInfo? = null
) {
    val context = LocalContext.current
    val resolvedName = remember(bankName) { IranianBankDirectory.resolveSvgFileName(bankName) }
    val bankMeta = remember(resolvedName, fallbackBankInfo) {
        fallbackBankInfo ?: IranianBankDirectory.findBySvgName(resolvedName)
    }
    val svgUrl = remember(resolvedName) {
        IranianBankDirectory.getSvgLogoUrl(resolvedName)
    }
    val imageLoader = remember(context) { BankSvgImageLoader.get(context) }

    val imageRequest = remember(context, svgUrl) {
        ImageRequest.Builder(context)
            .data(svgUrl)
            .diskCacheKey(svgUrl)
            .memoryCacheKey(svgUrl)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(120)
            .build()
    }

    val painter = rememberAsyncImagePainter(
        model = imageRequest,
        imageLoader = imageLoader
    )
    val painterState = painter.state

    val shape = RoundedCornerShape(cornerRadius)
    val containerModifier = if (showContainer) {
        modifier
            .size(size)
            .clip(shape)
            .background(containerColor)
            .border(0.75.dp, borderColor, shape)
            .testTag("bank_logo_$resolvedName")
    } else {
        modifier
            .size(size)
            .testTag("bank_logo_$resolvedName")
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        if (painterState is AsyncImagePainter.State.Error || painterState is AsyncImagePainter.State.Empty) {
            BankLogoFallbackBadge(
                bankInfo = bankMeta,
                size = size,
                cornerRadius = cornerRadius
            )
        } else {
            Image(
                painter = painter,
                contentDescription = contentDescription ?: bankMeta?.nameFa ?: resolvedName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (showContainer) iconPadding else 0.dp)
            )

            if (painterState is AsyncImagePainter.State.Loading) {
                BankLogoFallbackBadge(
                    bankInfo = bankMeta,
                    size = size,
                    cornerRadius = cornerRadius,
                    alpha = 0.25f
                )
            }
        }
    }
}

@Composable
private fun BankLogoFallbackBadge(
    bankInfo: IranianBankInfo?,
    size: Dp,
    cornerRadius: Dp,
    alpha: Float = 1f
) {
    if (bankInfo == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius))
                .background(BluPrimary.copy(alpha = 0.14f * alpha)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = "بانک",
                tint = BluPrimary.copy(alpha = alpha),
                modifier = Modifier.size(size * 0.56f)
            )
        }
        return
    }

    val primaryColor = Color(bankInfo.primaryColorHex).copy(alpha = alpha)
    val secondaryColor = Color(bankInfo.secondaryColorHex).copy(alpha = alpha)
    val initialText = bankInfo.shortNameFa.take(1).ifBlank { "ب" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(listOf(primaryColor, secondaryColor))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initialText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = (size.value * 0.42f).coerceIn(8f, 16f).sp,
                color = Color.White.copy(alpha = alpha)
            ),
            maxLines = 1
        )
    }
}
