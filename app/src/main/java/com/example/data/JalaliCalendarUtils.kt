package com.example.data

import java.util.Calendar
import java.util.GregorianCalendar

object JalaliCalendarUtils {
    val PERSIAN_MONTHS = listOf(
        "",
        "فروردین",
        "اردیبهشت",
        "خرداد",
        "تیر",
        "مرداد",
        "شهریور",
        "مهر",
        "آبان",
        "آذر",
        "دی",
        "بهمن",
        "اسفند"
    )

    val PERSIAN_WEEKDAYS = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    fun getJalaliMonthDays(year: Int, month: Int): Int {
        if (month <= 6) return 31
        if (month <= 11) return 30
        val mod = year % 33
        return if (mod in listOf(1, 5, 9, 13, 17, 22, 26, 30)) 30 else 29
    }

    fun subtractJalaliDays(dateStr: String, daysToSubtract: Int): String {
        val parts = dateStr.split("/").mapNotNull { it.toIntOrNull() }
        if (parts.size != 3) return dateStr
        var y = parts[0]
        var m = parts[1]
        var d = parts[2]
        var rem = daysToSubtract
        while (rem > 0) {
            if (d > rem) {
                d -= rem
                rem = 0
            } else {
                rem -= d
                m -= 1
                if (m < 1) {
                    m = 12
                    y -= 1
                }
                d = getJalaliMonthDays(y, m)
            }
        }
        return String.format("%04d/%02d/%02d", y, m, d)
    }

    fun getJalaliFirstWeekday(jy: Int, jm: Int): Int {
        var gy = if (jy <= 979) 621 else 1600
        val y = jy - if (jy <= 979) 0 else 979
        var days = (365 * y) +
            (y / 33) * 8 +
            ((y % 33 + 3) / 4) +
            78 + 1 +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186

        gy += 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            days--
            gy += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        gy += (days - 1) / 365
        if (days > 365) days = (days - 1) % 365
        var gd = days + 1
        val isGregorianLeap = (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)
        val salA = intArrayOf(0, 31, if (isGregorianLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 1
        while (gm <= 12 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        val cal = GregorianCalendar(gy, gm - 1, gd)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sunday = 1 .. Saturday = 7
        return dayOfWeek % 7 // Saturday = 0, Sunday = 1, ..., Friday = 6
    }

    fun formatDateTimeForDisplay(dateStr: String): String {
        return PersianTextUtils.toPersianDigits(dateStr)
    }
}
