package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

object GeminiRestClient {

    private const val MAX_RATE_LIMIT_RETRIES = 3

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(35, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(35, TimeUnit.SECONDS)
        .build()

    fun buildFullContextForGemini(
        meta: BluAccountMeta,
        filteredTransactions: List<EnrichedTransaction>,
        selectedStartDate: String,
        selectedEndDate: String,
        currencyUnit: CurrencyUnit
    ): String {
        var totalDep = 0L
        var totalWit = 0L

        data class StatItem(var name: String, var dep: Long = 0L, var wit: Long = 0L, var count: Int = 0)

        val byEntity = mutableMapOf<String, StatItem>()
        val byType = mutableMapOf<String, StatItem>()
        val byMonth = mutableMapOf<String, StatItem>()

        filteredTransactions.forEach { tx ->
            totalDep += tx.deposit
            totalWit += tx.withdraw

            val tStat = byType.getOrPut(tx.type) { StatItem(name = tx.type) }
            tStat.dep += tx.deposit
            tStat.wit += tx.withdraw
            tStat.count++

            val eKey = tx.personKey.ifEmpty { tx.entity }
            val eStat = byEntity.getOrPut(eKey) { StatItem(name = tx.entity) }
            eStat.dep += tx.deposit
            eStat.wit += tx.withdraw
            eStat.count++

            val ym = tx.dateOnly.take(7).ifEmpty { "نامشخص" }
            val mStat = byMonth.getOrPut(ym) { StatItem(name = ym) }
            mStat.dep += tx.deposit
            mStat.wit += tx.withdraw
            mStat.count++
        }

        val unitName = currencyUnit.label
        val div = currencyUnit.divisor.toDouble()
        val nf = NumberFormat.getNumberInstance(Locale.US)

        fun fmt(rial: Long): String = nf.format((rial / div).roundToLong())

        val entityLines = byEntity.values
            .sortedByDescending { it.dep + it.wit }
            .joinToString("\n") { st ->
                "- ${st.name}: واریز=${fmt(st.dep)} $unitName | برداشت=${fmt(st.wit)} $unitName (${st.count} بار)"
            }

        val typeLines = byType.values
            .sortedByDescending { it.dep + it.wit }
            .joinToString("\n") { st ->
                "- ${st.name}: واریز=${fmt(st.dep)} | برداشت=${fmt(st.wit)} (${st.count} تراکنش)"
            }

        val monthLines = byMonth.entries
            .sortedBy { it.key }
            .joinToString("\n") { (ym, st) ->
                "- ماه $ym: واریز=${fmt(st.dep)} $unitName | برداشت=${fmt(st.wit)} $unitName (${st.count} تراکنش)"
            }

        val maxDetailedRows = 1500
        val detailedSlice = filteredTransactions.take(maxDetailedRows)
        val txCompactList = detailedSlice.joinToString("\n") { tx ->
            "${tx.date} | ${tx.type} | ${tx.entity} | +${(tx.deposit / div).roundToLong()} | -${(tx.withdraw / div).roundToLong()} | مانده:${(tx.balance / div).roundToLong()}"
        }

        return """تو دستیار هوشمند مالی بلوبانک (BluBank) هستی و به زبان فارسی روان، دقیق و دوستانه پاسخ می‌دهی.
قانون بسیار مهم در نوشتن مبالغ: تمام اعدادی که در ادامه می‌بینی بر حسب «$unitName» هستند. هر وقت مبلغی را در پاسخ خودت می‌نویسی، حتماً معادل حروفی آن را هم در پرانتز بنویس تا کاربر دچار خطای دید نشود. هرگز هزار تومان را به اشتباه میلیون تومان ننویس!

اطلاعات صاحب حساب: ${meta.owner} | شبا: ${meta.sheba} | معدل کل صورت‌حساب: ${fmt(meta.avgBalance)} $unitName.
بازه زمانی انتخاب‌شده کاربر: از $selectedStartDate تا $selectedEndDate (شامل ${filteredTransactions.size} تراکنش).
مجموع کل واریزی‌های بازه: ${fmt(totalDep)} $unitName (${PersianTextUtils.formatShortWords(totalDep, currencyUnit)})
مجموع کل برداشت‌های بازه: ${fmt(totalWit)} $unitName (${PersianTextUtils.formatShortWords(totalWit, currencyUnit)})
تراز خالص بازه: ${fmt(totalDep - totalWit)} $unitName

گردش مالی به تفکیک هر ماه در این بازه:
$monthLines

خلاصه بر اساس نوع تراکنش:
$typeLines

خلاصه تجمیعی به تفکیک تک‌تک افراد و طرف‌حساب‌ها در کل این بازه:
$entityLines

فهرست ریز تراکنش‌ها (${detailedSlice.size} مورد از ${filteredTransactions.size} تراکنش - واحد: $unitName):
$txCompactList"""
    }

    suspend fun sendChatRequest(
        apiKey: String,
        systemContext: String,
        conversationHistory: List<Pair<String, String>> // role ("user" or "model") to text
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanKey = apiKey.trim()
            if (cleanKey.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("کلید API جمنای وارد نشده است."))
            }

            val payload = JSONObject().apply {
                put(
                    "systemInstruction",
                    JSONObject().apply {
                        put(
                            "parts",
                            JSONArray().apply {
                                put(JSONObject().put("text", systemContext))
                            }
                        )
                    }
                )
                val contentsArray = JSONArray()
                conversationHistory.takeLast(12).forEach { (role, text) ->
                    contentsArray.put(
                        JSONObject().apply {
                            put("role", role)
                            put(
                                "parts",
                                JSONArray().apply {
                                    put(JSONObject().put("text", text))
                                }
                            )
                        }
                    )
                }
                put("contents", contentsArray)
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("thinkingConfig", JSONObject().put("thinkingLevel", "low"))
                    }
                )
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent"
            val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .header("x-goog-api-key", cleanKey)
                .post(requestBody)
                .build()

            var attempt = 0
            while (true) {
                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()

                    if (response.code == 429 && attempt < MAX_RATE_LIMIT_RETRIES) {
                        val retryAfterSeconds = response.header("Retry-After")?.toLongOrNull() ?: 0L
                        val waitMs = maxOf(retryAfterSeconds * 1000L, 1000L shl attempt)
                        attempt++
                        delay(waitMs)
                        return@use
                    }

                    if (!response.isSuccessful) {
                        val errorMsg = try {
                            JSONObject(bodyStr).optJSONObject("error")?.optString("message")
                        } catch (_: Exception) {
                            null
                        }
                        val isQuota = response.code == 429 ||
                            errorMsg?.contains("quota", ignoreCase = true) == true ||
                            errorMsg?.contains("RESOURCE_EXHAUSTED", ignoreCase = true) == true
                        val message = if (isQuota) {
                            "محدودیت تعداد درخواست جمنای پر شده است. لحظهای صبر کنید و دوباره تلاش کنید."
                        } else {
                            errorMsg?.takeIf { it.isNotBlank() }
                                ?: "خطا در ارتباط با سرور جمنای (کد ${response.code}). از روشن بودن فیلترشکن (VPN) و صحت کلید API مطمئن شوید."
                        }
                        return@withContext Result.failure(Exception(message))
                    }

                    val json = JSONObject(bodyStr)
                    val candidates = json.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val content = firstCandidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val replyText = parts?.optJSONObject(0)?.optString("text")?.takeIf { it.isNotBlank() }
                        ?: "پاسخی از مدل دریافت نشد."

                    return@withContext Result.success(replyText)
                }
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("خطا در اتصال به جمنای: ${e.localizedMessage ?: "لطفاً اتصال اینترنت و روشن بودن فیلترشکن (VPN) را بررسی کنید."}")
            )
        }
    }
}
