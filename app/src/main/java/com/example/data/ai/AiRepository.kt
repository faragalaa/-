package com.example.data.ai

import kotlinx.coroutines.delay

enum class DialectTarget(val labelAr: String) {
    EGYPTIAN("مصري"),
    MSA("فصحى"),
    ENGLISH("English"),
}

enum class MoodTone(val labelAr: String) {
    FORMAL("رسمي"),
    BANTER("هزار"),
    SHORT("مختصر"),
}

data class CatchUpSummary(
    val bullets: List<String>,
    val actionItems: List<String>,
    val isPlaceholder: Boolean = true,
)

data class GeneratedDebate(
    val topic: String,
    val sideA: String,
    val sideB: String,
    val isPlaceholder: Boolean = true,
)

data class GeneratedFlashcard(
    val question: String,
    val answer: String,
    val isPlaceholder: Boolean = true,
)

/**
 * Single AI interface for Farag Chat Co-Pilot features.
 * Currently backed by [PlaceholderAiRepository] because Firebase AI Logic setup was declined.
 */
interface AiRepository {
    val requiresFirebaseSetup: Boolean
    suspend fun translate(text: String, target: DialectTarget): String
    suspend fun summarizeThread(messages: List<String>): CatchUpSummary
    suspend fun rephraseMood(draft: String, mood: MoodTone): String
    suspend fun suggestSmartReplies(lastMessage: String): List<String>
    suspend fun generateDebateCard(topicHint: String): GeneratedDebate
    suspend fun generateFlashcard(topicHint: String): GeneratedFlashcard
}

/**
 * Clearly labeled placeholder implementation used while Firebase AI Logic is not enabled.
 * No direct Gemini REST API calls or embedded API keys are used.
 */
class PlaceholderAiRepository : AiRepository {
    override val requiresFirebaseSetup: Boolean = true

    override suspend fun translate(text: String, target: DialectTarget): String {
        delay(220)
        val trimmed = text.trim().ifBlank { "أهلاً يا شباب!" }
        return when (target) {
            DialectTarget.EGYPTIAN -> "[تجريبي • مصري]: يا باشا، \"${trimmed.take(70)}\" — الكلام زي الفل ويلا نكمّل!"
            DialectTarget.MSA -> "[تجريبي • فصحى]: المقصود بالرسالة: «${trimmed.take(70)}»، مع تأكيد الاتفاق على الخطوات القادمة."
            DialectTarget.ENGLISH -> "[Sample • EN]: \"${trimmed.take(70)}\" — (Live Gemini translation activates once Firebase is enabled.)"
        }
    }

    override suspend fun summarizeThread(messages: List<String>): CatchUpSummary {
        delay(320)
        val count = messages.size
        return CatchUpSummary(
            bullets = listOf(
                "نموذج تجريبي ($count رسالة): الاتفاق العام على التجمع مبكراً وتحديد المكان بدون تأخير.",
                "كاشف الهبد: الجدل الأكبر كان حول الكشري مقابل الملوخية — النتيجة الحالية تميل لصالح الكشري.",
                "مشاركة كود خصم وملاحظة صوتية مع اقتراح تفريع اللوكيشن في غرفة فرعية.",
            ),
            actionItems = listOf(
                "تثبيت موقع اللقاء داخل الفرع الجانبي",
                "إنهاء التصويت وإعلان النتيجة كقصة",
                "تفعيل Firebase AI Logic للحصول على تلخيص Gemini الحقيقي",
            ),
            isPlaceholder = true,
        )
    }

    override suspend fun rephraseMood(draft: String, mood: MoodTone): String {
        delay(180)
        val base = draft.trim().ifBlank { "هنتقابل النهاردة الساعة 7" }
        return when (mood) {
            MoodTone.FORMAL -> "[تجريبي]: أود التأكيد على موعدنا اليوم: $base، مع خالص التقدير."
            MoodTone.BANTER -> "[تجريبي]: يلا يا عم من غير كسل 😄 $base واللي يتأخر عليه القهوة!"
            MoodTone.SHORT -> "[تجريبي]: تأكيد: ${base.take(36)} 👍"
        }
    }

    override suspend fun suggestSmartReplies(lastMessage: String): List<String> {
        return when {
            "فويس" in lastMessage || "صوت" in lastMessage -> listOf(
                "حاضر هسمعه حالاً 🎧",
                "جامد! بلوت تويست فعلاً 😂",
                "لخصلي في سطر سريع",
            )
            "؟" in lastMessage -> listOf(
                "موافق 100% 👍",
                "نفتحها جولة مع/ضد!",
                "خليني أشوف وأرد عليك",
            )
            else -> listOf(
                "الله ينور عليك 🔥",
                "تمام جاهز 🚀",
                "يلا نبدأ جولة!",
            )
        }
    }

    override suspend fun generateDebateCard(topicHint: String): GeneratedDebate {
        delay(200)
        val clean = topicHint.trim().ifBlank { "العمل عن بُعد أم المكتب؟" }
        return GeneratedDebate(
            topic = "[تجريبي] $clean",
            sideA = "مع الفكرة ✅",
            sideB = "ضد الفكرة ❌",
            isPlaceholder = true,
        )
    }

    override suspend fun generateFlashcard(topicHint: String): GeneratedFlashcard {
        delay(200)
        val topic = topicHint.trim().ifBlank { "Jetpack Compose" }
        return GeneratedFlashcard(
            question = "[تجريبي] ما أهم ميزة في $topic؟",
            answer = "يبني واجهات تفاعلية حديثة بسرعة عبر دوال Declarative مع إعادة تركيب ذكية (Recomposition). فعّل Firebase لتوليد بطاقات Gemini مخصصة.",
            isPlaceholder = true,
        )
    }
}

data class LinkSafetyReport(
    val url: String,
    val isSuspicious: Boolean,
    val reasons: List<String>,
)

object LinkGuardAnalyzer {
    private val urlRegex = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)
    private val suspiciousTlds = listOf(".xyz", ".top", ".click", ".zip", ".ru", ".tk", ".ml")
    private val phishingKeywords = listOf("free-gift", "verify-bank", "login-", "prize", "claim-now", "urgent-pass", "bit.ly", "tinyurl")

    fun extractUrls(text: String): List<String> = urlRegex.findAll(text).map { it.value.trimEnd('.', ',', ')', '،') }.toList()

    fun inspect(rawUrl: String): LinkSafetyReport {
        val url = rawUrl.trim()
        val lower = url.lowercase()
        val reasons = mutableListOf<String>()
        if (lower.startsWith("http://")) {
            reasons.add("رابط غير مشفّر (HTTP بدلاً من HTTPS)")
        }
        if (suspiciousTlds.any { lower.contains(it) }) {
            reasons.add("نطاق مشبوه شائع في روابط التصيّد")
        }
        if (phishingKeywords.any { lower.contains(it) }) {
            reasons.add("يحتوي على كلمات خداع أو رابط مختصر مخفي")
        }
        if (Regex("""https?://\d+\.\d+\.\d+\.\d+""").containsMatchIn(lower)) {
            reasons.add("يشير مباشرة إلى عنوان IP بدلاً من نطاق موثوق")
        }
        return LinkSafetyReport(
            url = url,
            isSuspicious = reasons.isNotEmpty(),
            reasons = reasons,
        )
    }

    fun inspectTextForRiskyLink(text: String): LinkSafetyReport? {
        return extractUrls(text).map { inspect(it) }.firstOrNull { it.isSuspicious }
    }
}
