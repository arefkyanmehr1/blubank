package com.example.data

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

object ReceiptPrintHelper {

    fun printTransactionsReport(
        context: Context,
        title: String,
        subtitle: String,
        meta: BluAccountMeta,
        transactions: List<EnrichedTransaction>,
        unit: CurrencyUnit
    ) {
        if (transactions.isEmpty()) return

        val listToRender = transactions.take(30)
        val totalDep = listToRender.sumOf { it.deposit }
        val totalWit = listToRender.sumOf { it.withdraw }

        val cardsHtml = listToRender.joinToString("\n") { tx ->
            val isDep = tx.deposit > 0
            val amt = if (isDep) tx.deposit else tx.withdraw
            val sign = if (isDep) "+" else "-"
            val color = if (isDep) "#00BD92" else "#F43F5E"
            val flowLabel = if (isDep) "واریز به حساب" else "برداشت از حساب"

            """
            <div class="receipt-card">
              <div class="card-header">
                <div class="header-right">
                  <span class="badge-b">ب</span>
                  <span class="tx-type">${escapeHtml(tx.type)}</span>
                </div>
                <span class="tx-date" dir="ltr">${PersianTextUtils.toPersianDigits(tx.date)}</span>
              </div>
              <div class="card-body">
                <div class="amount-box">
                  <div class="amount-label">$flowLabel</div>
                  <div class="amount-val" style="color: $color;">$sign${PersianTextUtils.formatMoney(amt, unit, includeUnit = true)}</div>
                </div>
                <div class="row-line">
                  <span class="lbl">صاحب حساب:</span>
                  <span class="val">${escapeHtml(meta.owner)}</span>
                </div>
                <div class="row-line">
                  <span class="lbl">طرف حساب / مقصد:</span>
                  <span class="val">${escapeHtml(tx.entity)}</span>
                </div>
                <div class="row-line">
                  <span class="lbl">شماره سند:</span>
                  <span class="val">${PersianTextUtils.toPersianDigits(tx.doc)}</span>
                </div>
                <div class="row-line">
                  <span class="lbl">مانده پس از تراکنش:</span>
                  <span class="val" style="color: #3984e3;">${PersianTextUtils.formatMoney(tx.balance, unit, includeUnit = true)}</span>
                </div>
                <div class="desc-box">${escapeHtml(tx.desc)}</div>
              </div>
            </div>
            """.trimIndent()
        }

        val fullHtml = """
        <!DOCTYPE html>
        <html lang="fa" dir="rtl">
        <head>
          <meta charset="UTF-8" />
          <style>
            * { box-sizing: border-box; font-family: Tahoma, sans-serif; }
            body { direction: rtl; margin: 0; padding: 16px; color: #253035; background: #ffffff; }
            .top-bar { border-bottom: 2px solid #3984e3; padding-bottom: 10px; margin-bottom: 14px; display: flex; justify-content: space-between; align-items: center; }
            .top-title { margin: 0; font-size: 16px; font-weight: bold; color: #253035; }
            .top-sub { margin: 4px 0 0; font-size: 11px; color: #6E8295; }
            .brand { font-weight: 900; color: #3984e3; font-size: 18px; }
            .summary-bar { background: #EDF4FC; border: 1px solid #CEE1F8; padding: 10px 14px; border-radius: 10px; margin-bottom: 14px; font-size: 12px; display: flex; justify-content: space-between; flex-wrap: wrap; gap: 10px; }
            .grid { display: grid; grid-template-columns: ${if (transactions.size == 1) "1fr" else "repeat(2, 1fr)"}; gap: 12px; }
            .receipt-card { border: 1.5px solid #CEE1F8; border-radius: 14px; overflow: hidden; page-break-inside: avoid; break-inside: avoid; background: #fff; }
            .card-header { background: #EDF4FC; padding: 8px 12px; border-bottom: 1px solid #CEE1F8; display: flex; justify-content: space-between; align-items: center; }
            .header-right { display: flex; align-items: center; gap: 6px; }
            .badge-b { width: 22px; height: 22px; border-radius: 6px; background: #3984e3; color: #fff; display: inline-flex; align-items: center; justify-content: center; font-weight: bold; font-size: 12px; }
            .tx-type { font-weight: bold; font-size: 12px; }
            .tx-date { font-size: 11px; color: #6E8295; font-family: monospace; }
            .card-body { padding: 12px; font-size: 11.5px; }
            .amount-box { text-align: center; padding-bottom: 8px; margin-bottom: 8px; border-bottom: 1px dashed #E4EAEC; }
            .amount-label { font-size: 10px; color: #6E8295; }
            .amount-val { font-size: 16px; font-weight: bold; margin-top: 2px; }
            .row-line { display: flex; justify-content: space-between; margin-bottom: 5px; gap: 8px; }
            .lbl { color: #6E8295; }
            .val { font-weight: bold; text-align: left; }
            .desc-box { margin-top: 8px; background: #F2F5F6; padding: 8px; border-radius: 8px; font-size: 10.5px; color: #475569; line-height: 1.6; }
          </style>
        </head>
        <body>
          <div class="top-bar">
            <div>
              <h2 class="top-title">${escapeHtml(title)}</h2>
              <p class="top-sub">${escapeHtml(subtitle)}</p>
            </div>
            <div class="brand">بلوبانک</div>
          </div>
          <div class="summary-bar">
            <span>تعداد رسیدها: <strong style="color:#3984e3;">${PersianTextUtils.toPersianDigits(transactions.size)} عدد</strong></span>
            <span>جمع پرداختی (برداشت): <strong style="color:#F43F5E;">${PersianTextUtils.formatMoney(totalWit, unit, includeUnit = true)}</strong></span>
            <span>جمع دریافتی (واریز): <strong style="color:#00BD92;">${PersianTextUtils.formatMoney(totalDep, unit, includeUnit = true)}</strong></span>
            <span>واحد: <strong>${unit.label}</strong></span>
          </div>
          <div class="grid">
            $cardsHtml
          </div>
        </body>
        </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "BluBank_Receipts_${System.currentTimeMillis()}"
                val printAdapter = view.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    printAdapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, fullHtml, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
