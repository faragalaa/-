package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.DialectTarget
import com.example.data.ai.LinkGuardAnalyzer
import com.example.data.ai.LinkSafetyReport
import com.example.data.local.MessageEntity
import com.example.data.local.MessageType
import com.example.data.local.ReadState
import com.example.data.local.UserPrefs
import com.example.data.local.VoiceFx
import com.example.data.local.WallpaperTheme
import com.example.data.media.VoiceNoteRecorder
import com.example.ui.components.AntiSpoofWarningDialog
import com.example.ui.components.FaragAvatar
import com.example.ui.components.TypingPulseText
import com.example.ui.components.formatCountdown
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.LocalFaragColors
import com.example.ui.viewmodel.FaragViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatDetailScreen(
    chatId: String,
    viewModel: FaragViewModel,
    prefs: UserPrefs,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(chatId) { viewModel.openChat(chatId) }

    val chat by viewModel.observeChat(chatId).collectAsStateWithLifecycle(initialValue = null)
    val messages by viewModel.observeMainMessages(chatId).collectAsStateWithLifecycle(initialValue = emptyList())
    val pinnedMessage by viewModel.observePinnedMessage(chatId).collectAsStateWithLifecycle(initialValue = null)
    val studyItems by viewModel.observeStudyItems(chatId).collectAsStateWithLifecycle(initialValue = emptyList())
    val allForks by viewModel.allForkMessages.collectAsStateWithLifecycle()
    val smartReplies by viewModel.smartReplies.collectAsStateWithLifecycle()
    val aiState by viewModel.aiSheetState.collectAsStateWithLifecycle()

    val shownTitle = chat?.let { if (prefs.disguiseMode) it.decoyTitle else it.title } ?: "الدردشة"
    val faragColors = LocalFaragColors.current
    val listState = rememberLazyListState()

    var composerText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var editingTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var actionTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var forkTarget by remember { mutableStateOf<MessageEntity?>(null) }
    var riskyLinkReport by remember { mutableStateOf<LinkSafetyReport?>(null) }

    val context = LocalContext.current
    val recorder = remember(context) { VoiceNoteRecorder(context) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.sendImageMessage(chatId = chatId, uriString = uri.toString())
        }
    }

    val micDeniedMsg = stringResource(R.string.voice_permission_denied)
    val startAudioRecording = {
        val file = recorder.start()
        if (file != null) {
            isRecording = true
            recordingSeconds = 0
        } else {
            viewModel.emitNotice("تعذّر بدء التسجيل — تم إرسال ملاحظة صوتية تجريبية بدلاً من ذلك")
            viewModel.sendVoiceMessage(chatId = chatId, durationSec = (8..20).random(), voiceFx = VoiceFx.STUDIO)
        }
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAudioRecording()
        } else {
            viewModel.emitNotice(micDeniedMsg)
        }
    }

    DisposableEffect(chatId) {
        onDispose { recorder.stopAndDiscard() }
    }

    LaunchedEffect(isRecording) {
        if (!isRecording) return@LaunchedEffect
        while (isRecording) {
            delay(1000L)
            recordingSeconds += 1
        }
    }

    var showMenu by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showSketchDialog by remember { mutableStateOf(false) }
    var showAttachments by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }
    var showWallpaperDialog by remember { mutableStateOf(false) }
    var showStudyRoom by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
            viewModel.refreshSmartReplies(messages.last().text)
        }
    }

    val wallpaperTheme = WallpaperTheme.entries.firstOrNull { it.name == chat?.wallpaperTheme }
        ?: WallpaperTheme.MIDNIGHT_LATTICE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Wallpaper Background Layer
        when (wallpaperTheme) {
            WallpaperTheme.MIDNIGHT_LATTICE -> {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_chat_wallpaper_dark) else null
                AsyncImage(
                    model = R.drawable.img_chat_wallpaper_dark,
                    contentDescription = null,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(if (faragColors.isDark) 0.72f else 0.14f),
                )
            }
            WallpaperTheme.EMERALD_GLOW -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                MaterialTheme.colorScheme.background,
                            )
                        )
                    )
                )
            }
            WallpaperTheme.ROYAL_GOLD -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.background,
                            )
                        )
                    )
                )
            }
            WallpaperTheme.MINIMAL_CLEAN -> Unit
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // Top Chat Bar
            Surface(
                color = faragColors.glassCard,
                tonalElevation = 3.dp,
                border = BorderStroke(1.dp, faragColors.glassBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                    chat?.let {
                        FaragAvatar(
                            avatarKey = it.avatarKey,
                            name = shownTitle,
                            size = 42.dp,
                            showOnlineDot = true,
                            isOnline = it.isOnline,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shownTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (chat?.isTyping == true) {
                            TypingPulseText()
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = chat?.lastSeenLabel ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (chat?.slowModeEnabled == true) {
                                    Text("🐢 بطيء", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                }
                                if (chat?.hypeLockEnabled == true) {
                                    Text("🔒 قفل الحماس", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = { showAiSheet = true },
                        modifier = Modifier.testTag("chat_ai_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = stringResource(R.string.cd_ai_copilot), tint = MaterialTheme.colorScheme.tertiary)
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "خيارات الدردشة")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("خلفية وثيم الدردشة") },
                                leadingIcon = { Icon(Icons.Rounded.Palette, null) },
                                onClick = { showMenu = false; showWallpaperDialog = true },
                            )
                            DropdownMenuItem(
                                text = { Text(if (chat?.slowModeEnabled == true) "إيقاف الوضع البطيء" else "تفعيل الوضع البطيء 🐢") },
                                leadingIcon = { Icon(Icons.Rounded.Speed, null) },
                                onClick = { showMenu = false; chat?.let { viewModel.toggleChatSlowMode(it) } },
                            )
                            DropdownMenuItem(
                                text = { Text(if (chat?.hypeLockEnabled == true) "فتح الحماس للجميع" else "قفل الحماس (منع السبام)") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                onClick = { showMenu = false; chat?.let { viewModel.toggleChatHypeLock(it) } },
                            )
                            DropdownMenuItem(
                                text = { Text("إعادة الجلسة كقصة 🎬") },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null) },
                                onClick = { showMenu = false; viewModel.createReplayStoryFromStats() },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (chat?.isVaultHidden == true) stringResource(R.string.vault_move_out)
                                        else stringResource(R.string.vault_move_in)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        if (chat?.isVaultHidden == true) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                        null
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    chat?.let {
                                        viewModel.toggleChatVaultHidden(it)
                                        onBack()
                                    }
                                },
                            )
                        }
                    }
                }
            }

            // Pinned Message Banner
            AnimatedVisibility(visible = pinnedMessage != null) {
                pinnedMessage?.let { pinned ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth().clickable { actionTarget = pinned },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "مثبتة: ${pinned.text}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    val forkCount = allForks.count { it.forkOfMessageId == msg.id }
                    val bubbleBg = if (msg.isFromMe) faragColors.myBubble else faragColors.otherBubble
                    val linkReport = remember(msg.text) { LinkGuardAnalyzer.inspectTextForRiskyLink(msg.text) }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isFromMe) Alignment.Start else Alignment.End,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (msg.isFromMe) 4.dp else 18.dp,
                                bottomEnd = if (msg.isFromMe) 18.dp else 4.dp,
                            ),
                            color = bubbleBg,
                            border = BorderStroke(1.dp, faragColors.glassBorder),
                            modifier = Modifier
                                .widthIn(max = 310.dp)
                                .combinedClickable(
                                    onClick = { actionTarget = msg },
                                    onLongClick = { actionTarget = msg },
                                ),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                if (!msg.isFromMe && chat?.isGroup == true) {
                                    Text(
                                        text = msg.senderName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                msg.replyToPreview?.let { preview ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.35f),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp),
                                    ) {
                                        Text(
                                            text = "↩ $preview",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                if (msg.isDeleted) {
                                    Text(
                                        text = "🚫 تم حذف هذه الرسالة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    when (MessageType.entries.firstOrNull { it.name == msg.messageType } ?: MessageType.TEXT) {
                                        MessageType.VOICE -> VoiceNoteCard(msg, msg.isFromMe)
                                        MessageType.HOLD_PEEK -> HoldToPeekCard(msg)
                                        MessageType.TIME_CAPSULE -> TimeCapsuleCard(msg)
                                        MessageType.DEBATE_CARD -> DebateSplitCard(msg) { side ->
                                            viewModel.voteDebateOrDuel(msg, side)
                                        }
                                        MessageType.FLASHCARD -> FlipFlashcardView(msg)
                                        MessageType.AUDIO_DUEL -> AudioDuelCard(msg) { side ->
                                            viewModel.voteDebateOrDuel(msg, side)
                                        }
                                        MessageType.STUDY_ROOM -> StudyRoomCardView(
                                            message = msg,
                                            items = studyItems,
                                            onToggleItem = { viewModel.toggleStudyItem(it) },
                                            onOpenRoom = { showStudyRoom = true },
                                        )
                                        MessageType.SKETCH -> SketchBubbleView(msg)
                                        MessageType.IMAGE -> ImageMessageCard(msg)
                                        MessageType.ROUND_RECAP -> RoundRecapBubbleView(msg)
                                        else -> Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }

                                // Anti-Spoof link warning badge
                                if (linkReport != null) {
                                    AntiSpoofBadge(linkReport) { riskyLinkReport = linkReport }
                                }

                                // Footer metadata
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (msg.isBookmarked) {
                                        Text("🔖", style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (msg.isEdited) {
                                        Text("معدّلة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (msg.autoDeleteAtMs > 0L) {
                                        Icon(Icons.Rounded.Schedule, contentDescription = "حذف تلقائي", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.tertiary)
                                    }
                                    Text(
                                        text = formatTimeShort(msg.timestampMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (msg.isFromMe) {
                                        Icon(
                                            imageVector = Icons.Rounded.DoneAll,
                                            contentDescription = "تمت القراءة",
                                            tint = if (msg.readState == ReadState.READ.name) faragColors.readTickBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Reactions & Thread Fork Badge Row
                        val reactions = FaragViewModel.parseReactions(msg.reactionsCsv)
                        if (reactions.isNotEmpty() || forkCount > 0) {
                            Row(
                                modifier = Modifier.padding(top = 3.dp, start = 6.dp, end = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                reactions.forEach { (emoji, count) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { viewModel.addReaction(msg, emoji) },
                                    ) {
                                        Text(
                                            text = "$emoji $count",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                if (forkCount > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { forkTarget = msg },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Icon(Icons.Rounded.ForkRight, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                            Text("$forkCount ردود جانبية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Smart Reply Ghost Chips above Composer
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(smartReplies) { chip ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = faragColors.glassCard,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                viewModel.sendTextMessage(chatId, shownTitle, chip)
                            },
                    ) {
                        Text(
                            text = "✨ $chip",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        )
                    }
                }
            }

            // Reply / Edit Preview Strip
            AnimatedVisibility(visible = replyTarget != null || editingTarget != null) {
                val label = if (editingTarget != null) "تعديل: ${editingTarget?.text}" else "رد على: ${replyTarget?.text}"
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = { replyTarget = null; editingTarget = null; composerText = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "إلغاء", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Composer Bar (or Live Voice Recording Strip)
            Surface(
                color = faragColors.glassCard,
                border = BorderStroke(1.dp, faragColors.glassBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isRecording) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconButton(
                            onClick = {
                                recorder.stopAndDiscard()
                                isRecording = false
                                recordingSeconds = 0
                            },
                            modifier = Modifier.testTag("cancel_recording_button"),
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "إلغاء التسجيل", tint = MaterialTheme.colorScheme.error)
                        }
                        Icon(
                            imageVector = Icons.Rounded.FiberManualRecord,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.voice_recording_hint),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = formatCountdown(recordingSeconds),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        IconButton(
                            onClick = {
                                val saved = recorder.stopAndSave()
                                isRecording = false
                                recordingSeconds = 0
                                if (saved != null) {
                                    viewModel.sendVoiceMessage(
                                        chatId = chatId,
                                        durationSec = saved.second,
                                        audioFilePath = saved.first.absolutePath,
                                        voiceFx = VoiceFx.STUDIO,
                                    )
                                } else {
                                    viewModel.emitNotice("لم يتم التقاط صوت كافٍ — حاول مرة أخرى")
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                                .testTag("stop_and_send_recording_button"),
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف وإرسال", tint = Color.White)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(onClick = { showAttachments = true }, modifier = Modifier.testTag("chat_attach_button")) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_attachments), tint = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedTextField(
                            value = composerText,
                            onValueChange = { composerText = it },
                            placeholder = { Text(if (prefs.offlineMode) "رسالة (ستُحفظ كمسودة)..." else "اكتب رسالة...") },
                            maxLines = 3,
                            shape = RoundedCornerShape(22.dp),
                            trailingIcon = {
                                IconButton(onClick = { showMoodDialog = true }) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "تغيير النبرة", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f).testTag("chat_composer_input"),
                        )
                        if (composerText.isBlank()) {
                            IconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        startAudioRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("send_voice_button"),
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = stringResource(R.string.cd_voice_note), tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val editing = editingTarget
                                    if (editing != null) {
                                        viewModel.editMessage(editing, composerText)
                                        editingTarget = null
                                    } else {
                                        viewModel.sendTextMessage(
                                            chatId = chatId,
                                            chatTitle = shownTitle,
                                            text = composerText,
                                            replyToPreview = replyTarget?.text?.take(42),
                                        )
                                        replyTarget = null
                                    }
                                    composerText = ""
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("send_message_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = stringResource(R.string.cd_send), tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    // Overlays & Sheets
    actionTarget?.let { target ->
        MessageActionsSheet(
            message = target,
            onDismiss = { actionTarget = null },
            onReact = { emoji -> viewModel.addReaction(target, emoji) },
            onReply = { replyTarget = target; editingTarget = null },
            onEdit = { editingTarget = target; composerText = target.text },
            onDelete = { viewModel.deleteMessage(target) },
            onPin = { viewModel.togglePinMessage(target) },
            onBookmark = { viewModel.toggleBookmarkMessage(target) },
            onFork = { forkTarget = target },
            onTranslate = {
                viewModel.runTranslate(target.text, DialectTarget.MSA)
                showAiSheet = true
            },
        )
    }

    forkTarget?.let { parent ->
        val forkMsgs by viewModel.observeForkMessages(parent.id).collectAsStateWithLifecycle(initialValue = emptyList())
        ThreadForkSheet(
            parentMessage = parent,
            forkMessages = forkMsgs,
            onDismiss = { forkTarget = null },
            onSendForkReply = { txt ->
                viewModel.sendTextMessage(chatId = chatId, chatTitle = shownTitle, text = txt, forkOfMessageId = parent.id)
            },
        )
    }

    if (showAiSheet) {
        AiCopilotSheet(
            state = aiState,
            lastMessageText = messages.lastOrNull()?.text.orEmpty(),
            onDismiss = { showAiSheet = false },
            onSummarize = { viewModel.runCatchUpSummary(messages) },
            onTranslate = { txt, dialect -> viewModel.runTranslate(txt, dialect) },
            onPostDebate = { topic -> viewModel.generateAndPostAiDebate(chatId, topic) },
            onPostFlashcard = { topic -> viewModel.generateAndPostAiFlashcard(chatId, topic) },
        )
    }

    if (showSketchDialog) {
        WhiteboardSketchDialog(
            onDismiss = { showSketchDialog = false },
            onSendSketch = { serialized ->
                viewModel.sendRichMessage(
                    chatId = chatId,
                    type = MessageType.SKETCH,
                    text = "رسمة سريعة من السبورة",
                    extraPayload = serialized,
                    previewLabel = "🎨 رسمة جديدة من السبورة",
                )
                showSketchDialog = false
            },
        )
    }

    if (showAttachments) {
        AttachmentTraySheet(
            onDismiss = { showAttachments = false },
            onPickImage = {
                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onOpenSketch = { showSketchDialog = true },
            onSendVoice = {
                viewModel.sendVoiceMessage(
                    chatId = chatId,
                    durationSec = 15,
                    voiceFx = VoiceFx.DEEP,
                )
            },
            onSendHoldPeek = {
                viewModel.sendRichMessage(
                    chatId = chatId,
                    type = MessageType.HOLD_PEEK,
                    text = "مفاجأة سريعة — اضغط مطولاً فقط!",
                    extraPayload = "السر: الاجتماع اتأجل ساعة عشان نجيب كنافة بالنوتيلا 😂🍰",
                    previewLabel = "👁️ رسالة سرية (اضغط وشوف)",
                )
            },
            onSendTimeCapsule = {
                viewModel.sendRichMessage(
                    chatId = chatId,
                    type = MessageType.TIME_CAPSULE,
                    text = "كبسولة زمنية تفتح بعد 60 ثانية ⏳",
                    unlockAtMs = System.currentTimeMillis() + 60_000L,
                    extraPayload = "نجحنا! دي رسالتك من الماضي لنفسك في المستقبل ✨",
                    previewLabel = "⏳ كبسولة زمنية مقفلة",
                )
            },
            onSendDebate = {
                viewModel.generateAndPostAiDebate(chatId, "الشاي بلبن ولا القهوة السادة؟")
            },
            onSendFlashcard = {
                viewModel.generateAndPostAiFlashcard(chatId, "Kotlin StateFlow")
            },
            onSendAudioDuel = {
                viewModel.sendRichMessage(
                    chatId = chatId,
                    type = MessageType.AUDIO_DUEL,
                    text = "مين نزل دخلة الميم في التايمنج المظبوط؟",
                    extraPayload = "دخلة الأكشن 🎬|دخلة الكوميديا 🥁|3|2|none",
                    previewLabel = "🎧 تحدي مقاطع الصوت (10ث)",
                )
            },
            onOpenStudyRoom = { showStudyRoom = true },
            onTestRiskyLink = {
                viewModel.sendTextMessage(
                    chatId = chatId,
                    chatTitle = shownTitle,
                    text = "تجربة حماية الروابط: http://free-gift-login.xyz/claim",
                )
            },
        )
    }

    if (showStudyRoom) {
        StudyRoomSheet(
            items = studyItems,
            onDismiss = { showStudyRoom = false },
            onAddItem = { viewModel.addStudyItem(chatId, it) },
            onToggleItem = { viewModel.toggleStudyItem(it) },
            onDeleteItem = { viewModel.deleteStudyItem(it) },
        )
    }

    if (showMoodDialog) {
        MoodRephraseDialog(
            originalDraft = composerText,
            onDismiss = { showMoodDialog = false },
            onPickMood = { mood -> viewModel.rephraseDraft(composerText, mood) },
            onApply = { updated -> composerText = updated; showMoodDialog = false },
        )
    }

    if (showWallpaperDialog) {
        WallpaperPickerDialog(
            current = wallpaperTheme,
            onDismiss = { showWallpaperDialog = false },
            onSelect = { theme -> chat?.let { viewModel.updateChatWallpaper(it, theme) } },
        )
    }

    riskyLinkReport?.let { report ->
        AntiSpoofWarningDialog(
            report = report,
            onDismiss = { riskyLinkReport = null },
            onProceedAnyway = { riskyLinkReport = null },
        )
    }
}
