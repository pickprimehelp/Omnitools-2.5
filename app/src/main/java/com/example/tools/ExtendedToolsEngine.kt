package com.example.tools

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object ExtendedToolsEngine {

    private val random = SecureRandom()

    // ---------- Generic Unit Family Converter ----------

    data class UnitFamily(val id: String, val label: String, val units: List<Pair<String, Double>>)

    val unitFamilies: Map<String, UnitFamily> = listOf(
        UnitFamily("conv_length", "Length", listOf("m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mm" to 0.001, "inch" to 0.0254, "ft" to 0.3048, "yard" to 0.9144, "mile" to 1609.344)),
        UnitFamily("conv_weight", "Weight", listOf("kg" to 1.0, "g" to 0.001, "mg" to 1e-6, "lb" to 0.45359237, "oz" to 0.0283495231, "ton" to 1000.0)),
        UnitFamily("conv_data", "Data Storage", listOf("B" to 1.0, "KB" to 1024.0, "MB" to 1024.0.pow(2), "GB" to 1024.0.pow(3), "TB" to 1024.0.pow(4))),
        UnitFamily("conv_time", "Time", listOf("sec" to 1.0, "min" to 60.0, "hr" to 3600.0, "day" to 86400.0, "week" to 604800.0)),
        UnitFamily("conv_speed", "Speed", listOf("m/s" to 1.0, "km/h" to (1.0 / 3.6), "mph" to 0.44704, "knot" to 0.514444)),
        UnitFamily("conv_area", "Area", listOf("sqm" to 1.0, "sqft" to 0.092903, "sqyd" to 0.836127, "acre" to 4046.8564, "hectare" to 10000.0)),
        UnitFamily("conv_volume", "Volume", listOf("L" to 1.0, "mL" to 0.001, "gal(US)" to 3.78541, "cup" to 0.236588, "fl oz" to 0.0295735, "m³" to 1000.0)),
        UnitFamily("conv_pressure", "Pressure", listOf("Pa" to 1.0, "kPa" to 1000.0, "bar" to 100000.0, "psi" to 6894.76, "atm" to 101325.0)),
        UnitFamily("conv_energy", "Energy", listOf("J" to 1.0, "kJ" to 1000.0, "cal" to 4.184, "kcal" to 4184.0, "Wh" to 3600.0, "kWh" to 3600000.0)),
        UnitFamily("conv_power", "Power", listOf("W" to 1.0, "kW" to 1000.0, "MW" to 1e6, "HP" to 745.7)),
        UnitFamily("conv_angle", "Angle", listOf("deg" to 1.0, "rad" to 57.2957795, "grad" to 0.9)),
        UnitFamily("conv_freq", "Frequency", listOf("Hz" to 1.0, "kHz" to 1000.0, "MHz" to 1e6, "GHz" to 1e9)),
        UnitFamily("conv_land", "Indian Land Area", listOf("SqFt" to 1.0, "SqYd/Gaj" to 9.0, "SqM" to 10.7639, "Guntha" to 1089.0, "Bigha" to 27225.0, "Acre" to 43560.0, "Hectare" to 107639.0))
    ).associateBy { it.id }

    fun convertFamily(familyId: String, value: Double, from: String, to: String): Double {
        val f = unitFamilies[familyId] ?: return value
        val map = f.units.toMap()
        return value * (map[from] ?: 1.0) / (map[to] ?: 1.0)
    }

    // ---------- Roman Numerals & Number to Words ----------

    fun intToRoman(num: Int): String {
        if (num <= 0 || num > 3999) return "Range: 1–3999"
        val pairs = listOf(
            1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
            100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
            10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
        )
        var n = num
        return buildString {
            for ((v, sym) in pairs) {
                while (n >= v) {
                    append(sym)
                    n -= v
                }
            }
        }
    }

    fun romanToInt(raw: String): Int? {
        val s = raw.trim().uppercase(Locale.US)
        if (s.isEmpty()) return null
        val map = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
        var total = 0
        for (i in s.indices) {
            val cur = map[s[i]] ?: return null
            val next = if (i + 1 < s.length) map[s[i + 1]] ?: return null else 0
            total += if (cur < next) -cur else cur
        }
        return total
    }

    fun numberToIndianWords(num: Long): String {
        if (num == 0L) return "Zero"
        if (num < 0) return "Minus ${numberToIndianWords(-num)}"
        val ones = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        fun twoDigits(n: Int): String = when {
            n < 20 -> ones[n]
            else -> listOf(tens[n / 10], ones[n % 10]).filter { it.isNotEmpty() }.joinToString(" ")
        }
        fun threeDigits(n: Int): String = buildList {
            if (n / 100 > 0) add("${ones[n / 100]} Hundred")
            if (n % 100 > 0) add(twoDigits(n % 100))
        }.joinToString(" ")

        var rem = num.coerceAtMost(99_99_99_999L)
        val parts = mutableListOf<String>()
        val crore = (rem / 10_000_000L).toInt(); rem %= 10_000_000L
        val lakh = (rem / 100_000L).toInt(); rem %= 100_000L
        val thousand = (rem / 1_000L).toInt(); rem %= 1_000L
        val rest = rem.toInt()
        if (crore > 0) parts += "${twoDigits(crore)} Crore"
        if (lakh > 0) parts += "${twoDigits(lakh)} Lakh"
        if (thousand > 0) parts += "${twoDigits(thousand)} Thousand"
        if (rest > 0) parts += threeDigits(rest)
        return parts.joinToString(" ")
    }

    // ---------- Finance Calculations ----------

    fun sipMaturity(monthly: Double, annualRatePct: Double, years: Int): Triple<Double, Double, Double> {
        val n = (years.coerceAtLeast(1) * 12)
        val r = (annualRatePct.coerceAtLeast(0.0)) / 12.0 / 100.0
        val invested = monthly * n
        val total = if (r == 0.0) invested else monthly * ((1 + r).pow(n) - 1) / r * (1 + r)
        return Triple(invested, (total - invested).coerceAtLeast(0.0), total)
    }

    fun fdMaturity(principal: Double, annualRatePct: Double, years: Double): Triple<Double, Double, Double> {
        val n = 4.0 // quarterly compounding
        val total = principal * (1 + annualRatePct / 100.0 / n).pow(n * years)
        return Triple(principal, (total - principal).coerceAtLeast(0.0), total)
    }

    fun rdMaturity(monthly: Double, annualRatePct: Double, months: Int): Triple<Double, Double, Double> {
        val r = annualRatePct / 400.0
        var total = 0.0
        for (i in 1..months.coerceAtLeast(1)) {
            val q = (months - i + 1) / 3.0
            total += monthly * (1 + r).pow(q)
        }
        val invested = monthly * months
        return Triple(invested, (total - invested).coerceAtLeast(0.0), total)
    }

    fun compoundInterest(p: Double, ratePct: Double, years: Double, freq: Int): Pair<Double, Double> {
        val n = freq.coerceAtLeast(1).toDouble()
        val amount = p * (1 + ratePct / 100.0 / n).pow(n * years)
        return (amount - p).coerceAtLeast(0.0) to amount
    }

    fun estimateIndianTaxNewRegime(annualIncome: Double): Double {
        val taxable = (annualIncome - 75_000.0).coerceAtLeast(0.0) // standard deduction
        if (taxable <= 700_000.0) return 0.0
        var tax = 0.0
        val slabs = listOf(
            300_000.0 to 0.0,
            400_000.0 to 0.05,
            300_000.0 to 0.10,
            200_000.0 to 0.15,
            300_000.0 to 0.20,
            Double.MAX_VALUE to 0.30
        )
        var left = taxable
        for ((band, rate) in slabs) {
            if (left <= 0) break
            val chunk = min(left, band)
            tax += chunk * rate
            left -= chunk
        }
        return tax * 1.04 // 4% cess
    }

    // ---------- Scientific Single-Op Evaluator ----------

    fun applySciOp(op: String, x: Double): Double = when (op) {
        "sin" -> sin(Math.toRadians(x))
        "cos" -> cos(Math.toRadians(x))
        "tan" -> tan(Math.toRadians(x))
        "sqrt" -> if (x >= 0) sqrt(x) else Double.NaN
        "log" -> if (x > 0) log10(x) else Double.NaN
        "ln" -> if (x > 0) ln(x) else Double.NaN
        "x²" -> x * x
        "x³" -> x * x * x
        "1/x" -> if (abs(x) > 1e-15) 1.0 / x else Double.NaN
        "n!" -> {
            val n = x.toInt()
            if (n < 0 || n > 20) Double.NaN else (1..n).fold(1.0) { a, b -> a * b }
        }
        else -> x
    }

    // ---------- Date Utilities ----------

    fun calendarOf(d: Int, m: Int, y: Int): Calendar? = runCatching {
        Calendar.getInstance().apply {
            isLenient = false
            set(y, m - 1, d, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
            timeInMillis
        }
    }.getOrNull()

    fun isLeapYear(y: Int): Boolean = (y % 4 == 0 && y % 100 != 0) || (y % 400 == 0)

    // ---------- Text Tools ----------

    private val morseMap = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
        'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
        'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
        'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
        'Y' to "-.--", 'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---",
        '3' to "...--", '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...",
        '8' to "---..", '9' to "----.", ' ' to "/"
    )

    fun toMorse(text: String): String =
        text.uppercase(Locale.US).mapNotNull { morseMap[it] }.joinToString(" ")

    fun fromMorse(morse: String): String {
        val inv = morseMap.entries.associate { (k, v) -> v to k }
        return morse.trim().split(Regex("\\s+")).mapNotNull { inv[it] }.joinToString("")
    }

    fun toFancyUnicode(text: String, style: Int): String {
        val normal = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        val targets = listOf(
            "𝐀𝐁𝐂𝐃𝐄𝐅𝐆𝐇𝐈𝐉𝐊𝐋𝐌𝐍𝐎𝐏𝐐𝐑𝐒𝐓𝐔𝐕𝐖𝐗𝐘𝐙𝐚𝐛𝐜𝐝𝐞𝐟𝐠𝐡𝐢𝐣𝐤𝐥𝐦𝐧𝐨𝐩𝐪𝐫𝐬𝐭𝐮𝐯𝐰𝐱𝐲𝐳𝟎𝟏𝟐𝟑𝟒𝟓𝟔𝟕𝟖𝟗",
            "𝑨𝑩𝑪𝑫𝑬𝑭𝑮𝑯𝑰𝑱𝑲𝑳𝑴𝑵𝑶𝑷𝑸𝑹𝑺𝑻𝑼𝑽𝑾𝑿𝒀𝒁𝒂𝒃𝒄𝒅𝒆𝒇𝒈𝒉𝒊𝒋𝒌𝒍𝒎𝒏𝒐𝒑𝒒𝒓𝒔𝒕𝒖𝒗𝒘𝒙𝒚𝒛0123456789",
            "𝔸𝔹ℂ𝔻𝔼𝔽𝔾ℍ𝕀𝕁𝕂𝕃𝕄ℕ𝕆ℙℚℝ𝕊𝕋𝕌𝕍𝕎𝕏𝕐ℤ𝕒𝕓𝕔𝕕𝕖𝕗𝕘𝕙𝕚𝕛𝕜𝕝𝕞𝕟𝕠𝕡𝕢𝕣𝕤𝕥𝕦𝕧𝕨𝕩𝕪𝕫𝟘𝟙𝟚𝟛𝟜𝟝𝟞𝟟𝟠𝟡",
            "ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ0①②③④⑤⑥⑦⑧⑨"
        )
        val src = targets[style.coerceIn(0, targets.lastIndex)]
        val cps = src.codePoints().toArray()
        return buildString {
            for (c in text) {
                val idx = normal.indexOf(c)
                if (idx in cps.indices) appendCodePoint(cps[idx]) else append(c)
            }
        }
    }

    // ---------- Dev / Security Utilities ----------

    fun base64Encode(text: String): String =
        Base64.encodeToString(text.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

    fun base64Decode(text: String): String = runCatching {
        String(Base64.decode(text.trim(), Base64.DEFAULT), Charsets.UTF_8)
    }.getOrDefault("Invalid Base64 input")

    fun urlEncode(text: String): String = runCatching {
        URLEncoder.encode(text, "UTF-8")
    }.getOrDefault(text)

    fun urlDecode(text: String): String = runCatching {
        URLDecoder.decode(text, "UTF-8")
    }.getOrDefault("Invalid URL encoding")

    fun formatJson(raw: String): String {
        val trimmed = raw.trim()
        return runCatching {
            when {
                trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
                trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
                else -> "Error: JSON must start with { or ["
            }
        }.getOrElse { "Invalid JSON: ${it.message}" }
    }

    fun hashString(input: String, algorithm: String): String = runCatching {
        val md = MessageDigest.getInstance(algorithm)
        md.digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }.getOrDefault("Hash error")

    fun caesarCipher(text: String, shift: Int): String {
        val s = ((shift % 26) + 26) % 26
        return buildString {
            for (c in text) {
                when (c) {
                    in 'A'..'Z' -> append(('A'.code + (c.code - 'A'.code + s) % 26).toChar())
                    in 'a'..'z' -> append(('a'.code + (c.code - 'a'.code + s) % 26).toChar())
                    else -> append(c)
                }
            }
        }
    }

    fun textToBinary(text: String): String =
        text.toByteArray(Charsets.UTF_8).joinToString(" ") { b ->
            Integer.toBinaryString(b.toInt() and 0xFF).padStart(8, '0')
        }

    fun binaryToText(bin: String): String = runCatching {
        val bytes = bin.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map {
            it.toInt(2).toByte()
        }.toByteArray()
        String(bytes, Charsets.UTF_8)
    }.getOrDefault("Invalid binary input")

    fun generatePin(len: Int): String = buildString {
        repeat(len.coerceIn(4, 12)) { append(random.nextInt(10)) }
    }

    fun generateUuids(count: Int): String =
        List(count.coerceIn(1, 20)) { UUID.randomUUID().toString() }.joinToString("\n")

    // ---------- WCAG Contrast ----------

    private fun relativeLuminance(r: Int, g: Int, b: Int): Double {
        fun lin(c: Int): Double {
            val s = c / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)
    }

    fun wcagContrastRatio(rgb1: Triple<Int, Int, Int>, rgb2: Triple<Int, Int, Int>): Double {
        val l1 = relativeLuminance(rgb1.first, rgb1.second, rgb1.third)
        val l2 = relativeLuminance(rgb2.first, rgb2.second, rgb2.third)
        val hi = max(l1, l2)
        val lo = min(l1, l2)
        return (hi + 0.05) / (lo + 0.05)
    }

    fun randomPalette(): List<String> {
        val baseHue = random.nextInt(360)
        return listOf(0, 32, 165, 200, 290).map { offset ->
            val hue = (baseHue + offset) % 360
            val sat = 0.65f + random.nextFloat() * 0.25f
            val valB = 0.60f + random.nextFloat() * 0.35f
            val c = android.graphics.Color.HSVToColor(floatArrayOf(hue.toFloat(), sat, valB))
            String.format(Locale.US, "#%06X", c and 0xFFFFFF)
        }
    }

    fun gcd(a: Long, b: Long): Long {
        var x = abs(a)
        var y = abs(b)
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0L) 1L else x
    }

    fun rollDice(count: Int): List<Int> = List(count.coerceIn(1, 6)) { 1 + random.nextInt(6) }
    fun flipCoin(): String = if (random.nextBoolean()) "HEADS" else "TAILS"
    fun randomInRange(minVal: Int, maxVal: Int): Int {
        val lo = min(minVal, maxVal)
        val hi = max(minVal, maxVal)
        val span = (hi - lo + 1).coerceAtLeast(1)
        return lo + random.nextInt(span)
    }
}
