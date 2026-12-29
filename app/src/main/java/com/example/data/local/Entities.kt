package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageType {
    TEXT,
    VOICE,
    SKETCH,
    DEBATE_CARD,
    FLASHCARD,
    STUDY_ROOM,
    AUDIO_DUEL,
    TIME_CAPSULE,
    HOLD_PEEK,
    ROUND_RECAP,
    IMAGE,
}

enum class ReadState {
    SENT,
    DELIVERED,
    READ,
    QUEUED,
}

enum class RoundFormat(val labelAr: String) {
    DEBATE("مع / ضد"),
    MEME("حرب الميمز"),
    PREDICTION("توقعات"),
    TRIVIA("تحدي الوقت"),
}

enum class VoiceFx(val labelAr: String) {
    STUDIO("ستوديو"),
    DEEP("عميق"),
    FAST("سريع"),
}

enum class WallpaperTheme(val labelAr: String) {
    MIDNIGHT_LATTICE("زخرفة الليل"),
    EMERALD_GLOW("توهج زمردي"),
    ROYAL_GOLD("ذهبي ملكي"),
    MINIMAL_CLEAN("بسيط هادئ"),
}

enum class AutoDeleteTimer(val labelAr: String, val durationMs: Long) {
    OFF("إيقاف", 0L),
    SEC_30("30 ثانية", 30_000L),
    MIN_5("5 دقائق", 300_000L),
    HOUR_24("24 ساعة", 86_400_000L),
}

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val title: String,
    val decoyTitle: String,
    val subtitle: String,
    val avatarKey: String,
    val isGroup: Boolean = false,
    val isPinned: Boolean = false,
    val isVaultHidden: Boolean = false,
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val lastSeenLabel: String = "آخر ظهور منذ قليل",
    val unreadCount: Int = 0,
    val lastMessagePreview: String = "",
    val lastMessageTimeMs: Long = System.currentTimeMillis(),
    val wallpaperTheme: String = WallpaperTheme.MIDNIGHT_LATTICE.name,
    val slowModeEnabled: Boolean = false,
    val hypeLockEnabled: Boolean = false,
    val vibeScore: Int = 92,
    val memberCount: Int = 2,
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val forkOfMessageId: String? = null,
    val senderName: String,
    val isFromMe: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val readState: String = ReadState.READ.name,
    val messageType: String = MessageType.TEXT.name,
    val reactionsCsv: String = "",
    val replyToPreview: String? = null,
    val isEdited: Boolean = false,
    val isDeleted: Boolean = false,
    val isPinned: Boolean = false,
    val isBookmarked: Boolean = false,
    val voiceDurationSec: Int = 0,
    val voiceFx: String = VoiceFx.STUDIO.name,
    val unlockAtMs: Long = 0L,
    val autoDeleteAtMs: Long = 0L,
    val extraPayload: String = "",
)

@Entity(tableName = "live_rounds")
data class LiveRoundEntity(
    @PrimaryKey val id: String,
    val title: String,
    val format: String = RoundFormat.DEBATE.name,
    val hostName: String,
    val sideAName: String,
    val sideBName: String,
    val sideAVotes: Int,
    val sideBVotes: Int,
    val comboStreak: Int = 1,
    val viewersCount: Int = 240,
    val timeRemainingSec: Int = 90,
    val isActive: Boolean = true,
    val mvpVoter: String = "نادية س.",
    val slowMode: Boolean = false,
    val userVotedSide: String? = null,
    val lastGiftBurst: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey val id: String,
    val authorName: String,
    val avatarKey: String,
    val caption: String,
    val accentIndex: Int = 0,
    val timestampMs: Long = System.currentTimeMillis(),
    val isViewed: Boolean = false,
    val isRecapStory: Boolean = false,
    val viewsCount: Int = 42,
)

@Entity(tableName = "study_items")
data class StudyItemEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val title: String,
    val isDone: Boolean = false,
    val authorName: String = "أنت",
    val note: String = "",
)

@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val chatTitle: String,
    val text: String,
    val createdAtMs: Long = System.currentTimeMillis(),
)
