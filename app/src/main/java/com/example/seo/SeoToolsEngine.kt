package com.example.seo

import kotlin.math.min

enum class SeoPlatform(val label: String) {
    YOUTUBE("YouTube"),
    INSTAGRAM("Instagram"),
    FACEBOOK("Facebook")
}

enum class SeoNiche(val label: String, val keywords: List<String>) {
    GENERAL("General", listOf("trending", "viral", "tips", "guide", "2025", "creator", "tutorial", "must watch")),
    TECH("Tech", listOf("tech", "gadget", "smartphone", "review", "unboxing", "app", "android", "howto", "tricks")),
    VLOG("Vlog", listOf("vlog", "daily vlog", "lifestyle", "travel", "mini vlog", "day in my life", "aesthetic")),
    GAMING("Gaming", listOf("gaming", "gameplay", "bgmi", "freefire", "esports", "clutch", "pro tips", "live")),
    COOKING("Cooking", listOf("recipe", "cooking", "foodie", "homemade", "tasty", "easy recipe", "kitchen")),
    SHORTS("Shorts/Reels", listOf("shorts", "reels", "viral", "trending", "short video", "fyp", "explore")),
    EDUCATION("Education", listOf("learn", "study", "explained", "facts", "knowledge", "course", "tips")),
    MOTIVATION("Motivation", listOf("motivation", "mindset", "success", "inspiration", "discipline", "quotes")),
    MUSIC("Music", listOf("music", "song", "status", "beats", "remix", "lyrics", "cover", "audio"))
}

enum class SeoLanguage(val label: String) {
    ENGLISH("English"),
    HINGLISH("Hinglish")
}

data class SeoScoreDetail(
    val score: Int,
    val label: String,
    val tips: List<String>
)

data class YouTubeSeoPack(
    val score: SeoScoreDetail,
    val titles: List<String>,
    val description: String,
    val tags: List<String>,
    val tagsCharCount: Int,
    val hashtags: List<String>,
    val thumbnailTexts: List<String>
)

data class InstagramSeoPack(
    val score: SeoScoreDetail,
    val hooks: List<String>,
    val caption: String,
    val broadHashtags: List<String>,
    val nicheHashtags: List<String>,
    val microHashtags: List<String>,
    val allHashtags: List<String>,
    val altText: String,
    val searchKeywords: List<String>
)

data class FacebookSeoPack(
    val score: SeoScoreDetail,
    val postTitle: String,
    val postDescription: String,
    val engagementPrompts: List<String>,
    val hashtags: List<String>
)

object SeoToolsEngine {

    private fun cleanTopic(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").ifBlank { "Video Editing Tips" }

    private fun slug(s: String): String =
        s.lowercase().replace(Regex("[^a-z0-9]"), "")

    private fun titleCase(s: String): String =
        s.split(" ").filter { it.isNotBlank() }.joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

    private fun tokenize(topic: String): List<String> =
        topic.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(" ")
            .filter { it.length >= 2 && it !in STOP_WORDS }
            .distinct()

    private val STOP_WORDS = setOf(
        "the", "and", "for", "with", "from", "that", "this", "your", "into", "over",
        "are", "was", "were", "has", "have", "had", "you", "can", "will", "not", "but",
        "ka", "ki", "ke", "ko", "se", "me", "par", "hai", "hain", "aur", "ya", "bhi", "to"
    )

    private val POWER_WORDS = setOf(
        "best", "easy", "fast", "secret", "free", "pro", "ultimate", "viral", "complete",
        "new", "guide", "tutorial", "step", "hack", "tips", "tricks", "mistake", "power",
        "top", "how", "amazing", "hidden", "latest", "2025", "2026", "kaise", "asani"
    )

    fun generateYouTube(
        rawTopic: String,
        niche: SeoNiche,
        language: SeoLanguage,
        customTitle: String = ""
    ): YouTubeSeoPack {
        val topic = cleanTopic(rawTopic)
        val tc = titleCase(topic)
        val baseSlug = slug(topic).take(24).ifBlank { "youtubevideo" }
        val words = tokenize(topic)

        val titles = if (language == SeoLanguage.HINGLISH) {
            listOf(
                "$tc | Complete Beginner to Pro Guide (Step by Step)",
                "$tc Kaise Karein? 5 Secret Pro Tips jo Viral Karengi",
                "Stop Doing This! $tc Ki Sahi Trick (100% Working)",
                "$tc Tutorial in Hindi | Fast & Easy Method",
                "Top 7 $tc Hacks Jo Har Creator Ko Pata Honi Chahiye"
            )
        } else {
            listOf(
                "$tc — Complete Step-by-Step Guide for Beginners & Pros",
                "How to Master $tc Fast (5 Secrets Nobody Tells You)",
                "Stop Making These $tc Mistakes! (Fix Them Today)",
                "The Ultimate $tc Tutorial — Fast, Easy & High Quality",
                "7 Game-Changing $tc Tips to Boost Your Results"
            )
        }

        val hashtags = buildList {
            add("#$baseSlug")
            niche.keywords.take(3).forEach { kw ->
                val tag = "#${slug(kw)}"
                if (tag.length > 2 && tag !in this) add(tag)
            }
            if (niche == SeoNiche.SHORTS) add("#shorts") else add("#youtube")
            add("#trending")
        }.distinct().take(6)

        val rawTags = buildList {
            add(topic.lowercase())
            add("${topic.lowercase()} tutorial")
            add("how to ${topic.lowercase()}")
            add("best ${topic.lowercase()}")
            add("${topic.lowercase()} tips")
            add("${topic.lowercase()} guide")
            if (language == SeoLanguage.HINGLISH) {
                add("${topic.lowercase()} in hindi")
                add("${topic.lowercase()} kaise kare")
                add("${topic.lowercase()} easy trick")
            } else {
                add("${topic.lowercase()} for beginners")
                add("${topic.lowercase()} step by step")
                add("${topic.lowercase()} tricks")
            }
            niche.keywords.forEach { add(it) }
            words.forEach { w ->
                if (w.length >= 3) add(w)
                add("$w tips")
            }
            add("${niche.label.lowercase()} video")
            add("viral ${niche.label.lowercase()}")
            add("yt creator tips")
        }.map { it.trim() }.filter { it.length >= 2 }.distinct()

        // Respect YouTube's strict 500-character combined tags limit
        val boundedTags = mutableListOf<String>()
        var charTotal = 0
        for (tag in rawTags) {
            val added = if (boundedTags.isEmpty()) tag.length else tag.length + 2
            if (charTotal + added <= 490) {
                boundedTags.add(tag)
                charTotal += added
            } else break
        }

        val description = if (language == SeoLanguage.HINGLISH) {
            buildString {
                appendLine("$tc ke baare me poori detail is video me dekhein! Agar aapko ${niche.label.lowercase()} content pasand hai to ye step-by-step guide aapke bahut kaam aayegi.")
                appendLine()
                appendLine("Is Video Me Aap Seekhenge:")
                appendLine("• $tc ki basics se pro level tak settings")
                appendLine("• Fast results ke liye top ${min(5, boundedTags.size)} hidden tricks")
                appendLine("• Common mistakes jo views kam karti hain")
                appendLine()
                appendLine("Timestamps:")
                appendLine("0:00 Intro — $tc")
                appendLine("0:35 Step 1: Setup & Basics")
                appendLine("1:45 Step 2: Pro Tips & Tricks")
                appendLine("3:00 Final Result & Export Settings")
                appendLine()
                appendLine("Video pasand aayi ho to LIKE, SHARE aur SUBSCRIBE zaroor karein! Comment me batayein aapka next topic kya hona chahiye.")
                appendLine()
                append(hashtags.joinToString(" "))
            }
        } else {
            buildString {
                appendLine("Learn everything about $tc in this clear, step-by-step guide designed for creators who want faster growth and better results.")
                appendLine()
                appendLine("What You Will Learn:")
                appendLine("• Core setup and workflow for $tc")
                appendLine("• Proven ${niche.label.lowercase()} tips to boost retention & reach")
                appendLine("• Common mistakes to avoid for cleaner output")
                appendLine()
                appendLine("Chapters:")
                appendLine("0:00 Intro — $tc")
                appendLine("0:30 Step 1: Getting Started")
                appendLine("1:40 Step 2: Pro Optimization Tips")
                appendLine("2:55 Final Output & Wrap-Up")
                appendLine()
                appendLine("Enjoyed this video? Drop a LIKE, SHARE with a friend, and SUBSCRIBE for more ${niche.label.lowercase()} guides!")
                appendLine()
                append(hashtags.joinToString(" "))
            }
        }

        val thumbTexts = listOf(
            "DO THIS NOW",
            "${words.firstOrNull()?.uppercase() ?: "PRO"} SECRET",
            "100% WORKING",
            "STOP MISTAKES",
            "FAST & EASY"
        )

        val checkTitle = customTitle.trim().ifBlank { titles.first() }
        val score = computeYouTubeScore(checkTitle, topic, description, boundedTags, hashtags)

        return YouTubeSeoPack(
            score = score,
            titles = titles,
            description = description,
            tags = boundedTags,
            tagsCharCount = charTotal,
            hashtags = hashtags,
            thumbnailTexts = thumbTexts
        )
    }

    private fun computeYouTubeScore(
        title: String,
        topic: String,
        description: String,
        tags: List<String>,
        hashtags: List<String>
    ): SeoScoreDetail {
        var pts = 0
        val tips = mutableListOf<String>()

        if (title.length in 40..70) pts += 25 else {
            pts += 12
            tips += "Keep title between 40–70 characters for best CTR."
        }
        val lowerTitle = title.lowercase()
        val firstWord = tokenize(topic).firstOrNull()
        if (firstWord != null && lowerTitle.contains(firstWord)) pts += 20 else {
            tips += "Place your main keyword near the start of the title."
        }
        if (POWER_WORDS.any { lowerTitle.contains(it) }) pts += 15 else {
            tips += "Add a strong power word (Easy, Pro, Guide, Secret)."
        }
        if (title.any { it.isDigit() }) pts += 10 else {
            tips += "Numbers (e.g., 5 Tips, 7 Tricks) lift click-through rate."
        }
        if (description.length >= 220) pts += 15 else tips += "Write at least 220+ chars in description."
        if (tags.size >= 10) pts += 10 else tips += "Aim for 10–18 focused tags under 500 chars."
        if (hashtags.size in 3..6) pts += 5 else tips += "Use 3–6 focused hashtags (avoid stuffing)."

        val finalScore = pts.coerceIn(0, 100)
        val label = when {
            finalScore >= 85 -> "Excellent"
            finalScore >= 65 -> "Strong"
            finalScore >= 45 -> "Needs Polish"
            else -> "Low SEO"
        }
        if (tips.isEmpty()) tips += "Awesome! Your title, tags, and description hit YouTube sweet spots."
        return SeoScoreDetail(finalScore, label, tips)
    }

    fun generateInstagram(
        rawTopic: String,
        niche: SeoNiche,
        language: SeoLanguage
    ): InstagramSeoPack {
        val topic = cleanTopic(rawTopic)
        val tc = titleCase(topic)
        val baseSlug = slug(topic).take(22).ifBlank { "reels" }
        val words = tokenize(topic)

        val hooks = if (language == SeoLanguage.HINGLISH) {
            listOf(
                "99% log $tc me ye galti karte hain — aap mat karna!",
                "Save kar lo! $tc ka sabse easy formula mil gaya",
                "Sirf 30 seconds me $tc seekhna hai? Watch till end!",
                "Ye secret trick try ki kya? $tc next level ho jayega"
            )
        } else {
            listOf(
                "Stop scrolling! This $tc trick changes everything",
                "Save this before you forget — the easiest $tc workflow",
                "99% of creators miss this tiny $tc detail",
                "Master $tc in 30 seconds — watch till the end!"
            )
        }

        val broadHashtags = listOf(
            "#reels", "#reelsinstagram", "#viralreels", "#explorepage",
            "#trending", "#instagood", "#creator", "#contentcreator",
            "#reelitfeelit", "#fyp"
        )
        val nicheHashtags = buildList {
            add("#$baseSlug")
            niche.keywords.forEach { kw ->
                val t = "#${slug(kw)}"
                if (t.length > 2 && t !in this && t !in broadHashtags) add(t)
            }
            add("#${slug(niche.label)}reels")
            add("#${slug(niche.label)}tips")
            add("#${slug(niche.label)}india")
        }.distinct().take(10)

        val microHashtags = buildList {
            words.take(4).forEach { w ->
                add("#${w}tips")
                add("#${w}guide")
                add("#${w}hack")
            }
            add("#${baseSlug}tips")
            add("#${baseSlug}tutorial")
            add("#daily${slug(niche.label)}")
            add("#learn${baseSlug.take(14)}")
        }.distinct().filter { it !in broadHashtags && it !in nicheHashtags }.take(10)

        val allHashtags = (broadHashtags + nicheHashtags + microHashtags).distinct().take(30)

        val caption = if (language == SeoLanguage.HINGLISH) {
            buildString {
                appendLine(hooks.first())
                appendLine()
                appendLine("Is Reel me maine step-by-step bataya hai ki $tc ko fast aur clean kaise karein:")
                appendLine("1. Clean setup se start karo")
                appendLine("2. Sahi timing & framing use karo")
                appendLine("3. Export se pehle final check karo")
                appendLine()
                appendLine("Aise aur ${niche.label.lowercase()} tips ke liye SAVE + FOLLOW kar lo!")
                appendLine("Comment \"YES\" agar full tutorial chahiye.")
                appendLine(".")
                appendLine(".")
                append(allHashtags.joinToString(" "))
            }
        } else {
            buildString {
                appendLine(hooks.first())
                appendLine()
                appendLine("Here is the quick breakdown to nail $tc every single time:")
                appendLine("1. Start with a clean, focused hook")
                appendLine("2. Apply the core ${niche.label.lowercase()} adjustment")
                appendLine("3. Polish the pacing for high retention")
                appendLine()
                appendLine("SAVE this post so you can try it on your next upload & FOLLOW for more!")
                appendLine("Comment \"GUIDE\" if you want part 2.")
                appendLine(".")
                appendLine(".")
                append(allHashtags.joinToString(" "))
            }
        }

        val altText = "$tc — ${niche.label} tutorial Reel showing step-by-step tips for creators."
        val searchKeywords = listOf(
            topic.lowercase(),
            "$topic tutorial".lowercase(),
            "$topic tips".lowercase(),
            "${niche.label} reels".lowercase(),
            "how to $topic".lowercase(),
            "viral ${niche.label} ideas".lowercase()
        ).distinct()

        val score = computeInstagramScore(allHashtags.size, topic, caption)
        return InstagramSeoPack(
            score = score,
            hooks = hooks,
            caption = caption,
            broadHashtags = broadHashtags,
            nicheHashtags = nicheHashtags,
            microHashtags = microHashtags,
            allHashtags = allHashtags,
            altText = altText,
            searchKeywords = searchKeywords
        )
    }

    private fun computeInstagramScore(hashtagCount: Int, topic: String, caption: String): SeoScoreDetail {
        var pts = 0
        val tips = mutableListOf<String>()
        if (hashtagCount in 15..30) pts += 30 else tips += "Use 15–30 balanced broad/niche/micro hashtags."
        if (caption.lowercase().contains(topic.lowercase().take(12))) pts += 25 else tips += "Include your main keyword in line 1."
        if (caption.contains("SAVE", ignoreCase = true) || caption.contains("Save", ignoreCase = true)) pts += 20 else tips += "Add a Save/Share CTA to boost Reels reach."
        if (caption.length in 180..1200) pts += 15 else tips += "Keep captions crisp and structured with line breaks."
        if (caption.contains("Comment", ignoreCase = true)) pts += 10 else tips += "Ask viewers to comment a keyword to spark engagement."
        val finalScore = pts.coerceIn(0, 100)
        val label = when {
            finalScore >= 85 -> "Viral Ready"
            finalScore >= 65 -> "Strong"
            else -> "Needs Polish"
        }
        if (tips.isEmpty()) tips += "Balanced 3-tier hashtags, strong hook, and save/comment CTAs ready!"
        return SeoScoreDetail(finalScore, label, tips)
    }

    fun generateFacebook(
        rawTopic: String,
        niche: SeoNiche,
        language: SeoLanguage
    ): FacebookSeoPack {
        val topic = cleanTopic(rawTopic)
        val tc = titleCase(topic)
        val baseSlug = slug(topic).take(22).ifBlank { "facebookvideo" }

        val postTitle = if (language == SeoLanguage.HINGLISH) {
            "$tc — Easy Step-by-Step Trick (${niche.label} Special)"
        } else {
            "$tc — Simple Tips That Actually Work (${niche.label} Guide)"
        }

        val hashtags = buildList {
            add("#$baseSlug")
            add("#${slug(niche.label)}")
            niche.keywords.take(3).forEach { kw ->
                val t = "#${slug(kw)}"
                if (t.length > 2 && t !in this) add(t)
            }
            add("#facebookreels")
            add("#viral")
        }.distinct().take(6)

        val prompts = if (language == SeoLanguage.HINGLISH) {
            listOf(
                "Aap $tc kaise karte hain? Comment me apna favorite tip share karein!",
                "Agar ye video helpful lagi ho to 1 friend ko tag karein jisko iski zaroorat hai",
                "Next video kis topic par banau? 1 = Beginner Guide, 2 = Pro Tricks"
            )
        } else {
            listOf(
                "Which of these $tc tips surprised you most? Drop your answer below!",
                "Tag a friend who needs to see this quick guide today!",
                "Want a deeper part 2? Comment \"YES\" below!"
            )
        }

        val postDescription = if (language == SeoLanguage.HINGLISH) {
            buildString {
                appendLine("$tc ab bahut aasan hai! Is short video me step-by-step dekhein ki bina mushkil ke best result kaise paayein.")
                appendLine()
                appendLine("Video pasand aaye to SHARE karein, page ko FOLLOW karein, aur apna sawal comment me poochhein.")
                appendLine()
                append(hashtags.joinToString(" "))
            }
        } else {
            buildString {
                appendLine("Looking for a fast, simple way to master $tc? Watch this quick breakdown and apply it right away.")
                appendLine()
                appendLine("Like & SHARE with someone who will find this useful, and FOLLOW for daily ${niche.label.lowercase()} videos!")
                appendLine()
                append(hashtags.joinToString(" "))
            }
        }

        val score = SeoScoreDetail(
            score = if (hashtags.size in 4..7 && postTitle.isNotBlank()) 90 else 72,
            label = "Reach Ready",
            tips = listOf(
                "Facebook favors concise, shareable text with 4–6 clean hashtags.",
                "Pin your top engagement prompt as the first comment to boost watch time."
            )
        )

        return FacebookSeoPack(
            score = score,
            postTitle = postTitle,
            postDescription = postDescription,
            engagementPrompts = prompts,
            hashtags = hashtags
        )
    }
}
