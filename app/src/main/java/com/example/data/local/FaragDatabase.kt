package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatEntity::class,
        MessageEntity::class,
        LiveRoundEntity::class,
        StatusEntity::class,
        StudyItemEntity::class,
        DraftEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class FaragDatabase : RoomDatabase() {
    abstract fun faragDao(): FaragDao

    companion object {
        @Volatile
        private var INSTANCE: FaragDatabase? = null

        fun getInstance(context: Context): FaragDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FaragDatabase::class.java,
                    "farag_chat_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object FaragSeedData {
    suspend fun ensureSeeded(dao: FaragDao) {
        if (dao.countChats() > 0) return
        val now = System.currentTimeMillis()
        val min = 60_000L

        val chats = listOf(
            ChatEntity(
                id = "chat_shilla",
                title = "شلة القهوة والكود 🔥",
                decoyTitle = "تقارير المبيعات الربع سنوية",
                subtitle = "نادية، يوسف، كريم، أنت",
                avatarKey = "group_coffee",
                isGroup = true,
                isPinned = true,
                isOnline = true,
                isTyping = true,
                lastSeenLabel = "4 متصلين الآن",
                unreadCount = 3,
                lastMessagePreview = "⚔️ جولة لايف: الكشري ولا الملوخية؟ صوّتوا!",
                lastMessageTimeMs = now - 2 * min,
                wallpaperTheme = WallpaperTheme.MIDNIGHT_LATTICE.name,
                vibeScore = 96,
                memberCount = 8,
            ),
            ChatEntity(
                id = "chat_nadia",
                title = "نادية سامي",
                decoyTitle = "أ. نادية — الموارد البشرية",
                subtitle = "مصممة منتجات",
                avatarKey = "nadia",
                isPinned = true,
                isOnline = true,
                lastSeenLabel = "متصلة الآن",
                unreadCount = 1,
                lastMessagePreview = "🎙️ رسالة صوتية (0:18) • ستوديو",
                lastMessageTimeMs = now - 9 * min,
                wallpaperTheme = WallpaperTheme.EMERALD_GLOW.name,
                vibeScore = 98,
                memberCount = 2,
            ),
            ChatEntity(
                id = "chat_study",
                title = "غرفة المذاكرة الذكية 📚",
                decoyTitle = "ملاحظات الاجتماع الأسبوعي",
                subtitle = "تحضير مشروع التخرج",
                avatarKey = "group_study",
                isGroup = true,
                isOnline = true,
                lastSeenLabel = "6 أعضاء متصلين",
                unreadCount = 2,
                lastMessagePreview = "🃏 كارت مراجعة: الفرق بين StateFlow و SharedFlow",
                lastMessageTimeMs = now - 28 * min,
                wallpaperTheme = WallpaperTheme.ROYAL_GOLD.name,
                vibeScore = 94,
                memberCount = 6,
            ),
            ChatEntity(
                id = "chat_youssef",
                title = "يوسف المخرج",
                decoyTitle = "فواتير الموردين",
                subtitle = "مونتير وصانع محتوى",
                avatarKey = "youssef",
                isOnline = false,
                lastSeenLabel = "آخر ظهور منذ 15 د",
                unreadCount = 0,
                lastMessagePreview = "🎧 تحدي الصوت: مين نزل التايمنج أحسن؟",
                lastMessageTimeMs = now - 55 * min,
                wallpaperTheme = WallpaperTheme.MINIMAL_CLEAN.name,
                vibeScore = 89,
                memberCount = 2,
            ),
            ChatEntity(
                id = "chat_vault_vip",
                title = "الخط الساخن VIP 🔒",
                decoyTitle = "أرشيف الضرائب 2026",
                subtitle = "دردشة مخفية داخل الخزنة",
                avatarKey = "vault_vip",
                isGroup = false,
                isVaultHidden = true,
                isOnline = true,
                lastSeenLabel = "مشفرة محلياً",
                unreadCount = 1,
                lastMessagePreview = "⏳ كبسولة زمنية مقفلة — رسالة مفاجأة",
                lastMessageTimeMs = now - 12 * min,
                wallpaperTheme = WallpaperTheme.ROYAL_GOLD.name,
                vibeScore = 99,
                memberCount = 2,
            ),
            ChatEntity(
                id = "chat_kareem",
                title = "كريم علي",
                decoyTitle = "خدمة الصيانة",
                subtitle = "مهندس شبكات",
                avatarKey = "kareem",
                isOnline = true,
                lastSeenLabel = "متصل الآن",
                unreadCount = 0,
                lastMessagePreview = "تحذير! وصلني رابط غريب http://free-gift-login.xyz",
                lastMessageTimeMs = now - 140 * min,
                wallpaperTheme = WallpaperTheme.MIDNIGHT_LATTICE.name,
                vibeScore = 84,
                memberCount = 2,
            ),
        )

        val messages = listOf(
            // الشلة
            MessageEntity(
                id = "m1",
                chatId = "chat_shilla",
                senderName = "يوسف",
                isFromMe = false,
                text = "يا جدعان فينكم النهاردة؟ القهوة بردت واحنا لسه بنختار هنقضي الويك إند فين!",
                timestampMs = now - 42 * min,
                reactionsCsv = "😂:3,🔥:2",
                isPinned = true,
            ),
            MessageEntity(
                id = "m2",
                chatId = "chat_shilla",
                senderName = "نادية",
                isFromMe = false,
                text = "أهم حاجة بلاش نتأخر، ونفتح جولة مع/ضد علشان نخلص الخناقة الأزلية 😂",
                timestampMs = now - 35 * min,
                replyToPreview = "يا جدعان فينكم النهاردة؟...",
                reactionsCsv = "👍:4,❤️:2",
            ),
            MessageEntity(
                id = "m3",
                chatId = "chat_shilla",
                senderName = "أنت",
                isFromMe = true,
                text = "تمام، فتحتلكم كارت تصويت سريع، صوتوا دلوقتي عشان نحجز بدري!",
                timestampMs = now - 25 * min,
                readState = ReadState.READ.name,
                reactionsCsv = "🚀:3",
            ),
            MessageEntity(
                id = "m4",
                chatId = "chat_shilla",
                senderName = "نادية",
                isFromMe = false,
                text = "هل الكشري أحلى أكل في السهر ولا الملوخية بالطشة؟",
                timestampMs = now - 18 * min,
                messageType = MessageType.DEBATE_CARD.name,
                extraPayload = "الكشري المصري|الملوخية بالطشة|68|32|me_none",
                reactionsCsv = "🔥:5,😂:4",
                isBookmarked = true,
            ),
            MessageEntity(
                id = "m5",
                chatId = "chat_shilla",
                senderName = "كريم",
                isFromMe = false,
                text = "اسمعوا الفويس ده بسرعة قبل ما يطير، فيه بلوت تويست!",
                timestampMs = now - 10 * min,
                messageType = MessageType.VOICE.name,
                voiceDurationSec = 14,
                voiceFx = VoiceFx.DEEP.name,
            ),
            MessageEntity(
                id = "m6",
                chatId = "chat_shilla",
                senderName = "يوسف",
                isFromMe = false,
                text = "اضغط مطولاً لتشوف كود الخصم السري للكافيه ☕✨",
                timestampMs = now - 6 * min,
                messageType = MessageType.HOLD_PEEK.name,
                extraPayload = "الكود السري: FARAG-2026 (خصم 40% لأول 4 يوصلوا!)",
            ),
            MessageEntity(
                id = "m7",
                chatId = "chat_shilla",
                senderName = "أنت",
                isFromMe = true,
                text = "فكرة عبقرية! هفرّع رسالة القهوة عشان نحط اللوكيشن من غير ما نزحم الشات.",
                timestampMs = now - 4 * min,
                readState = ReadState.READ.name,
            ),
            // Forked thread reply on m1
            MessageEntity(
                id = "m1_fork_1",
                chatId = "chat_shilla",
                forkOfMessageId = "m1",
                senderName = "كريم",
                isFromMe = false,
                text = "أقترح كافيه الزمالك، الـ Wi-Fi هناك سريع والجو هادي.",
                timestampMs = now - 20 * min,
            ),
            MessageEntity(
                id = "m1_fork_2",
                chatId = "chat_shilla",
                forkOfMessageId = "m1",
                senderName = "أنت",
                isFromMe = true,
                text = "موافق 100% — هتجمع الساعة 7 مساءً هناك.",
                timestampMs = now - 15 * min,
            ),
            // Nadia 1-on-1
            MessageEntity(
                id = "mn1",
                chatId = "chat_nadia",
                senderName = "نادية",
                isFromMe = false,
                text = "أهلاً يا فرج! شوفت التصميم الجديد لشاشة الجولات اللايف؟ الألوان النيون مع العربي طالعة تحفة 😍",
                timestampMs = now - 30 * min,
                reactionsCsv = "❤️:1,🔥:1",
            ),
            MessageEntity(
                id = "mn2",
                chatId = "chat_nadia",
                senderName = "أنت",
                isFromMe = true,
                text = "أيوه جامدة جداً! لسه هنضيف ميزة الرسم المباشر على السبورة جوه الشات كمان.",
                timestampMs = now - 22 * min,
                readState = ReadState.READ.name,
            ),
            MessageEntity(
                id = "mn3",
                chatId = "chat_nadia",
                senderName = "نادية",
                isFromMe = false,
                text = "رسمة سريعة للواجهة",
                timestampMs = now - 15 * min,
                messageType = MessageType.SKETCH.name,
                extraPayload = "0.2,0.5;0.3,0.25;0.5,0.2;0.7,0.35;0.8,0.55;0.6,0.75;0.35,0.75;0.2,0.5|0.35,0.45;0.45,0.45|0.55,0.45;0.65,0.45|0.38,0.62;0.5,0.7;0.62,0.62",
            ),
            MessageEntity(
                id = "mn4",
                chatId = "chat_nadia",
                senderName = "نادية",
                isFromMe = false,
                text = "تفاصيل التعديل في الفويس ده",
                timestampMs = now - 9 * min,
                messageType = MessageType.VOICE.name,
                voiceDurationSec = 18,
                voiceFx = VoiceFx.STUDIO.name,
            ),
            // Study Room
            MessageEntity(
                id = "ms1",
                chatId = "chat_study",
                senderName = "نادية",
                isFromMe = false,
                text = "غرفة مراجعة Jetpack Compose و Kotlin Coroutines",
                timestampMs = now - 60 * min,
                messageType = MessageType.STUDY_ROOM.name,
                extraPayload = "جلسة مراجعة السهرة — 9:00 م|مشاركة ملخص Slides + تحدي كويز",
            ),
            MessageEntity(
                id = "ms2",
                chatId = "chat_study",
                senderName = "أنت",
                isFromMe = true,
                text = "ما الفرق الأساسي بين StateFlow و SharedFlow؟",
                timestampMs = now - 28 * min,
                messageType = MessageType.FLASHCARD.name,
                extraPayload = "StateFlow يحمل قيمة حالة حالية دائماً ويعمل conflation، بينما SharedFlow مخصص للأحداث المتعددة (events) مع replay قابل للضبط.",
                isBookmarked = true,
            ),
            // Youssef Audio Duel
            MessageEntity(
                id = "my1",
                chatId = "chat_youssef",
                senderName = "يوسف",
                isFromMe = false,
                text = "تحدي تايمنج الصوت (10 ثواني): مين أظبط دخلة ميم؟",
                timestampMs = now - 55 * min,
                messageType = MessageType.AUDIO_DUEL.name,
                extraPayload = "دخلة الكوميديا 🥁|دخلة الدراما ⚡|14|9|none",
            ),
            // Vault VIP
            MessageEntity(
                id = "mv1",
                chatId = "chat_vault_vip",
                senderName = "نادية",
                isFromMe = false,
                text = "رسالة كبسولة زمنية خاصة للسنة الجديدة 🎁",
                timestampMs = now - 12 * min,
                messageType = MessageType.TIME_CAPSULE.name,
                unlockAtMs = now + 120 * 1000L,
                extraPayload = "افتكر وعدنا نطلق أول منتج عربي متكامل سوا السنه دي! 🚀✨",
            ),
            // Kareem anti-spoof link
            MessageEntity(
                id = "mk1",
                chatId = "chat_kareem",
                senderName = "كريم",
                isFromMe = false,
                text = "تحذير! وصلني رابط غريب http://free-gift-login.xyz — بلاش حد يفتحه، نظام الحماية في فَرَج شات علّم عليه!",
                timestampMs = now - 140 * min,
            ),
        )

        val rounds = listOf(
            LiveRoundEntity(
                id = "r1",
                title = "الخناقة الأزلية: الكشري ولا الملوخية؟",
                format = RoundFormat.DEBATE.name,
                hostName = "فرج علاء",
                sideAName = "الكشري 🔥",
                sideBName = "الملوخية 💚",
                sideAVotes = 1842,
                sideBVotes = 1529,
                comboStreak = 4,
                viewersCount = 1280,
                timeRemainingSec = 115,
                isActive = true,
                mvpVoter = "نادية سامي",
            ),
            LiveRoundEntity(
                id = "r2",
                title = "توقع نتيجة الديربي الليلة — مين يفوز؟",
                format = RoundFormat.PREDICTION.name,
                hostName = "يوسف المخرج",
                sideAName = "الأهلي 🦅",
                sideBName = "الزمالك 🏹",
                sideAVotes = 3420,
                sideBVotes = 2890,
                comboStreak = 7,
                viewersCount = 4150,
                timeRemainingSec = 240,
                isActive = true,
                mvpVoter = "كريم علي",
            ),
            LiveRoundEntity(
                id = "r3",
                title = "حرب الميمز: أحسن تعليق على «النت فصل وقت الديدلاين»",
                format = RoundFormat.MEME.name,
                hostName = "نادية سامي",
                sideAName = "هشرب شاي وأنسي",
                sideBName = "الراوتر بيتأمر عليا",
                sideAVotes = 610,
                sideBVotes = 895,
                comboStreak = 2,
                viewersCount = 670,
                timeRemainingSec = 78,
                isActive = true,
                mvpVoter = "يوسف م.",
            ),
            LiveRoundEntity(
                id = "r4",
                title = "تحدي الوقت: Kotlin Coroutines ولا Java Threads؟",
                format = RoundFormat.TRIVIA.name,
                hostName = "غرفة المذاكرة",
                sideAName = "Coroutines ⚡",
                sideBName = "Threads 🧵",
                sideAVotes = 940,
                sideBVotes = 185,
                comboStreak = 9,
                viewersCount = 520,
                timeRemainingSec = 52,
                isActive = true,
                mvpVoter = "أنت",
            ),
        )

        val statuses = listOf(
            StatusEntity(
                id = "s1",
                authorName = "نادية سامي",
                avatarKey = "nadia",
                caption = "لايف جولة الكشري وصلت لأكتر من 3000 صوت في دقيقتين! 🔥🚀",
                accentIndex = 0,
                timestampMs = now - 20 * min,
                viewsCount = 89,
            ),
            StatusEntity(
                id = "s2",
                authorName = "يوسف المخرج",
                avatarKey = "youssef",
                caption = "كواليس تحدي الصوت الجديد — جاهزين للضحك؟ 🎧😂",
                accentIndex = 1,
                timestampMs = now - 75 * min,
                viewsCount = 64,
            ),
            StatusEntity(
                id = "s3",
                authorName = "كريم علي",
                avatarKey = "kareem",
                caption = "نظام حماية الروابط صدّ 3 روابط تصيّد النهاردة 🛡️",
                accentIndex = 2,
                timestampMs = now - 160 * min,
                viewsCount = 51,
            ),
            StatusEntity(
                id = "s4",
                authorName = "غرفة المذاكرة",
                avatarKey = "group_study",
                caption = "ملخص Kotlin Flow نزل في الكروت المحفوظة 📚✨",
                accentIndex = 3,
                timestampMs = now - 240 * min,
                isViewed = true,
                viewsCount = 112,
            ),
        )

        val studyItems = listOf(
            StudyItemEntity("st1", "chat_study", "مراجعة StateFlow و SharedFlow", true, "نادية"),
            StudyItemEntity("st2", "chat_study", "تطبيق Room مع KSP و Flow", true, "أنت"),
            StudyItemEntity("st3", "chat_study", "اختبار تحدي الوقت في الجولات", false, "كريم"),
            StudyItemEntity("st4", "chat_study", "رفع العرض التقديمي النهائي", false, "يوسف"),
        )

        dao.insertChats(chats)
        dao.insertMessages(messages)
        dao.insertLiveRounds(rounds)
        dao.insertStatuses(statuses)
        dao.insertStudyItems(studyItems)
    }
}
