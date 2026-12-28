package com.example.tools

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.pow

enum class UtilityToolId(val title: String, val subtitle: String) {
    CALCULATOR("Calculator", "Fast arithmetic & %"),
    UNIT_CONVERTER("Unit Converter", "Length, weight, data & more"),
    AGE_CALC("Age Calculator", "Exact age & next birthday"),
    BMI_CALC("BMI Calculator", "Health score & category"),
    GST_DISCOUNT("GST & Discount", "Tax, savings & final price"),
    EMI_CALC("Loan / EMI", "Monthly payment & interest"),
    WORD_COUNTER("Word Counter", "Counts, case & hashtags"),
    PASSWORD_GEN("Password Gen", "Strong offline passwords"),
    COLOR_PICKER("Color Picker", "Hex & RGB for thumbnails"),
    QUICK_NOTES("Quick Notes", "Scripts, ideas & memos"),
    STOPWATCH("Stopwatch & Timer", "Track shoots & breaks"),
    BILL_SPLITTER("Bill Splitter", "Tips & group split")
}

enum class UnitCategory(val label: String, val units: List<String>) {
    LENGTH("Length", listOf("m", "km", "cm", "mm", "inch", "ft", "mile")),
    WEIGHT("Weight", listOf("kg", "g", "mg", "lb", "oz")),
    TEMPERATURE("Temp", listOf("°C", "°F", "K")),
    DATA("Data", listOf("B", "KB", "MB", "GB", "TB")),
    TIME("Time", listOf("sec", "min", "hr", "day")),
    SPEED("Speed", listOf("m/s", "km/h", "mph"))
}

data class AgeResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val daysUntilNextBirthday: Int
)

data class BmiResult(
    val bmi: Double,
    val category: String
)

data class GstResult(
    val baseAmount: Double,
    val taxAmount: Double,
    val discountAmount: Double,
    val finalAmount: Double
)

data class EmiResult(
    val monthlyEmi: Double,
    val totalInterest: Double,
    val totalPayable: Double
)

data class TextStats(
    val words: Int,
    val characters: Int,
    val noSpaces: Int,
    val sentences: Int,
    val lines: Int,
    val readTimeSec: Int
)

data class BillSplitResult(
    val tipAmount: Double,
    val totalAmount: Double,
    val perPerson: Double
)

data class QuickNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis()
)

object UtilityToolsEngine {

    private val secureRandom = SecureRandom()

    // ---------- 1. Safe Recursive-Descent Calculator ----------

    fun evaluateExpression(raw: String): String {
        val expr = raw
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
        if (expr.isEmpty()) return "0"
        return try {
            val parser = ExprParser(expr)
            val result = parser.parse()
            if (!result.isFinite()) "Error" else formatNumber(result)
        } catch (_: Throwable) {
            "Error"
        }
    }

    fun formatNumber(value: Double): String {
        if (!value.isFinite()) return "0"
        val cleaned = if (abs(value) < 1e-12) 0.0 else value
        return if (cleaned % 1.0 == 0.0 && abs(cleaned) < 1e14) {
            cleaned.toLong().toString()
        } else {
            String.format(Locale.US, "%.6f", cleaned).trimEnd('0').trimEnd('.')
        }
    }

    fun formatMoney(value: Double): String {
        if (!value.isFinite()) return "0.00"
        return String.format(Locale.US, "%,.2f", value)
    }

    private class ExprParser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val v = parseAddSub()
            if (pos < s.length) throw IllegalArgumentException("Unexpected token")
            return v
        }

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (pos < s.length) {
                val c = s[pos]
                if (c == '+' || c == '-') {
                    pos++
                    val right = parseMulDiv()
                    left = if (c == '+') left + right else left - right
                } else break
            }
            return left
        }

        private fun parseMulDiv(): Double {
            var left = parseUnary()
            while (pos < s.length) {
                val c = s[pos]
                if (c == '*' || c == '/') {
                    pos++
                    val right = parseUnary()
                    left = if (c == '*') {
                        left * right
                    } else {
                        if (abs(right) < 1e-15) throw ArithmeticException("Divide by zero")
                        left / right
                    }
                } else break
            }
            return left
        }

        private fun parseUnary(): Double {
            if (pos < s.length && s[pos] == '-') {
                pos++
                return -parseUnary()
            }
            if (pos < s.length && s[pos] == '+') {
                pos++
                return parseUnary()
            }
            var v = parsePrimary()
            while (pos < s.length && s[pos] == '%') {
                pos++
                v /= 100.0
            }
            return v
        }

        private fun parsePrimary(): Double {
            if (pos < s.length && s[pos] == '(') {
                pos++
                val v = parseAddSub()
                if (pos < s.length && s[pos] == ')') pos++
                return v
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (pos == start) throw IllegalArgumentException("Expected number")
            return s.substring(start, pos).toDouble()
        }
    }

    // ---------- 2. Unit Converter ----------

    fun convertUnit(category: UnitCategory, value: Double, from: String, to: String): Double {
        if (!value.isFinite()) return 0.0
        if (from == to) return value
        return when (category) {
            UnitCategory.TEMPERATURE -> {
                val celsius = when (from) {
                    "°F" -> (value - 32.0) * 5.0 / 9.0
                    "K" -> value - 273.15
                    else -> value
                }
                when (to) {
                    "°F" -> celsius * 9.0 / 5.0 + 32.0
                    "K" -> celsius + 273.15
                    else -> celsius
                }
            }
            UnitCategory.LENGTH -> {
                val factors = mapOf(
                    "m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mm" to 0.001,
                    "inch" to 0.0254, "ft" to 0.3048, "mile" to 1609.344
                )
                value * (factors[from] ?: 1.0) / (factors[to] ?: 1.0)
            }
            UnitCategory.WEIGHT -> {
                val factors = mapOf(
                    "kg" to 1.0, "g" to 0.001, "mg" to 0.000001,
                    "lb" to 0.45359237, "oz" to 0.0283495231
                )
                value * (factors[from] ?: 1.0) / (factors[to] ?: 1.0)
            }
            UnitCategory.DATA -> {
                val factors = mapOf(
                    "B" to 1.0, "KB" to 1024.0, "MB" to 1024.0.pow(2),
                    "GB" to 1024.0.pow(3), "TB" to 1024.0.pow(4)
                )
                value * (factors[from] ?: 1.0) / (factors[to] ?: 1.0)
            }
            UnitCategory.TIME -> {
                val factors = mapOf(
                    "sec" to 1.0, "min" to 60.0, "hr" to 3600.0, "day" to 86400.0
                )
                value * (factors[from] ?: 1.0) / (factors[to] ?: 1.0)
            }
            UnitCategory.SPEED -> {
                val factors = mapOf(
                    "m/s" to 1.0, "km/h" to (1.0 / 3.6), "mph" to 0.44704
                )
                value * (factors[from] ?: 1.0) / (factors[to] ?: 1.0)
            }
        }
    }

    // ---------- 3. Age Calculator ----------

    fun calculateAge(day: Int, month: Int, year: Int): AgeResult? {
        if (year < 1900 || month !in 1..12 || day !in 1..31) return null
        val dob = Calendar.getInstance().apply {
            isLenient = false
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return runCatching {
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            // Trigger validation
            dob.timeInMillis
            if (dob.after(today)) return null

            var years = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
            var months = today.get(Calendar.MONTH) - dob.get(Calendar.MONTH)
            var days = today.get(Calendar.DAY_OF_MONTH) - dob.get(Calendar.DAY_OF_MONTH)

            if (days < 0) {
                months--
                val prevMonth = (today.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            }
            if (months < 0) {
                years--
                months += 12
            }

            val totalDays = ((today.timeInMillis - dob.timeInMillis) / 86_400_000L).coerceAtLeast(0L)

            val nextBday = Calendar.getInstance().apply {
                set(Calendar.YEAR, today.get(Calendar.YEAR))
                set(Calendar.MONTH, dob.get(Calendar.MONTH))
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, dob.get(Calendar.DAY_OF_MONTH).coerceAtMost(maxDay))
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(today)) {
                    add(Calendar.YEAR, 1)
                }
            }
            val daysUntil = ((nextBday.timeInMillis - today.timeInMillis) / 86_400_000L).toInt().coerceAtLeast(0)
            AgeResult(years, months, days, totalDays, daysUntil)
        }.getOrNull()
    }

    // ---------- 4. BMI Calculator ----------

    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult? {
        if (!weightKg.isFinite() || !heightCm.isFinite() || weightKg <= 0.0 || heightCm <= 0.0) return null
        val hM = heightCm / 100.0
        val bmi = weightKg / (hM * hM)
        if (!bmi.isFinite()) return null
        val cat = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Normal"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
        return BmiResult(bmi, cat)
    }

    // ---------- 5. GST & Discount Calculator ----------

    fun calculateGst(price: Double, gstRate: Double, discountPct: Double, inclusive: Boolean): GstResult {
        val p = price.coerceAtLeast(0.0)
        val r = gstRate.coerceIn(0.0, 100.0)
        val d = discountPct.coerceIn(0.0, 100.0)
        val discountAmount = p * (d / 100.0)
        val afterDiscount = (p - discountAmount).coerceAtLeast(0.0)
        return if (inclusive) {
            val base = afterDiscount / (1.0 + r / 100.0)
            val tax = afterDiscount - base
            GstResult(base, tax, discountAmount, afterDiscount)
        } else {
            val tax = afterDiscount * (r / 100.0)
            GstResult(afterDiscount, tax, discountAmount, afterDiscount + tax)
        }
    }

    // ---------- 6. Loan / EMI Calculator ----------

    fun calculateEmi(principal: Double, annualRatePct: Double, tenureMonths: Int): EmiResult {
        val p = principal.coerceAtLeast(0.0)
        val n = tenureMonths.coerceAtLeast(1)
        val monthlyRate = (annualRatePct.coerceAtLeast(0.0)) / 12.0 / 100.0
        val emi = if (monthlyRate == 0.0) {
            p / n
        } else {
            val factor = (1.0 + monthlyRate).pow(n)
            p * monthlyRate * factor / (factor - 1.0)
        }
        val safeEmi = if (emi.isFinite()) emi else 0.0
        val total = safeEmi * n
        val interest = (total - p).coerceAtLeast(0.0)
        return EmiResult(safeEmi, interest, total)
    }

    // ---------- 7. Word Counter & Text Tools ----------

    fun computeTextStats(text: String): TextStats {
        val trimmed = text.trim()
        val words = if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
        val chars = text.length
        val noSpaces = text.count { !it.isWhitespace() }
        val sentences = if (trimmed.isEmpty()) 0 else trimmed.split(Regex("[.!?]+")).count { it.isNotBlank() }
        val lines = if (text.isEmpty()) 0 else text.lines().size
        val readSec = (words * 60 / 200).coerceAtLeast(if (words > 0) 1 else 0)
        return TextStats(words, chars, noSpaces, sentences, lines, readSec)
    }

    fun toTitleCase(text: String): String = text
        .lowercase(Locale.US)
        .split(Regex("(\\s+)"))
        .joinToString("") { token ->
            if (token.isBlank()) token
            else token.replaceFirstChar { it.uppercaseChar() }
        }

    fun toHashtags(text: String): String = text
        .split(Regex("[,\\s]+"))
        .map { it.replace(Regex("[^a-zA-Z0-9_]"), "") }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase(Locale.US) }
        .joinToString(" ") { "#$it" }

    // ---------- 8. Password Generator ----------

    fun generatePassword(
        length: Int,
        includeUpper: Boolean,
        includeLower: Boolean,
        includeDigits: Boolean,
        includeSymbols: Boolean
    ): String {
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val digits = "23456789"
        val symbols = "!@#\$%&*_-+=?"
        val pool = buildString {
            if (includeLower) append(lower)
            if (includeUpper) append(upper)
            if (includeDigits) append(digits)
            if (includeSymbols) append(symbols)
        }.ifEmpty { lower + digits }

        val safeLen = length.coerceIn(6, 32)
        return buildString(safeLen) {
            repeat(safeLen) {
                append(pool[secureRandom.nextInt(pool.length)])
            }
        }
    }

    fun passwordStrengthLabel(pw: String): String {
        var score = 0
        if (pw.length >= 8) score++
        if (pw.length >= 12) score++
        if (pw.any { it.isUpperCase() }) score++
        if (pw.any { it.isDigit() }) score++
        if (pw.any { !it.isLetterOrDigit() }) score++
        return when {
            score >= 5 -> "Very Strong"
            score >= 4 -> "Strong"
            score >= 3 -> "Good"
            else -> "Weak"
        }
    }

    // ---------- 9. Bill Splitter ----------

    fun splitBill(bill: Double, tipPct: Double, people: Int): BillSplitResult {
        val b = bill.coerceAtLeast(0.0)
        val t = tipPct.coerceIn(0.0, 100.0)
        val p = people.coerceAtLeast(1)
        val tipAmount = b * (t / 100.0)
        val total = b + tipAmount
        return BillSplitResult(tipAmount, total, total / p)
    }

    // ---------- 10. Quick Notes Persistence ----------

    private const val PREFS_NAME = "omnitools_quick_notes"
    private const val KEY_NOTES = "notes_json"

    fun loadNotes(context: Context): List<QuickNote> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        QuickNote(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", "Note"),
                            body = obj.optString("body", ""),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveNotes(context: Context, notes: List<QuickNote>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("updatedAt", n.updatedAt)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NOTES, arr.toString())
            .apply()
    }
}
