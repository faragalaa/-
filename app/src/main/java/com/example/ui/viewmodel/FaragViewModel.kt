package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.CatchUpSummary
import com.example.data.ai.DialectTarget
import com.example.data.ai.MoodTone
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AutoDeleteTimer
import com.example.data.local.ChatEntity
import com.example.data.local.DraftEntity
import com.example.data.local.FaragDatabase
import com.example.data.local.FaragSeedData
import com.example.data.local.LiveRoundEntity
import com.example.data.local.MessageEntity
import com.example.data.local.MessageType
import com.example.data.local.PinHasher
import com.example.data.local.PreferencesRepository
import com.example.data.local.ReadState
import com.example.data.local.RoundFormat
import com.example.data.local.StatusEntity
import com.example.data.local.StudyItemEntity
import com.example.data.local.UserPrefs
import com.example.data.local.VoiceFx
import com.example.data.local.WallpaperTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class AiSheetState(
    val isLoading: Boolean = false,
    val summary: CatchUpSummary? = null,
    val translationResult: String? = null,
    val translatedSource: String? = null,
    val activeDialect: DialectTarget = DialectTarget.MSA,
)

class FaragViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val dao = FaragDatabase.getInstance(application).faragDao()
    private val prefsRepo = PreferencesRepository(application)
    val aiRepository: AiRepository = PlaceholderAiRepository()

    val prefs: StateFlow<UserPrefs> = prefsRepo.userPrefs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserPrefs(),
    )

    val allChats: StateFlow<List<ChatEntity>> = dao.observeAllChats().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    val liveRounds: StateFlow<List<LiveRoundEntity>> = dao.observeLiveRounds().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    val statuses: StateFlow<List<StatusEntity>> = dao.observeStatuses().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    val bookmarkedMessages: StateFlow<List<MessageEntity>> = dao.observeBookmarkedMessages().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    val allForkMessages: StateFlow<List<MessageEntity>> = dao.observeAllForkMessages().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    val drafts: StateFlow<List<DraftEntity>> = dao.observeDrafts().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    val sentMessagesCount: StateFlow<Int> = dao.observeSentCount().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0,
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val visibleChats: StateFlow<List<ChatEntity>> = combine(
        allChats,
        searchQuery,
        prefs,
    ) { chats, query, p ->
        val filteredByVault = chats.filter { !it.isVaultHidden }
        if (query.isBlank()) filteredByVault
        else filteredByVault.filter {
            val shownTitle = if (p.disguiseMode) it.decoyTitle else it.title
            shownTitle.contains(query, ignoreCase = true) ||
                it.lastMessagePreview.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultHiddenChats: StateFlow<List<ChatEntity>> = allChats.combine(prefs) { chats, _ ->
        chats.filter { it.isVaultHidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _smartReplies = MutableStateFlow(
        listOf("الله ينور عليك 🔥", "تمام جاهز 🚀", "يلا نفتح جولة مع/ضد!")
    )
    val smartReplies: StateFlow<List<String>> = _smartReplies.asStateFlow()

    private val _aiSheetState = MutableStateFlow(AiSheetState())
    val aiSheetState: StateFlow<AiSheetState> = _aiSheetState.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            prefsRepo.migrateLegacyPinIfNeeded()
            FaragSeedData.ensureSeeded(dao)
        }
        // Live countdown timer for TikTok-style Live Rounds + finalize expired + auto-delete purge
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                dao.tickLiveRounds()
                dao.finalizeExpiredRounds()
                dao.purgeExpiredMessages(System.currentTimeMillis())
            }
        }
    }

    fun emitNotice(message: String) {
        viewModelScope.launch { _snackbarEvents.emit(message) }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun observeChat(chatId: String): Flow<ChatEntity?> = dao.observeChat(chatId)
    fun observeMainMessages(chatId: String): Flow<List<MessageEntity>> = dao.observeMainMessages(chatId)
    fun observeForkMessages(parentId: String): Flow<List<MessageEntity>> = dao.observeForkMessages(parentId)
    fun observePinnedMessage(chatId: String): Flow<MessageEntity?> = dao.observePinnedMessage(chatId)
    fun observeStudyItems(chatId: String): Flow<List<StudyItemEntity>> = dao.observeStudyItems(chatId)

    fun openChat(chatId: String) {
        viewModelScope.launch {
            dao.clearUnread(chatId)
        }
    }

    fun refreshSmartReplies(lastMessage: String) {
        viewModelScope.launch {
            _smartReplies.value = aiRepository.suggestSmartReplies(lastMessage)
        }
    }

    // Profile & Settings
    fun saveProfile(displayName: String, username: String, bio: String, avatarKey: String, customUri: String) {
        viewModelScope.launch {
            prefsRepo.updateProfile(displayName, username, bio, avatarKey, customUri)
            emitNotice("تم حفظ ملفك الشخصي بنجاح ✨")
        }
    }

    fun signOutToSetup() {
        viewModelScope.launch { prefsRepo.setLoggedIn(false) }
    }

    fun toggleDarkMode() {
        viewModelScope.launch { prefsRepo.setDarkMode(!prefs.value.darkMode) }
    }

    fun toggleRtl() {
        viewModelScope.launch { prefsRepo.setRtl(!prefs.value.isRtl) }
    }

    fun toggleDisguiseMode() {
        viewModelScope.launch {
            val next = !prefs.value.disguiseMode
            prefsRepo.setDisguiseMode(next)
            emitNotice(if (next) "تم تفعيل الأسماء المموهة للدردشات 🎭" else "تم إظهار الأسماء الحقيقية")
        }
    }

    fun toggleFocusMode() {
        viewModelScope.launch {
            val next = !prefs.value.focusMode
            prefsRepo.setFocusMode(next)
            emitNotice(if (next) "وضع التركيز / عدم الإزعاج مفعل 🌙" else "تم إيقاف وضع التركيز")
        }
    }

    fun setDefaultAutoDelete(timer: AutoDeleteTimer) {
        viewModelScope.launch {
            prefsRepo.setDefaultAutoDelete(timer)
            emitNotice("المؤقت التلقائي للرسائل الجديدة: ${timer.labelAr}")
        }
    }

    fun toggleVibeMeterOptIn() {
        viewModelScope.launch {
            val next = !prefs.value.vibeMeterOptIn
            prefsRepo.setVibeMeterOptIn(next)
            emitNotice(if (next) "تم تفعيل مقياس الأجواء (اختياري)" else "تم إخفاء مقياس الأجواء")
        }
    }

    fun toggleOfflineMode() {
        viewModelScope.launch {
            val next = !prefs.value.offlineMode
            prefsRepo.setOfflineMode(next)
            emitNotice(if (next) "تم تفعيل وضع عدم الاتصال لتجربة طابور المسودات ✈️" else "عدت متصلاً الآن! يمكنك إرسال المسودات")
        }
    }

    fun dismissPwaBanner() {
        viewModelScope.launch { prefsRepo.dismissPwaBanner() }
    }

    fun unlockVault(pinAttempt: String): Boolean {
        return if (PinHasher.matches(pinAttempt, prefs.value.vaultPinHash)) {
            _isVaultUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun onAppBackgrounded() {
        if (prefs.value.vaultAutoLockEnabled && _isVaultUnlocked.value) {
            _isVaultUnlocked.value = false
        }
    }

    fun toggleVaultAutoLock() {
        viewModelScope.launch {
            val next = !prefs.value.vaultAutoLockEnabled
            prefsRepo.setVaultAutoLock(next)
            emitNotice(if (next) "تم تفعيل القفل التلقائي للخزنة 🔒" else "تم إيقاف القفل التلقائي للخزنة")
        }
    }

    fun updateVaultPin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            viewModelScope.launch {
                prefsRepo.setVaultPin(newPin)
                emitNotice("تم تحديث وتشفير رمز الخزنة بنجاح 🔐")
            }
        }
    }

    fun toggleChatVaultHidden(chat: ChatEntity) {
        viewModelScope.launch {
            val nextHidden = !chat.isVaultHidden
            dao.setChatVaultHidden(chat.id, nextHidden)
            emitNotice(
                if (nextHidden) "تم نقل «${chat.title}» إلى خزنة الخصوصية 🔒"
                else "تم إخراج «${chat.title}» إلى قائمة الدردشات الرئيسية"
            )
        }
    }

    // Chat Management
    fun createChat(title: String, subtitle: String, isGroup: Boolean, hideInVault: Boolean = false) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            val id = "chat_${UUID.randomUUID().toString().take(8)}"
            val now = System.currentTimeMillis()
            val chat = ChatEntity(
                id = id,
                title = cleanTitle,
                decoyTitle = if (isGroup) "مجموعة عمل #${(10..99).random()}" else "جهة اتصال محفوظة",
                subtitle = subtitle.ifBlank { if (isGroup) "مجموعة جديدة" else "متاح على فَرَج شات" },
                avatarKey = if (isGroup) "group_coffee" else "farag",
                isGroup = isGroup,
                isVaultHidden = hideInVault,
                isOnline = true,
                lastSeenLabel = "متصل الآن",
                lastMessagePreview = "بدأت الدردشة — أهلاً بك في فَرَج شات!",
                lastMessageTimeMs = now,
                vibeScore = 95,
                memberCount = if (isGroup) 4 else 2,
            )
            dao.insertChat(chat)
            dao.insertMessage(
                MessageEntity(
                    id = "msg_${UUID.randomUUID().toString().take(8)}",
                    chatId = id,
                    senderName = "النظام",
                    isFromMe = false,
                    text = "تم إنشاء «$cleanTitle» بنجاح. جرّب أدوات الذكاء الاصطناعي أو جولات مع/ضد!",
                    timestampMs = now,
                )
            )
            emitNotice("تم إنشاء الدردشة بنجاح 💬")
        }
    }

    fun toggleChatPin(chat: ChatEntity) {
        viewModelScope.launch {
            dao.updateChat(chat.copy(isPinned = !chat.isPinned))
        }
    }

    fun toggleChatSlowMode(chat: ChatEntity) {
        viewModelScope.launch {
            val next = !chat.slowModeEnabled
            dao.updateChat(chat.copy(slowModeEnabled = next))
            emitNotice(if (next) "تم تفعيل الوضع البطيء للمضيف 🐢" else "تم إيقاف الوضع البطيء")
        }
    }

    fun toggleChatHypeLock(chat: ChatEntity) {
        viewModelScope.launch {
            val next = !chat.hypeLockEnabled
            dao.updateChat(chat.copy(hypeLockEnabled = next))
            emitNotice(if (next) "تم قفل الحماس (مراقبة السبام نشطة) 🔒" else "تم فتح الحماس للجميع 🔥")
        }
    }

    fun updateChatWallpaper(chat: ChatEntity, theme: WallpaperTheme) {
        viewModelScope.launch {
            dao.updateChat(chat.copy(wallpaperTheme = theme.name))
            emitNotice("تم تغيير خلفية الشات إلى: ${theme.labelAr}")
        }
    }

    // Messaging & Offline Draft Queue
    fun sendTextMessage(
        chatId: String,
        chatTitle: String,
        text: String,
        replyToPreview: String? = null,
        forkOfMessageId: String? = null,
        autoDeleteOverride: AutoDeleteTimer? = null,
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        viewModelScope.launch {
            if (prefs.value.offlineMode && forkOfMessageId == null) {
                dao.insertDraft(
                    DraftEntity(
                        id = "draft_${UUID.randomUUID().toString().take(8)}",
                        chatId = chatId,
                        chatTitle = chatTitle,
                        text = clean,
                    )
                )
                emitNotice("تم حفظ الرسالة في طابور المسودات (وضع بدون اتصال) 📥")
                return@launch
            }

            val timer = autoDeleteOverride
                ?: AutoDeleteTimer.entries.firstOrNull { it.name == prefs.value.defaultAutoDelete }
                ?: AutoDeleteTimer.OFF
            val now = System.currentTimeMillis()
            val deleteAt = if (timer.durationMs > 0L) now + timer.durationMs else 0L

            val msg = MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                chatId = chatId,
                forkOfMessageId = forkOfMessageId,
                senderName = prefs.value.displayName,
                isFromMe = true,
                text = clean,
                timestampMs = now,
                readState = ReadState.READ.name,
                replyToPreview = replyToPreview,
                autoDeleteAtMs = deleteAt,
            )
            dao.insertMessage(msg)
            if (forkOfMessageId == null) {
                dao.updateChatLastMessage(chatId, clean.take(60), now)
            }
            refreshSmartReplies(clean)
        }
    }

    fun flushDraftQueue() {
        viewModelScope.launch {
            val pending = drafts.value
            if (pending.isEmpty()) {
                emitNotice("طابور المسودات فارغ")
                return@launch
            }
            val now = System.currentTimeMillis()
            pending.forEachIndexed { idx, draft ->
                dao.insertMessage(
                    MessageEntity(
                        id = "msg_${UUID.randomUUID().toString().take(8)}",
                        chatId = draft.chatId,
                        senderName = prefs.value.displayName,
                        isFromMe = true,
                        text = draft.text,
                        timestampMs = now + idx,
                        readState = ReadState.DELIVERED.name,
                    )
                )
                dao.updateChatLastMessage(draft.chatId, draft.text.take(60), now + idx)
            }
            dao.clearAllDrafts()
            prefsRepo.setOfflineMode(false)
            emitNotice("تم إرسال ${pending.size} مسودات بنجاح! ✅")
        }
    }

    fun sendSingleDraft(draft: DraftEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.insertMessage(
                MessageEntity(
                    id = "msg_${UUID.randomUUID().toString().take(8)}",
                    chatId = draft.chatId,
                    senderName = prefs.value.displayName,
                    isFromMe = true,
                    text = draft.text,
                    timestampMs = now,
                    readState = ReadState.DELIVERED.name,
                )
            )
            dao.updateChatLastMessage(draft.chatId, draft.text.take(60), now)
            dao.deleteDraft(draft.id)
            emitNotice("تم إرسال المسودة إلى «${draft.chatTitle}» ✅")
        }
    }

    fun updateDraft(draft: DraftEntity, newText: String) {
        val clean = newText.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.updateDraftText(draft.id, clean)
            emitNotice("تم تحديث المسودة ✏️")
        }
    }

    fun deleteDraft(id: String) {
        viewModelScope.launch {
            dao.deleteDraft(id)
            emitNotice("تم حذف المسودة من الطابور")
        }
    }

    fun sendImageMessage(chatId: String, uriString: String, caption: String = "") {
        val cleanCaption = caption.trim().ifBlank { "صورة مرفقة" }
        sendRichMessage(
            chatId = chatId,
            type = MessageType.IMAGE,
            text = cleanCaption,
            extraPayload = uriString,
            previewLabel = "🖼️ $cleanCaption",
        )
    }

    fun sendVoiceMessage(
        chatId: String,
        durationSec: Int,
        audioFilePath: String = "",
        voiceFx: VoiceFx = VoiceFx.STUDIO,
    ) {
        val label = if (audioFilePath.isNotBlank()) "رسالة صوتية مسجلة" else "رسالة صوتية"
        sendRichMessage(
            chatId = chatId,
            type = MessageType.VOICE,
            text = label,
            extraPayload = audioFilePath,
            voiceDurationSec = durationSec.coerceAtLeast(1),
            voiceFx = voiceFx,
            previewLabel = "🎙️ رسالة صوتية • ${voiceFx.labelAr}",
        )
    }

    fun sendRichMessage(
        chatId: String,
        type: MessageType,
        text: String,
        extraPayload: String = "",
        voiceDurationSec: Int = 0,
        voiceFx: VoiceFx = VoiceFx.STUDIO,
        unlockAtMs: Long = 0L,
        previewLabel: String,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val msg = MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                chatId = chatId,
                senderName = prefs.value.displayName,
                isFromMe = true,
                text = text,
                timestampMs = now,
                readState = ReadState.READ.name,
                messageType = type.name,
                extraPayload = extraPayload,
                voiceDurationSec = voiceDurationSec,
                voiceFx = voiceFx.name,
                unlockAtMs = unlockAtMs,
            )
            dao.insertMessage(msg)
            dao.updateChatLastMessage(chatId, previewLabel, now)
        }
    }

    fun editMessage(message: MessageEntity, newText: String) {
        val clean = newText.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.updateMessage(message.copy(text = clean, isEdited = true))
            emitNotice("تم تعديل الرسالة ✏️")
        }
    }

    fun deleteMessage(message: MessageEntity) {
        viewModelScope.launch {
            dao.updateMessage(message.copy(isDeleted = true, text = "تم حذف هذه الرسالة"))
            emitNotice("تم حذف الرسالة")
        }
    }

    fun togglePinMessage(message: MessageEntity) {
        viewModelScope.launch {
            val next = !message.isPinned
            dao.updateMessage(message.copy(isPinned = next))
            emitNotice(if (next) "تم تثبيت الرسالة 📌" else "تم إلغاء التثبيت")
        }
    }

    fun toggleBookmarkMessage(message: MessageEntity) {
        viewModelScope.launch {
            val next = !message.isBookmarked
            dao.updateMessage(message.copy(isBookmarked = next))
            emitNotice(if (next) "تم تحويل الرسالة إلى كارت محفوظ 🔖" else "تمت إزالتها من المحفوظات")
        }
    }

    fun addReaction(message: MessageEntity, emoji: String) {
        viewModelScope.launch {
            val map = parseReactions(message.reactionsCsv).toMutableMap()
            map[emoji] = (map[emoji] ?: 0) + 1
            val csv = map.entries.joinToString(",") { "${it.key}:${it.value}" }
            dao.updateMessage(message.copy(reactionsCsv = csv))
        }
    }

    fun voteDebateOrDuel(message: MessageEntity, side: String) {
        viewModelScope.launch {
            val parts = message.extraPayload.split("|")
            if (parts.size < 5) return@launch
            val labelA = parts[0]
            val labelB = parts[1]
            val countA = parts[2].toIntOrNull() ?: 0
            val countB = parts[3].toIntOrNull() ?: 0
            val newA = if (side == "A") countA + 1 else countA
            val newB = if (side == "B") countB + 1 else countB
            dao.updateMessage(
                message.copy(extraPayload = "$labelA|$labelB|$newA|$newB|$side")
            )
            prefsRepo.incrementVotes()
            emitNotice("تم تسجيل صوتك! 🔥")
        }
    }

    // Study Room Checklist
    fun addStudyItem(chatId: String, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.insertStudyItem(
                StudyItemEntity(
                    id = "st_${UUID.randomUUID().toString().take(8)}",
                    chatId = chatId,
                    title = clean,
                    isDone = false,
                    authorName = prefs.value.displayName,
                )
            )
        }
    }

    fun toggleStudyItem(item: StudyItemEntity) {
        viewModelScope.launch { dao.updateStudyItem(item.copy(isDone = !item.isDone)) }
    }

    fun deleteStudyItem(id: String) {
        viewModelScope.launch { dao.deleteStudyItem(id) }
    }

    // AI Co-Pilot Actions (Placeholder backed)
    fun runCatchUpSummary(messages: List<MessageEntity>) {
        viewModelScope.launch {
            _aiSheetState.value = AiSheetState(isLoading = true)
            val summary = aiRepository.summarizeThread(messages.map { it.text })
            _aiSheetState.value = _aiSheetState.value.copy(isLoading = false, summary = summary)
        }
    }

    fun runTranslate(text: String, target: DialectTarget) {
        viewModelScope.launch {
            _aiSheetState.value = _aiSheetState.value.copy(
                isLoading = true,
                translatedSource = text,
                activeDialect = target,
            )
            val result = aiRepository.translate(text, target)
            _aiSheetState.value = _aiSheetState.value.copy(
                isLoading = false,
                translationResult = result,
            )
        }
    }

    suspend fun rephraseDraft(draft: String, mood: MoodTone): String {
        return aiRepository.rephraseMood(draft, mood)
    }

    fun generateAndPostAiDebate(chatId: String, topicHint: String) {
        viewModelScope.launch {
            val d = aiRepository.generateDebateCard(topicHint)
            sendRichMessage(
                chatId = chatId,
                type = MessageType.DEBATE_CARD,
                text = d.topic,
                extraPayload = "${d.sideA}|${d.sideB}|1|0|A",
                previewLabel = "⚔️ كارت مع/ضد: ${d.topic.take(30)}",
            )
            emitNotice("تم نشر كارت النقاش (نموذج تجريبي)")
        }
    }

    fun generateAndPostAiFlashcard(chatId: String, topicHint: String) {
        viewModelScope.launch {
            val card = aiRepository.generateFlashcard(topicHint)
            sendRichMessage(
                chatId = chatId,
                type = MessageType.FLASHCARD,
                text = card.question,
                extraPayload = card.answer,
                previewLabel = "🃏 كارت مراجعة: ${card.question.take(28)}",
            )
            emitNotice("تم نشر كارت الفلاش كارد (نموذج تجريبي)")
        }
    }

    // Live Rounds (TikTok-style PK Battles)
    fun voteRound(round: LiveRoundEntity, side: String) {
        if (!round.isActive || round.timeRemainingSec <= 0) {
            emitNotice("انتهت هذه الجولة — يمكنك إعادتها أو بدء جولة جديدة!")
            return
        }
        viewModelScope.launch {
            val newA = if (side == "A") round.sideAVotes + 1 else round.sideAVotes
            val newB = if (side == "B") round.sideBVotes + 1 else round.sideBVotes
            val newCombo = if (round.userVotedSide == side) round.comboStreak + 1 else 1
            dao.updateLiveRound(
                round.copy(
                    sideAVotes = newA,
                    sideBVotes = newB,
                    comboStreak = newCombo,
                    userVotedSide = side,
                    mvpVoter = if (newCombo >= 3) prefs.value.displayName else round.mvpVoter,
                    viewersCount = round.viewersCount + (1..3).random(),
                )
            )
            prefsRepo.incrementVotes()
        }
    }

    fun endRoundEarly(round: LiveRoundEntity) {
        viewModelScope.launch {
            dao.updateRoundState(round.id, isActive = false, timeRemainingSec = 0)
            emitNotice("تم إنهاء الجولة وإعلان النتيجة النهائية 🏆")
        }
    }

    fun restartRound(round: LiveRoundEntity, durationSec: Int = 120) {
        viewModelScope.launch {
            dao.updateRoundState(round.id, isActive = true, timeRemainingSec = durationSec)
            emitNotice("أُعيد إطلاق الجولة من جديد! 🚀")
        }
    }

    fun shareRoundWinnerToStory(round: LiveRoundEntity) {
        val total = (round.sideAVotes + round.sideBVotes).coerceAtLeast(1)
        val pctA = (round.sideAVotes * 100) / total
        val pctB = 100 - pctA
        val winner = when {
            round.sideAVotes > round.sideBVotes -> round.sideAName
            round.sideBVotes > round.sideAVotes -> round.sideBName
            else -> "تعادل ملحمي!"
        }
        val caption = "🏆 نتيجة جولة لايف: ${round.title}\n" +
            "الفائز: $winner\n" +
            "${round.sideAName}: $pctA%  |  ${round.sideBName}: $pctB%\n" +
            "MVP الجمهور: ${round.mvpVoter}"
        postStatus(caption, isRecap = true)
    }

    fun sendRoundGift(round: LiveRoundEntity, emoji: String) {
        viewModelScope.launch {
            dao.updateLiveRound(
                round.copy(
                    lastGiftBurst = emoji,
                    comboStreak = round.comboStreak + 1,
                    viewersCount = round.viewersCount + 5,
                )
            )
        }
    }

    fun toggleRoundSlowMode(round: LiveRoundEntity) {
        viewModelScope.launch {
            val next = !round.slowMode
            dao.updateLiveRound(round.copy(slowMode = next))
            emitNotice(if (next) "تم تفعيل الوضع البطيء في الجولة 🐢" else "تم فتح التصويت السريع 🔥")
        }
    }

    fun createLiveRound(title: String, format: RoundFormat, sideA: String, sideB: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val round = LiveRoundEntity(
                id = "r_${UUID.randomUUID().toString().take(8)}",
                title = clean,
                format = format.name,
                hostName = prefs.value.displayName,
                sideAName = sideA.ifBlank { "مع ✅" },
                sideBName = sideB.ifBlank { "ضد ❌" },
                sideAVotes = 1,
                sideBVotes = 1,
                comboStreak = 1,
                viewersCount = 18,
                timeRemainingSec = 120,
                isActive = true,
                mvpVoter = prefs.value.displayName,
            )
            dao.insertLiveRound(round)
            emitNotice("انطلقت الجولة اللايف! 🚀")
        }
    }

    fun shareRoundToChat(round: LiveRoundEntity, targetChatId: String) {
        val total = (round.sideAVotes + round.sideBVotes).coerceAtLeast(1)
        val pctA = (round.sideAVotes * 100) / total
        val pctB = 100 - pctA
        sendRichMessage(
            chatId = targetChatId,
            type = MessageType.ROUND_RECAP,
            text = round.title,
            extraPayload = "${round.sideAName}|$pctA|${round.sideBName}|$pctB|${round.mvpVoter}",
            previewLabel = "🏆 ملخص جولة: ${round.title.take(28)}",
        )
        emitNotice("تمت مشاركة ملخص الجولة في الدردشة! 🏆")
    }

    // Statuses & Replay as Story
    fun markStatusViewed(id: String) {
        viewModelScope.launch { dao.markStatusViewed(id) }
    }

    fun postStatus(caption: String, isRecap: Boolean = false) {
        val clean = caption.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.insertStatus(
                StatusEntity(
                    id = "s_${UUID.randomUUID().toString().take(8)}",
                    authorName = prefs.value.displayName,
                    avatarKey = prefs.value.avatarKey,
                    caption = clean,
                    accentIndex = (0..5).random(),
                    timestampMs = System.currentTimeMillis(),
                    isViewed = false,
                    isRecapStory = isRecap,
                    viewsCount = 1,
                )
            )
            emitNotice(if (isRecap) "تم نشر ملخص الجلسة كقصة! 🎬" else "تم نشر حالتك بنجاح ✨")
        }
    }

    fun createReplayStoryFromStats() {
        val p = prefs.value
        val caption = "ملخص جلستي في فَرَج شات 🔥\n" +
            "رسائل أرسلتها: ${sentMessagesCount.value}\n" +
            "كروت محفوظة: ${bookmarkedMessages.value.size}\n" +
            "أصواتي في الجولات: ${p.totalVotesCast} • جولات كسبتها: ${p.roundsWon} 🏆"
        postStatus(caption, isRecap = true)
    }

    companion object {
        fun parseReactions(csv: String): Map<String, Int> {
            if (csv.isBlank()) return emptyMap()
            return csv.split(",").mapNotNull { entry ->
                val idx = entry.indexOf(":")
                if (idx <= 0) null
                else {
                    val emoji = entry.substring(0, idx)
                    val count = entry.substring(idx + 1).toIntOrNull() ?: 1
                    emoji to count
                }
            }.toMap()
        }
    }
}
