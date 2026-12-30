package com.example.tools

import androidx.compose.ui.graphics.Color

enum class ToolCategory(val label: String, val shortLabel: String, val accent: Color, val badgeBg: Color) {
    DOC_MAKERS("Cards & Document Makers", "Cards & Docs", Color(0xFFFF6B9D), Color(0xFF3B1526)),
    PDF("PDF Tools", "PDF", Color(0xFFFF5252), Color(0xFF3A1616)),
    FINANCE("Finance & Business", "Finance", Color(0xFFFB923C), Color(0xFF3A1E0F)),
    EVERYDAY("Everyday & Date", "Everyday", Color(0xFFFBBF24), Color(0xFF3A2B0E)),
    HEALTH("Health & Fitness", "Health", Color(0xFF4ADE80), Color(0xFF10301C)),
    CONVERTERS("Unit Converters", "Converters", Color(0xFF2DD4BF), Color(0xFF0E2F2C)),
    TEXT("Text & Writing", "Text", Color(0xFFC084FC), Color(0xFF28163B)),
    DEVELOPER("Dev & Security", "Dev & Sec", Color(0xFF34D399), Color(0xFF0E2D24)),
    IMAGE_COLOR("Image & Color", "Image", Color(0xFFF472B6), Color(0xFF3A1629)),
    TIME_FUN("Time & Utilities", "Utilities", Color(0xFF38BDF8), Color(0xFF0C2838))
}

data class ToolDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ToolCategory,
    val featured: Boolean = false
)

/**
 * Exact 129 offline tools catalog covering Document/Card Makers (Wedding Card, Invoice,
 * Resume, Business Card, Certificate, etc.), full PDF Suite, Finance, Everyday/Date,
 * Health, Unit Converters, Text, Developer/Security, Image/Color, and Time/Utilities.
 */
object ToolsCatalog {

    val allTools: List<ToolDefinition> = listOf(
        // ---------- 1. Cards & Document Makers (12) ----------
        ToolDefinition("wedding_card", "Wedding Card Maker", "Royal designs • Save PNG & PDF", ToolCategory.DOC_MAKERS, featured = true),
        ToolDefinition("invoice_maker", "Invoice / Bill Maker", "GST bills, items & PDF export", ToolCategory.DOC_MAKERS, featured = true),
        ToolDefinition("resume_maker", "Resume / CV Maker", "Professional CV • Export PDF", ToolCategory.DOC_MAKERS, featured = true),
        ToolDefinition("business_card", "Business Card Maker", "Visiting card PNG & PDF", ToolCategory.DOC_MAKERS),
        ToolDefinition("greeting_card", "Greeting Card Maker", "Birthday, Diwali, Eid & more", ToolCategory.DOC_MAKERS),
        ToolDefinition("certificate_maker", "Certificate Maker", "Award border PNG & PDF", ToolCategory.DOC_MAKERS),
        ToolDefinition("quotation_maker", "Quotation Maker", "Price estimate PDF generator", ToolCategory.DOC_MAKERS),
        ToolDefinition("salary_slip", "Salary Slip Maker", "Payslip with deductions PDF", ToolCategory.DOC_MAKERS),
        ToolDefinition("rent_receipt", "Rent Receipt Maker", "Monthly HRA rent receipt PDF", ToolCategory.DOC_MAKERS),
        ToolDefinition("invitation_card", "Invitation Card", "Party, Engagement & Events", ToolCategory.DOC_MAKERS),
        ToolDefinition("id_card_maker", "ID Card Maker", "Staff / Student ID card PDF", ToolCategory.DOC_MAKERS),
        ToolDefinition("biodata_maker", "Bio-Data Maker", "Marriage / Personal bio-data PDF", ToolCategory.DOC_MAKERS),

        // ---------- 2. PDF Tools (10) ----------
        ToolDefinition("img_to_pdf", "Images to PDF", "Combine photos into A4 PDF", ToolCategory.PDF, featured = true),
        ToolDefinition("text_to_pdf", "Text to PDF", "Turn notes/scripts into PDF", ToolCategory.PDF),
        ToolDefinition("pdf_viewer", "PDF Viewer", "Open & read PDF offline", ToolCategory.PDF),
        ToolDefinition("pdf_to_img", "PDF to Images", "Export PDF pages as PNG", ToolCategory.PDF),
        ToolDefinition("pdf_info", "PDF Info & Pages", "Count pages & check size", ToolCategory.PDF),
        ToolDefinition("pdf_merge", "PDF Merger", "Join multiple PDFs into one", ToolCategory.PDF),
        ToolDefinition("pdf_split", "PDF Splitter", "Split page range to new PDF", ToolCategory.PDF),
        ToolDefinition("pdf_extract", "PDF Page Extractor", "Save one page as PDF", ToolCategory.PDF),
        ToolDefinition("pdf_rotate", "PDF Page Rotator", "Rotate pages 90°/180°/270°", ToolCategory.PDF),
        ToolDefinition("pdf_watermark", "PDF Watermark", "Stamp text on every page", ToolCategory.PDF),

        // ---------- 3. Finance & Business (18) ----------
        ToolDefinition("gst_discount", "GST Calculator", "CGST, SGST, IGST & Discount", ToolCategory.FINANCE, featured = true),
        ToolDefinition("emi_calc", "Loan / EMI Calc", "Monthly EMI & total interest", ToolCategory.FINANCE),
        ToolDefinition("sip_calc", "SIP Calculator", "Mutual fund wealth estimator", ToolCategory.FINANCE),
        ToolDefinition("fd_calc", "FD Calculator", "Fixed deposit maturity value", ToolCategory.FINANCE),
        ToolDefinition("rd_calc", "RD Calculator", "Recurring deposit returns", ToolCategory.FINANCE),
        ToolDefinition("simple_interest", "Simple Interest", "SI formula & total amount", ToolCategory.FINANCE),
        ToolDefinition("compound_interest", "Compound Interest", "Yearly/monthly compounding", ToolCategory.FINANCE),
        ToolDefinition("ppf_calc", "PPF Calculator", "15-year PPF maturity plan", ToolCategory.FINANCE),
        ToolDefinition("income_tax", "Income Tax Calc", "New/Old regime tax estimate", ToolCategory.FINANCE),
        ToolDefinition("profit_loss", "Profit & Loss", "Cost vs selling price %", ToolCategory.FINANCE),
        ToolDefinition("margin_markup", "Margin & Markup", "Pricing margin calculator", ToolCategory.FINANCE),
        ToolDefinition("percentage_calc", "Percentage Calc", "X% of Y and reverse %", ToolCategory.FINANCE),
        ToolDefinition("percent_change", "Percentage Change", "Increase / decrease rate", ToolCategory.FINANCE),
        ToolDefinition("sale_discount", "Discount Calculator", "Final price & money saved", ToolCategory.FINANCE),
        ToolDefinition("bill_splitter", "Bill Splitter", "Tips & group split amount", ToolCategory.FINANCE),
        ToolDefinition("roi_calc", "ROI Calculator", "Return on investment %", ToolCategory.FINANCE),
        ToolDefinition("break_even", "Break-Even Calc", "Units needed to cover cost", ToolCategory.FINANCE),
        ToolDefinition("fuel_cost", "Fuel Cost Calc", "Trip petrol/diesel estimator", ToolCategory.FINANCE),

        // ---------- 4. Everyday & Date Calculators (16) ----------
        ToolDefinition("calculator", "Calculator", "Fast arithmetic & percent", ToolCategory.EVERYDAY),
        ToolDefinition("sci_calc", "Scientific Calc", "sin, cos, tan, log, sqrt, π", ToolCategory.EVERYDAY),
        ToolDefinition("age_calc", "Age Calculator", "Exact age & next birthday", ToolCategory.EVERYDAY),
        ToolDefinition("date_diff", "Date Difference", "Days between two dates", ToolCategory.EVERYDAY),
        ToolDefinition("add_days", "Add/Sub Days", "Find future or past date", ToolCategory.EVERYDAY),
        ToolDefinition("event_countdown", "Days Countdown", "Days left until any date", ToolCategory.EVERYDAY),
        ToolDefinition("day_of_week", "Day of Week", "Weekday for any birth date", ToolCategory.EVERYDAY),
        ToolDefinition("leap_year", "Leap Year Check", "Check leap & next leap year", ToolCategory.EVERYDAY),
        ToolDefinition("gpa_calc", "GPA / CGPA Calc", "Weighted grade point avg", ToolCategory.EVERYDAY),
        ToolDefinition("cgpa_percent", "CGPA to %", "Convert CGPA ↔ percentage", ToolCategory.EVERYDAY),
        ToolDefinition("marks_grade", "Marks & Grade", "Score % and letter grade", ToolCategory.EVERYDAY),
        ToolDefinition("ratio_solver", "Ratio Solver", "Simplify & solve A:B = C:X", ToolCategory.EVERYDAY),
        ToolDefinition("avg_stats", "Average / Median", "Mean, median, mode & sum", ToolCategory.EVERYDAY),
        ToolDefinition("rule_72", "Rule of 72", "Years to double your money", ToolCategory.EVERYDAY),
        ToolDefinition("electricity_bill", "Electricity Bill", "Watts, hours & unit cost", ToolCategory.EVERYDAY),
        ToolDefinition("time_duration", "Time Duration", "Hours & mins between times", ToolCategory.EVERYDAY),

        // ---------- 5. Health & Fitness (10) ----------
        ToolDefinition("bmi_calc", "BMI Calculator", "Body mass index & category", ToolCategory.HEALTH),
        ToolDefinition("bmr_calc", "BMR Calculator", "Basal metabolic rate", ToolCategory.HEALTH),
        ToolDefinition("tdee_calc", "Daily Calories", "TDEE for maintain/lose/gain", ToolCategory.HEALTH),
        ToolDefinition("ideal_weight", "Ideal Weight", "Healthy target weight range", ToolCategory.HEALTH),
        ToolDefinition("water_intake", "Water Intake", "Daily liters target", ToolCategory.HEALTH),
        ToolDefinition("body_fat", "Body Fat %", "Estimated fat percentage", ToolCategory.HEALTH),
        ToolDefinition("heart_rate", "Heart Rate Zones", "Fat burn & cardio BPM", ToolCategory.HEALTH),
        ToolDefinition("pace_calc", "Running Pace", "Min/km & speed calculator", ToolCategory.HEALTH),
        ToolDefinition("protein_calc", "Protein Intake", "Daily grams by fitness goal", ToolCategory.HEALTH),
        ToolDefinition("sleep_cycle", "Sleep Cycle", "Best wake-up times (90m)", ToolCategory.HEALTH),

        // ---------- 6. Unit Converters (18) ----------
        ToolDefinition("conv_length", "Length Converter", "m, km, cm, ft, inch, mile", ToolCategory.CONVERTERS),
        ToolDefinition("conv_weight", "Weight Converter", "kg, g, mg, lb, oz, ton", ToolCategory.CONVERTERS),
        ToolDefinition("conv_temp", "Temp Converter", "°C, °F and Kelvin", ToolCategory.CONVERTERS),
        ToolDefinition("conv_data", "Data Converter", "B, KB, MB, GB, TB", ToolCategory.CONVERTERS),
        ToolDefinition("conv_time", "Time Converter", "sec, min, hr, day, week", ToolCategory.CONVERTERS),
        ToolDefinition("conv_speed", "Speed Converter", "m/s, km/h, mph, knot", ToolCategory.CONVERTERS),
        ToolDefinition("conv_area", "Area Converter", "sqm, sqft, acre, hectare", ToolCategory.CONVERTERS),
        ToolDefinition("conv_volume", "Volume Converter", "L, mL, gal, cup, fl oz", ToolCategory.CONVERTERS),
        ToolDefinition("conv_pressure", "Pressure Conv", "Pa, bar, psi, atm", ToolCategory.CONVERTERS),
        ToolDefinition("conv_energy", "Energy Converter", "J, kJ, cal, kcal, Wh", ToolCategory.CONVERTERS),
        ToolDefinition("conv_power", "Power Converter", "W, kW, MW, HP", ToolCategory.CONVERTERS),
        ToolDefinition("conv_fuel", "Fuel Economy", "km/L ↔ mpg ↔ L/100km", ToolCategory.CONVERTERS),
        ToolDefinition("conv_angle", "Angle Converter", "deg, rad, grad", ToolCategory.CONVERTERS),
        ToolDefinition("conv_freq", "Frequency Conv", "Hz, kHz, MHz, GHz", ToolCategory.CONVERTERS),
        ToolDefinition("conv_shoe", "Shoe Size Conv", "IN / UK / US / EU chart", ToolCategory.CONVERTERS),
        ToolDefinition("conv_land", "Land Area Conv", "Bigha, Guntha, Acre, SqFt", ToolCategory.CONVERTERS),
        ToolDefinition("roman_num", "Roman Numerals", "123 ↔ CXXIII converter", ToolCategory.CONVERTERS),
        ToolDefinition("num_to_words", "Number to Words", "Indian Lakhs/Crores words", ToolCategory.CONVERTERS),

        // ---------- 7. Text & Writing Tools (17) ----------
        ToolDefinition("word_counter", "Word Counter", "Words, chars & read time", ToolCategory.TEXT),
        ToolDefinition("case_conv", "Case Converter", "UPPER, lower, Title, Sent", ToolCategory.TEXT),
        ToolDefinition("dedupe_lines", "Remove Duplicates", "Delete repeated lines", ToolCategory.TEXT),
        ToolDefinition("sort_lines", "Sort Lines", "A-Z, Z-A or by length", ToolCategory.TEXT),
        ToolDefinition("reverse_text", "Text Reverser", "Reverse chars or words", ToolCategory.TEXT),
        ToolDefinition("clean_spaces", "Space Cleaner", "Remove extra spaces/lines", ToolCategory.TEXT),
        ToolDefinition("find_replace", "Find & Replace", "Bulk replace text offline", ToolCategory.TEXT),
        ToolDefinition("prefix_suffix", "Prefix & Suffix", "Wrap every line cleanly", ToolCategory.TEXT),
        ToolDefinition("line_numbers", "Line Numberer", "Add 1. 2. 3. to lines", ToolCategory.TEXT),
        ToolDefinition("lorem_gen", "Lorem Ipsum", "Generate placeholder copy", ToolCategory.TEXT),
        ToolDefinition("text_repeater", "Text Repeater", "Repeat message N times", ToolCategory.TEXT),
        ToolDefinition("text_hashtags", "Text to Hashtags", "Turn keywords into #tags", ToolCategory.TEXT),
        ToolDefinition("text_slug", "Text to URL Slug", "SEO-friendly kebab-case", ToolCategory.TEXT),
        ToolDefinition("morse_code", "Morse Translator", "Text ↔ Morse dots/dashes", ToolCategory.TEXT),
        ToolDefinition("char_freq", "Char Frequency", "Count top letters & chars", ToolCategory.TEXT),
        ToolDefinition("fancy_text", "Fancy Font Styler", "Bold, Script & Cool Unicode", ToolCategory.TEXT),
        ToolDefinition("quick_notes", "Quick Notes", "Offline scripts & memos", ToolCategory.TEXT),

        // ---------- 8. Developer & Security (14) ----------
        ToolDefinition("password_gen", "Password Gen", "Strong random passwords", ToolCategory.DEVELOPER),
        ToolDefinition("password_check", "Password Check", "Entropy & strength audit", ToolCategory.DEVELOPER),
        ToolDefinition("pin_gen", "PIN Generator", "4–12 digit random PIN", ToolCategory.DEVELOPER),
        ToolDefinition("base64_tool", "Base64 Encode/Dec", "Convert text ↔ Base64", ToolCategory.DEVELOPER),
        ToolDefinition("url_encode", "URL Encode/Dec", "Safe query string encoding", ToolCategory.DEVELOPER),
        ToolDefinition("json_format", "JSON Formatter", "Pretty-print & validate", ToolCategory.DEVELOPER),
        ToolDefinition("hash_md5", "MD5 Hash", "Compute MD5 checksum", ToolCategory.DEVELOPER),
        ToolDefinition("hash_sha1", "SHA-1 Hash", "Compute SHA-1 checksum", ToolCategory.DEVELOPER),
        ToolDefinition("hash_sha256", "SHA-256 Hash", "Compute SHA-256 checksum", ToolCategory.DEVELOPER),
        ToolDefinition("base_conv", "Base Converter", "Bin / Oct / Dec / Hex", ToolCategory.DEVELOPER),
        ToolDefinition("binary_text", "Binary ↔ Text", "01001000 ↔ ASCII text", ToolCategory.DEVELOPER),
        ToolDefinition("uuid_gen", "UUID Generator", "Random UUID v4 batch", ToolCategory.DEVELOPER),
        ToolDefinition("regex_test", "Regex Tester", "Test patterns live offline", ToolCategory.DEVELOPER),
        ToolDefinition("caesar_cipher", "Caesar Cipher", "Shift encrypt & decrypt", ToolCategory.DEVELOPER),

        // ---------- 9. Image & Color Tools (8) ----------
        ToolDefinition("photo_compress", "Photo Compressor", "Reduce KB size & share", ToolCategory.IMAGE_COLOR),
        ToolDefinition("photo_resize", "Photo Resizer", "Custom W×H & presets", ToolCategory.IMAGE_COLOR),
        ToolDefinition("photo_filter", "Photo Filters", "Sepia, B&W, Warm, Cool", ToolCategory.IMAGE_COLOR),
        ToolDefinition("photo_rotate", "Photo Rotate/Flip", "90°/180°/270° & mirror", ToolCategory.IMAGE_COLOR),
        ToolDefinition("color_picker", "Color Picker", "RGB ↔ HEX & presets", ToolCategory.IMAGE_COLOR),
        ToolDefinition("gradient_gen", "Gradient Maker", "2-color preview & HEX", ToolCategory.IMAGE_COLOR),
        ToolDefinition("contrast_check", "Contrast Checker", "WCAG AA/AAA ratio score", ToolCategory.IMAGE_COLOR),
        ToolDefinition("palette_gen", "Palette Generator", "5 matching thumbnail colors", ToolCategory.IMAGE_COLOR),

        // ---------- 10. Time, Utilities & Fun (6) ----------
        ToolDefinition("stopwatch", "Stopwatch", "Start, pause & lap timer", ToolCategory.TIME_FUN),
        ToolDefinition("countdown_timer", "Countdown Timer", "30s to custom countdown", ToolCategory.TIME_FUN),
        ToolDefinition("tally_counter", "Tally Counter", "Saved tap counter +/-", ToolCategory.TIME_FUN),
        ToolDefinition("dice_roller", "Dice Roller", "Roll 1–6 dice instantly", ToolCategory.TIME_FUN),
        ToolDefinition("coin_flip", "Coin Flipper", "Heads or Tails toss", ToolCategory.TIME_FUN),
        ToolDefinition("random_num", "Random Number", "Range picker & lucky draw", ToolCategory.TIME_FUN)
    )

    fun byId(id: String): ToolDefinition? = allTools.find { it.id == id }
}
