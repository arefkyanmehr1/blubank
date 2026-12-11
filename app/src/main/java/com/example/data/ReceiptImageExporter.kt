package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object ReceiptImageExporter {

    private fun loadTypefaces(context: Context): Pair<Typeface, Typeface> {
        val regular = runCatching {
            ResourcesCompat.getFont(context, R.font.iranyekanx_regular)
        }.getOrNull() ?: Typeface.DEFAULT

        val bold = runCatching {
            ResourcesCompat.getFont(context, R.font.iranyekanx_extrabold)
        }.getOrNull() ?: Typeface.DEFAULT_BOLD

        return regular to bold
    }

    /**
     * Renders a single BluBank transaction receipt as a high-resolution PNG Bitmap.
     */
    fun renderSingleReceiptBitmap(
        context: Context,
        tx: EnrichedTransaction,
        ownerName: String,
        unit: CurrencyUnit
    ): Bitmap {
        val (tfRegular, tfBold) = loadTypefaces(context)
        val width = 1080
        val pad = 54f
        val contentWidth = (width - pad * 2).toInt()

        val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfRegular
            textSize = 27f
            color = Color.parseColor("#334155")
        }
        val descLayout = createStaticLayout(tx.desc, descPaint, (contentWidth - 64).coerceAtLeast(200))
        val descBoxHeight = max(110, descLayout.height + 52)
        val extraAccountRowsHeight = tx.extractedAccounts.size * 66

        val totalHeight = 980 + extraAccountRowsHeight + descBoxHeight
        val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Outer soft background
        canvas.drawColor(Color.parseColor("#EDF4FC"))

        // Card container with shadow
        val cardRect = RectF(32f, 32f, width - 32f, totalHeight - 32f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            setShadowLayer(18f, 0f, 8f, Color.argb(28, 37, 48, 53))
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardPaint)

        // Header Blue Gradient Banner
        val headerHeight = 220f
        val headerRect = RectF(32f, 32f, width - 32f, 32f + headerHeight)
        val headerPath = Path().apply {
            addRoundRect(
                headerRect,
                floatArrayOf(44f, 44f, 44f, 44f, 0f, 0f, 0f, 0f),
                Path.Direction.CW
            )
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                32f, 32f, width - 32f, 32f + headerHeight,
                Color.parseColor("#3984E3"),
                Color.parseColor("#1E58A8"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(headerPath, headerPaint)

        // Header decorative circle
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(110f, 140f, 70f, circlePaint)
        canvas.drawCircle(110f, 140f, 105f, circlePaint)

        // Brand badge on right
        val badgeRect = RectF(width - 170f, 76f, width - 82f, 164f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 255, 255)
        }
        canvas.drawRoundRect(badgeRect, 26f, 26f, badgePaint)

        val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 46f
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ب", badgeRect.centerX(), badgeRect.centerY() + 16f, badgeTextPaint)

        // Header Title & Date (Right-aligned)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 40f
            color = Color.WHITE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("رسید تراکنش بلوبانک", width - 200f, 118f, titlePaint)

        val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfRegular
            textSize = 28f
            color = Color.parseColor("#DBEAFE")
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "${tx.type} • ${PersianTextUtils.toPersianDigits(tx.date)}",
            width - 200f,
            165f,
            subHeaderPaint
        )

        var y = 32f + headerHeight + 52f

        // Success Pill centered
        val pillWidth = 340f
        val pillRect = RectF((width - pillWidth) / 2f, y, (width + pillWidth) / 2f, y + 60f)
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6F8F3")
        }
        canvas.drawRoundRect(pillRect, 30f, 30f, pillBgPaint)

        val pillTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 26f
            color = Color.parseColor("#009975")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✓ تراکنش موفق بانکی", width / 2f, y + 40f, pillTextPaint)

        y += 105f

        // Amount Label & Big Amount
        val isDep = tx.deposit > 0L
        val amt = if (isDep) tx.deposit else tx.withdraw
        val sign = if (isDep) "+" else "-"
        val amountColor = if (isDep) Color.parseColor("#00BD92") else Color.parseColor("#F43F5E")

        val amtLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfRegular
            textSize = 27f
            color = Color.parseColor("#6E8295")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            if (isDep) "مبلغ واریز به حساب" else "مبلغ برداشت از حساب",
            width / 2f,
            y,
            amtLabelPaint
        )

        y += 66f
        val amtValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 54f
            color = amountColor
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "$sign${PersianTextUtils.formatMoney(amt, unit, includeUnit = true)}",
            width / 2f,
            y,
            amtValuePaint
        )

        y += 45f
        // Dashed Divider
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            pathEffect = DashPathEffect(floatArrayOf(12f, 10f), 0f)
        }
        canvas.drawLine(80f, y, width - 80f, y, dividerPaint)

        y += 58f

        // Key-Value Rows
        fun drawRow(label: String, value: String, valColor: Int = Color.parseColor("#253035")) {
            val lblPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfRegular
                textSize = 29f
                color = Color.parseColor("#6E8295")
                textAlign = Paint.Align.RIGHT
            }
            val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfBold
                textSize = 30f
                color = valColor
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(label, width - 84f, y, lblPaint)
            val displayVal = if (value.length > 36) value.take(36) + "…" else value
            canvas.drawText(displayVal, 84f, y, valPaint)
            y += 66f
        }

        drawRow("صاحب حساب:", ownerName)
        drawRow("طرف حساب / مقصد:", tx.entity)
        tx.extractedAccounts.forEach { acc ->
            val bankPart = acc.bankInfo?.let { " (${it.nameFa})" } ?: ""
            drawRow("${acc.typeLabelFa}$bankPart:", acc.formattedValue)
        }
        drawRow("شماره سند بانکی:", PersianTextUtils.toPersianDigits(tx.doc))
        drawRow(
            "مانده پس از تراکنش:",
            PersianTextUtils.formatMoney(tx.balance, unit, includeUnit = true),
            Color.parseColor("#3984E3")
        )

        y += 12f
        val descTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 27f
            color = Color.parseColor("#6E8295")
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("شرح کامل سند بانک:", width - 84f, y, descTitlePaint)

        y += 24f
        val descBoxRect = RectF(80f, y, width - 80f, y + descBoxHeight)
        val descBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F2F5F6")
        }
        canvas.drawRoundRect(descBoxRect, 24f, 24f, descBoxPaint)

        canvas.save()
        canvas.translate(112f, y + 24f)
        descLayout.draw(canvas)
        canvas.restore()

        // Footer watermark
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 23f
            color = Color.parseColor("#94A3B8")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "صادر شده توسط دستیار هوشمند مالی بلوبانک (بلو ایجنت)",
            width / 2f,
            totalHeight - 60f,
            footerPaint
        )

        return bitmap
    }

    /**
     * Renders a batch report of transactions into a tall high-resolution PNG image.
     */
    fun renderBatchReceiptsBitmap(
        context: Context,
        title: String,
        subtitle: String,
        meta: BluAccountMeta,
        transactions: List<EnrichedTransaction>,
        unit: CurrencyUnit
    ): Bitmap {
        val (tfRegular, tfBold) = loadTypefaces(context)
        val listToRender = transactions.take(30) // Cap image height to prevent OOM while keeping high quality
        val width = 1080
        val itemHeight = 250
        val headerHeight = 310
        val footerHeight = 90
        val totalHeight = headerHeight + (listToRender.size * itemHeight) + footerHeight

        val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#F2F5F6"))

        // Top Header Card
        val topRect = RectF(28f, 28f, width - 28f, 285f)
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                28f, 28f, width - 28f, 285f,
                Color.parseColor("#3984E3"),
                Color.parseColor("#1E58A8"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(topRect, 34f, 34f, topPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 36f
            color = Color.WHITE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(title, width - 64f, 95f, titlePaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfRegular
            textSize = 25f
            color = Color.parseColor("#DBEAFE")
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(subtitle, width - 64f, 140f, subPaint)

        val totalDep = transactions.sumOf { it.deposit }
        val totalWit = transactions.sumOf { it.withdraw }

        val sumStripRect = RectF(56f, 175f, width - 56f, 258f)
        val sumStripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, 255, 255, 255)
        }
        canvas.drawRoundRect(sumStripRect, 20f, 20f, sumStripPaint)

        val sumTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 25f
            color = Color.WHITE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "جمع پرداختی: ${PersianTextUtils.formatMoney(totalWit, unit, true)}   |   جمع دریافتی: ${PersianTextUtils.formatMoney(totalDep, unit, true)}",
            width - 84f,
            226f,
            sumTextPaint
        )

        var y = 310f
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CEE1F8")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        listToRender.forEach { tx ->
            val rect = RectF(28f, y, width - 28f, y + itemHeight - 18f)
            canvas.drawRoundRect(rect, 26f, 26f, cardBgPaint)
            canvas.drawRoundRect(rect, 26f, 26f, cardBorderPaint)

            val isDep = tx.deposit > 0L
            val amt = if (isDep) tx.deposit else tx.withdraw
            val sign = if (isDep) "+" else "-"
            val amtColor = if (isDep) Color.parseColor("#00BD92") else Color.parseColor("#F43F5E")

            // Row 1: Type + Date on Right, Amount on Left
            val row1RightPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfBold
                textSize = 29f
                color = Color.parseColor("#253035")
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(tx.entity, width - 60f, y + 58f, row1RightPaint)

            val amtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfBold
                textSize = 32f
                color = amtColor
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(
                "$sign${PersianTextUtils.formatMoney(amt, unit, true)}",
                60f,
                y + 58f,
                amtPaint
            )

            // Row 2: Type + Date + Doc + Balance
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfRegular
                textSize = 24f
                color = Color.parseColor("#6E8295")
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(
                "${tx.type} • تاریخ: ${PersianTextUtils.toPersianDigits(tx.date)} • سند: ${PersianTextUtils.toPersianDigits(tx.doc)}",
                width - 60f,
                y + 110f,
                metaPaint
            )

            val balPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfBold
                textSize = 23f
                color = Color.parseColor("#3984E3")
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(
                "مانده: ${PersianTextUtils.formatMoney(tx.balance, unit, true)}",
                60f,
                y + 110f,
                balPaint
            )

            // Row 3: Short description
            val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tfRegular
                textSize = 23f
                color = Color.parseColor("#475569")
                textAlign = Paint.Align.RIGHT
            }
            val shortDesc = if (tx.desc.length > 72) tx.desc.take(72) + "…" else tx.desc
            canvas.drawText(shortDesc, width - 60f, y + 175f, descPaint)

            y += itemHeight
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tfBold
            textSize = 23f
            color = Color.parseColor("#6E8295")
            textAlign = Paint.Align.CENTER
        }
        val extraNote = if (transactions.size > listToRender.size) {
            " (نمایش ۳۰ رسید اول از ${PersianTextUtils.toPersianDigits(transactions.size)} رسید)"
        } else ""
        canvas.drawText(
            "گزارش تصویری بلوبانک • صاحب حساب: ${meta.owner}$extraNote",
            width / 2f,
            totalHeight - 34f,
            footerPaint
        )

        return bitmap
    }

    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "${fileNamePrefix}_${System.currentTimeMillis()}.png"
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BluAgent")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: throw IllegalStateException("خطا در ایجاد فایل تصویر در گالری")

            resolver.openOutputStream(imageUri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(imageUri, contentValues, null, null)
            }
            "تصویر رسید با کیفیت بالا در گالری (پوشه BluAgent) ذخیره شد"
        }
    }

    suspend fun shareBitmapImage(
        context: Context,
        bitmap: Bitmap,
        title: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheDir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val file = File(cacheDir, "blubank_receipt_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, title)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری تصویر رسید بلوبانک"))
            }
        }
    }

    private fun createStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(6f, 1.15f)
                .setIncludePad(false)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, width, Layout.Alignment.ALIGN_NORMAL, 1.15f, 6f, false)
        }
    }
}
