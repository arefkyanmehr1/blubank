package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

enum class BluFontChoice(val title: String, val subtitle: String) {
    IRANYEKAN_X("ایران‌یکان ایکس (IranYekanX)", "نقطه‌های گرد و استایل رسمی بلوبانک"),
    VAZIRMATN("وزیرمتن (Vazirmatn)", "فونت استاندارد و مدرن وب فارسی")
}

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_black, FontWeight.Black)
)

val IranYekanXFontFamily = FontFamily(
    Font(R.font.iranyekanx_regular, FontWeight.Normal),
    Font(R.font.iranyekanx_medium, FontWeight.Medium),
    Font(R.font.iranyekanx_semibold, FontWeight.SemiBold),
    Font(R.font.iranyekanx_bold, FontWeight.Bold),
    Font(R.font.iranyekanx_extrabold, FontWeight.ExtraBold),
    Font(R.font.iranyekanx_black, FontWeight.Black)
)

private val PersianPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val PersianLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

fun buildBluTypography(fontChoice: BluFontChoice): Typography {
    val activeFamily = when (fontChoice) {
        BluFontChoice.IRANYEKAN_X -> IranYekanXFontFamily
        BluFontChoice.VAZIRMATN -> VazirmatnFontFamily
    }

    fun style(weight: FontWeight, sizeSp: Float, lineHeightSp: Float) = TextStyle(
        fontFamily = activeFamily,
        fontWeight = weight,
        fontSize = sizeSp.sp,
        lineHeight = lineHeightSp.sp,
        platformStyle = PersianPlatformStyle,
        lineHeightStyle = PersianLineHeightStyle
    )

    return Typography(
        displayLarge = style(FontWeight.Black, 28f, 38f),
        headlineLarge = style(FontWeight.Black, 22f, 31f),
        headlineMedium = style(FontWeight.ExtraBold, 18.5f, 27f),
        titleLarge = style(FontWeight.ExtraBold, 16.5f, 24f),
        titleMedium = style(FontWeight.Bold, 14.5f, 22f),
        titleSmall = style(FontWeight.Bold, 13f, 20f),
        bodyLarge = style(FontWeight.Medium, 13.5f, 22f),
        bodyMedium = style(FontWeight.Normal, 12.5f, 20f),
        bodySmall = style(FontWeight.Normal, 11.5f, 18f),
        labelLarge = style(FontWeight.Bold, 12.5f, 18f),
        labelMedium = style(FontWeight.Bold, 11.5f, 17f),
        labelSmall = style(FontWeight.SemiBold, 10.5f, 15f)
    )
}
