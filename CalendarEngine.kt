package com.noorcalendar.app.calendar

import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.floor

enum class CalendarSystem {
    SHAMSI, QAMARI, GREGORIAN
}

data class SimpleDate(val year: Int, val month: Int, val day: Int)

data class ConvertedDateBundle(
    val jdn: Int,
    val weekdayIndex: Int, // 0 = Saturday .. 6 = Friday
    val shamsi: SimpleDate,
    val qamari: SimpleDate,
    val gregorian: SimpleDate
)

object CalendarEngine {

    private const val UMM_AL_QURA_START_YEAR = 1380
    private const val UMM_AL_QURA_START_JDN = 2437112
    private val UMM_AL_QURA_MASKS = intArrayOf(
        2730, 2394, 730, 1465, 2994, 1892, 1737, 1365, 683, 1243,
        2746, 1460, 3497, 3410, 2725, 2349, 621, 2285, 730, 2773,
        2725, 2635, 1175, 2359, 694, 2421, 3433, 3410, 3221, 2347,
        603, 1243, 2517, 1490, 3493, 3402, 2709, 1357, 2733, 938,
        3026, 3012, 2953, 2709, 1325, 1453, 2922, 1748, 3529, 3474,
        2726, 2390, 686, 1389, 874, 2901, 2730, 2381, 1181, 2397,
        698, 1461, 1450, 3413, 2714, 2350, 622, 1373, 2778, 1748,
        1701, 2855, 2637, 1197, 1389, 2906, 1876, 3913, 3730, 3366,
        2646, 854, 1717, 2986, 2962, 2853, 1675, 2715, 1370, 2778,
        1460, 3497, 2898, 2714, 1334, 630, 1397, 2802, 1748, 1705,
        1365, 685, 1213, 2490, 1396, 2921, 2898, 2709, 1325, 2653,
        1242, 2777, 1714, 3733, 3626, 3222, 2350, 2733, 1386, 3429,
        3402
    )

    private val SHAMSI_BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635,
        2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    fun isGregorianLeap(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

    fun getGregorianMonthLength(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeap(year)) 29 else 28
        else -> 30
    }

    fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        val a = floor((14 - month) / 12.0).toInt()
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day +
            floor((153 * m + 2) / 5.0).toInt() +
            365 * y +
            floor(y / 4.0).toInt() -
            floor(y / 100.0).toInt() +
            floor(y / 400.0).toInt() -
            32045
    }

    fun jdnToGregorian(jdn: Int): SimpleDate {
        val a = jdn + 32044
        val b = floor((4 * a + 3) / 146097.0).toInt()
        val c = a - floor((146097 * b) / 4.0).toInt()
        val d = floor((4 * c + 3) / 1461.0).toInt()
        val e = c - floor((1461 * d) / 4.0).toInt()
        val m = floor((5 * e + 2) / 153.0).toInt()
        val day = e - floor((153 * m + 2) / 5.0).toInt() + 1
        val month = m + 3 - 12 * floor(m / 10.0).toInt()
        val year = 100 * b + d - 4800 + floor(m / 10.0).toInt()
        return SimpleDate(year, month, day)
    }

    private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int): JalCalResult {
        val gy = jy + 621
        var leapJ = -14
        var jp = SHAMSI_BREAKS[0]
        var jump = 0

        for (i in 1 until SHAMSI_BREAKS.size) {
            val jm = SHAMSI_BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ = leapJ + (jump / 33) * 8 + ((jump % 33) / 4)
            jp = jm
        }

        var n = jy - jp
        leapJ = leapJ + (n / 33) * 8 + (((n % 33) + 3) / 4)
        if ((jump % 33) == 4 && jump - n == 4) {
            leapJ += 1
        }

        val leapG = (gy / 4) - (((gy / 100) + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG

        if (jump - n < 6) {
            n = n - jump + ((jump + 4) / 33) * 33
        }
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4

        return JalCalResult(leap, gy, march)
    }

    fun isShamsiLeap(year: Int): Boolean = jalCal(year).leap == 0

    fun getShamsiMonthLength(year: Int, month: Int): Int = when {
        month <= 6 -> 31
        month <= 11 -> 30
        isShamsiLeap(year) -> 30
        else -> 29
    }

    fun shamsiToJdn(year: Int, month: Int, day: Int): Int {
        val r = jalCal(year)
        return gregorianToJdn(r.gy, 3, r.march) +
            (month - 1) * 31 -
            (month / 7) * (month - 7) +
            day - 1
    }

    fun jdnToShamsi(jdn: Int): SimpleDate {
        val g = jdnToGregorian(jdn)
        var jy = g.year - 621
        val r = jalCal(jy)
        val jdn1f = gregorianToJdn(g.year, 3, r.march)
        var k = jdn - jdn1f

        if (k >= 0) {
            if (k <= 185) {
                return SimpleDate(jy, 1 + (k / 31), (k % 31) + 1)
            } else {
                k -= 186
            }
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        return SimpleDate(jy, 7 + (k / 30), (k % 30) + 1)
    }

    private fun isTabularHijriLeap(year: Int): Boolean = (11 * year + 14) % 30 < 11

    fun getQamariMonthLength(year: Int, month: Int): Int {
        val idx = year - UMM_AL_QURA_START_YEAR
        if (idx in UMM_AL_QURA_MASKS.indices) {
            val mask = UMM_AL_QURA_MASKS[idx]
            return if ((mask and (1 shl (month - 1))) != 0) 30 else 29
        }
        if (month % 2 == 1) return 30
        if (month == 12 && isTabularHijriLeap(year)) return 30
        return 29
    }

    private fun getUmmAlQuraYearLength(year: Int): Int {
        val mask = UMM_AL_QURA_MASKS[year - UMM_AL_QURA_START_YEAR]
        var days = 0
        for (m in 0 until 12) {
            days += if ((mask and (1 shl m)) != 0) 30 else 29
        }
        return days
    }

    fun qamariToJdn(year: Int, month: Int, day: Int, hijriOffset: Int = 0): Int {
        val idx = year - UMM_AL_QURA_START_YEAR
        if (idx in UMM_AL_QURA_MASKS.indices) {
            var jdn = UMM_AL_QURA_START_JDN
            for (y in UMM_AL_QURA_START_YEAR until year) {
                jdn += getUmmAlQuraYearLength(y)
            }
            for (m in 1 until month) {
                jdn += getQamariMonthLength(year, m)
            }
            return jdn + (day - 1) - hijriOffset
        }
        return day +
            ceil(29.5 * (month - 1)).toInt() +
            (year - 1) * 354 +
            floor((3 + 11 * year) / 30.0).toInt() +
            1948439 - 1 - hijriOffset
    }

    fun jdnToQamari(jdn: Int, hijriOffset: Int = 0): SimpleDate {
        val shifted = jdn + hijriOffset
        val endYear = UMM_AL_QURA_START_YEAR + UMM_AL_QURA_MASKS.size - 1
        if (shifted >= UMM_AL_QURA_START_JDN) {
            var cursor = UMM_AL_QURA_START_JDN
            for (y in UMM_AL_QURA_START_YEAR..endYear) {
                val yLen = getUmmAlQuraYearLength(y)
                if (shifted < cursor + yLen) {
                    var dayOffset = shifted - cursor
                    for (m in 1..12) {
                        val mLen = getQamariMonthLength(y, m)
                        if (dayOffset < mLen) {
                            return SimpleDate(y, m, dayOffset + 1)
                        }
                        dayOffset -= mLen
                    }
                }
                cursor += yLen
            }
        }
        val d = shifted - 1948440 + 10632
        val n = floor((d - 1) / 10631.0).toInt()
        var r = d - 10631 * n + 354
        val j = floor((10985 - r) / 5316.0).toInt() * floor((50 * r) / 17719.0).toInt() +
            floor(r / 5670.0).toInt() * floor((43 * r) / 15238.0).toInt()
        r = r - floor((30 - j) / 15.0).toInt() * floor((17719 * j) / 50.0).toInt() -
            floor(j / 16.0).toInt() * floor((15238 * j) / 43.0).toInt() + 29
        val month = floor((24 * r) / 709.0).toInt()
        val day = r - floor((709 * month) / 24.0).toInt()
        val year = 30 * n + j - 30
        return SimpleDate(year, month, day)
    }

    fun getMonthLength(calendar: CalendarSystem, year: Int, month: Int): Int = when (calendar) {
        CalendarSystem.SHAMSI -> getShamsiMonthLength(year, month)
        CalendarSystem.QAMARI -> getQamariMonthLength(year, month)
        CalendarSystem.GREGORIAN -> getGregorianMonthLength(year, month)
    }

    fun dateToJdn(calendar: CalendarSystem, date: SimpleDate, hijriOffset: Int = 0): Int {
        val maxDay = getMonthLength(calendar, date.year, date.month)
        val clampedDay = date.day.coerceIn(1, maxDay)
        return when (calendar) {
            CalendarSystem.SHAMSI -> shamsiToJdn(date.year, date.month, clampedDay)
            CalendarSystem.QAMARI -> qamariToJdn(date.year, date.month, clampedDay, hijriOffset)
            CalendarSystem.GREGORIAN -> gregorianToJdn(date.year, date.month, clampedDay)
        }
    }

    fun jdnToCalendarDate(calendar: CalendarSystem, jdn: Int, hijriOffset: Int = 0): SimpleDate =
        when (calendar) {
            CalendarSystem.SHAMSI -> jdnToShamsi(jdn)
            CalendarSystem.QAMARI -> jdnToQamari(jdn, hijriOffset)
            CalendarSystem.GREGORIAN -> jdnToGregorian(jdn)
        }

    fun getWeekdaySaturdayFirst(jdn: Int): Int = ((jdn + 2) % 7 + 7) % 7

    fun convertFromJdn(jdn: Int, hijriOffset: Int = 0): ConvertedDateBundle = ConvertedDateBundle(
        jdn = jdn,
        weekdayIndex = getWeekdaySaturdayFirst(jdn),
        shamsi = jdnToShamsi(jdn),
        qamari = jdnToQamari(jdn, hijriOffset),
        gregorian = jdnToGregorian(jdn)
    )

    fun getTodayJdn(): Int {
        val cal = Calendar.getInstance()
        return gregorianToJdn(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun toEasternDigits(input: String, useEastern: Boolean): String {
        if (!useEastern) return input
        val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        return input.map { ch -> if (ch in '0'..'9') digits[ch - '0'] else ch }.joinToString("")
    }

    fun formatSlashDate(date: SimpleDate, useEastern: Boolean): String {
        val raw = "${date.year}/${date.month.toString().padStart(2, '0')}/${date.day.toString().padStart(2, '0')}"
        return toEasternDigits(raw, useEastern)
    }
}
