package com.darkstone.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Calendar
import java.util.Locale

data class UnitDef(
    val name: String,
    val symbol: String,
    val factor: Double,
    val offset: Double = 0.0,
) {
    fun toBase(value: Double): Double = value * factor + offset
    fun fromBase(base: Double): Double = (base - offset) / factor
}

data class UnitCategory(val name: String, val units: List<UnitDef>)

data class VatBreakdown(val net: Double, val vat: Double, val gross: Double)

data class DiscountBreakdown(val discounted: Double, val tip: Double, val total: Double)

data class LoanBreakdown(val installment: Double, val total: Double, val interest: Double)

data class Age(val years: Int, val months: Int, val days: Int)

/** Tarih hesapları için platformdan bağımsız basit tarih (java.time gerektirmez). */
data class SimpleDate(val year: Int, val month: Int, val day: Int) : Comparable<SimpleDate> {

    fun isValid(): Boolean = month in 1..12 && day in 1..daysInMonth(year, month)

    /** 1970-01-01 = 0 olacak şekilde gün sayısı (Howard Hinnant algoritması). */
    fun toEpochDay(): Long {
        val y = if (month <= 2) year - 1 else year
        val era = (if (y >= 0) y else y - 399) / 400
        val yearOfEra = y - era * 400
        val monthPart = (month + 9) % 12
        val dayOfYear = (153 * monthPart + 2) / 5 + day - 1
        val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
        return era * 146097L + dayOfEra - 719468L
    }

    fun format(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    override fun compareTo(other: SimpleDate): Int = toEpochDay().compareTo(other.toEpochDay())

    companion object {
        fun parse(text: String): SimpleDate? {
            val parts = text.split("-")
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            return SimpleDate(year, month, day).takeIf { it.isValid() }
        }

        fun today(): SimpleDate {
            val calendar = Calendar.getInstance()
            return SimpleDate(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH) + 1,
                day = calendar.get(Calendar.DAY_OF_MONTH),
            )
        }
    }
}

fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

/** Haftanın günü: Pazartesi = 0 ... Pazar = 6 (takvim ızgarası için). */
fun weekdayIndex(date: SimpleDate): Int =
    (((date.toEpochDay() + 3) % 7 + 7) % 7).toInt()

fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isLeapYear(year)) 29 else 28
    else -> 0
}

/** Araçlar sayfasının saf hesaplama mantığı (UI'dan bağımsız, test edilebilir). */
object ToolMath {

    val categories: List<UnitCategory> = listOf(
        UnitCategory(
            "Uzunluk",
            listOf(
                UnitDef("Metre", "m", 1.0),
                UnitDef("Kilometre", "km", 1000.0),
                UnitDef("Santimetre", "cm", 0.01),
                UnitDef("Milimetre", "mm", 0.001),
                UnitDef("İnç", "in", 0.0254),
                UnitDef("Mil", "mi", 1609.344),
            ),
        ),
        UnitCategory(
            "Alan",
            listOf(
                UnitDef("Metrekare", "m²", 1.0),
                UnitDef("Kilometrekare", "km²", 1_000_000.0),
                UnitDef("Santimetrekare", "cm²", 0.0001),
                UnitDef("Hektar", "ha", 10_000.0),
                UnitDef("Dönüm", "dönüm", 1000.0),
                UnitDef("Akre", "acre", 4046.8564224),
                UnitDef("Feet kare", "ft²", 0.09290304),
            ),
        ),
        UnitCategory(
            "Hacim",
            listOf(
                UnitDef("Litre", "L", 1.0),
                UnitDef("Mililitre", "mL", 0.001),
                UnitDef("Metreküp", "m³", 1000.0),
                UnitDef("Santimetreküp", "cm³", 0.001),
                UnitDef("Galon (ABD)", "gal", 3.785411784),
                UnitDef("Pint (ABD)", "pt", 0.473176473),
            ),
        ),
        UnitCategory(
            "Ağırlık",
            listOf(
                UnitDef("Kilogram", "kg", 1.0),
                UnitDef("Gram", "g", 0.001),
                UnitDef("Ton", "t", 1000.0),
                UnitDef("Pound", "lb", 0.45359237),
                UnitDef("Ons", "oz", 0.028349523125),
            ),
        ),
        UnitCategory(
            "Sıcaklık",
            listOf(
                UnitDef("Celsius", "°C", 1.0),
                UnitDef("Fahrenheit", "°F", 5.0 / 9.0, -160.0 / 9.0),
                UnitDef("Kelvin", "K", 1.0, -273.15),
            ),
        ),
        UnitCategory(
            "Hız",
            listOf(
                UnitDef("Metre/saniye", "m/s", 1.0),
                UnitDef("Kilometre/saat", "km/h", 1.0 / 3.6),
                UnitDef("Mil/saat", "mph", 0.44704),
                UnitDef("Knot", "kn", 0.514444444444),
                UnitDef("Feet/saniye", "ft/s", 0.3048),
            ),
        ),
        UnitCategory(
            "Zaman",
            listOf(
                UnitDef("Saniye", "sn", 1.0),
                UnitDef("Dakika", "dk", 60.0),
                UnitDef("Saat", "sa", 3600.0),
                UnitDef("Gün", "gün", 86400.0),
                UnitDef("Hafta", "hafta", 604800.0),
                UnitDef("Yıl", "yıl", 31536000.0),
            ),
        ),
        UnitCategory(
            "Enerji",
            listOf(
                UnitDef("Joule", "J", 1.0),
                UnitDef("Kilojoule", "kJ", 1000.0),
                UnitDef("Kalori", "cal", 4.184),
                UnitDef("Kilokalori", "kcal", 4184.0),
                UnitDef("Watt-saat", "Wh", 3600.0),
                UnitDef("Kilowatt-saat", "kWh", 3_600_000.0),
            ),
        ),
        UnitCategory(
            "Veri",
            listOf(
                UnitDef("Bayt", "B", 1.0),
                UnitDef("Kilobayt", "KB", 1024.0),
                UnitDef("Megabayt", "MB", 1024.0 * 1024),
                UnitDef("Gigabayt", "GB", 1024.0 * 1024 * 1024),
                UnitDef("Terabayt", "TB", 1024.0 * 1024 * 1024 * 1024),
            ),
        ),
    )

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double =
        to.fromBase(from.toBase(value))

    fun format(value: Double): String {
        if (!value.isFinite()) return "—"
        val rounded = BigDecimal.valueOf(value)
            .round(MathContext(8, RoundingMode.HALF_UP))
        return ExpressionEngine.format(rounded)
    }

    /** "12,5" gibi Türkçe ondalık virgülünü de kabul eder. */
    fun parseNumber(text: String): Double? =
        text.trim().replace(',', '.').takeIf { it.isNotEmpty() }?.toDoubleOrNull()

    /** Boşluk veya noktalı virgülle ayrılmış sayı listesi; virgül ondalık ayırıcıdır. */
    fun parseNumbers(text: String): List<Double> =
        text.split(Regex("[\\s;]+"))
            .mapNotNull { it.trim().replace(',', '.').toDoubleOrNull() }

    fun percentOf(value: Double, percent: Double): Double = value * percent / 100

    fun vat(amount: Double, ratePercent: Double, amountIsGross: Boolean): VatBreakdown {
        val rate = ratePercent / 100
        return if (amountIsGross) {
            val net = amount / (1 + rate)
            VatBreakdown(net = net, vat = amount - net, gross = amount)
        } else {
            val vat = amount * rate
            VatBreakdown(net = amount, vat = vat, gross = amount + vat)
        }
    }

    fun discount(price: Double, discountPercent: Double, tipPercent: Double): DiscountBreakdown {
        val discounted = price * (1 - discountPercent / 100)
        val tip = discounted * tipPercent / 100
        return DiscountBreakdown(discounted = discounted, tip = tip, total = discounted + tip)
    }

    fun average(values: List<Double>): Double? = if (values.isEmpty()) null else values.sum() / values.size

    fun unitPrice(price: Double, quantity: Double): Double? =
        if (quantity > 0) price / quantity else null

    /** Eşit taksitli (anüite) kredi: aylık faiz yüzdesi üzerinden. */
    fun loan(principal: Double, monthlyRatePercent: Double, installments: Int): LoanBreakdown? {
        if (principal <= 0 || monthlyRatePercent < 0 || installments !in 1..1200) return null
        val rate = monthlyRatePercent / 100
        val installment = if (rate == 0.0) {
            principal / installments
        } else {
            principal * rate / (1 - Math.pow(1 + rate, -installments.toDouble()))
        }
        if (!installment.isFinite()) return null
        val total = installment * installments
        return LoanBreakdown(installment = installment, total = total, interest = total - principal)
    }

    fun parseBase(text: String, radix: Int): Long? = text.trim().toLongOrNull(radix)

    fun formatBase(value: Long, radix: Int): String = value.toString(radix).uppercase(Locale.ROOT)

    fun daysBetween(start: SimpleDate, end: SimpleDate): Long = end.toEpochDay() - start.toEpochDay()

    /** İki tarih arasındaki yaş (yıl/ay/gün). Bitiş başlangıçtan önceyse 0 döner. */
    fun ageBetween(start: SimpleDate, end: SimpleDate): Age {
        if (end < start) return Age(0, 0, 0)
        var years = end.year - start.year
        var months = end.month - start.month
        var days = end.day - start.day
        if (days < 0) {
            months--
            val previousMonth = if (end.month == 1) 12 else end.month - 1
            val previousYear = if (end.month == 1) end.year - 1 else end.year
            days += daysInMonth(previousYear, previousMonth)
        }
        if (months < 0) {
            years--
            months += 12
        }
        return Age(years, months, days)
    }

    /** A : B = C : X oranında X değeri. */
    fun ruleOfThree(a: Double, b: Double, c: Double): Double? =
        if (a == 0.0) null else b * c / a
}
