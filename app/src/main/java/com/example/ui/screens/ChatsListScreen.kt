package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChatEntity
import com.example.data.local.DraftEntity
import com.example.data.local.UserPrefs
import com.example.ui.components.FaragAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.TypingPulseText
import com.example.ui.components.formatTimeShort

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem

@Composable
fun ChatsListScreen(
    chats: List<ChatEntity>,
    drafts: List<DraftEntity>,
    prefs: UserPrefs,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onChatClick: (ChatEntity) -> Unit,
    onTogglePin: (ChatEntity) -> Unit,
    onMoveToVault: (ChatEntity) -> Unit,
    onToggleDarkMode: () -> Unit,
    onFlushDrafts: () -> Unit,
    onSendSingleDraft: (DraftEntity) -> Unit,
    onUpdateDraft: (DraftEntity, String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onDismissPwaBanner: () -> Unit,
    onCreateChat: (title: String, subtitle: String, isGroup: Boolean, hideInVault: Boolean) -> Unit,
) {
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showDraftQueue by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_name_ar),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (prefs.disguiseMode) "وضع التمويه مفعل" else "أهلاً ${prefs.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prefs.disguiseMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (prefs.focusMode) {
                                    Icon(
                                        imageVector = Icons.Rounded.DoNotDisturbOn,
                                        contentDescription = "وضع التركيز",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (prefs.disguiseMode) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = "أسماء مموهة",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(end = 6.dp).size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier.testTag("toggle_theme_button"),
                        ) {
                            Icon(
                                imageVector = if (prefs.darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "تبديل المظهر",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.search_chats_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("chats_search_input"),
                )
            }

            // Offline Draft Queue Banner
            item {
                AnimatedVisibility(visible = prefs.offlineMode || drafts.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (prefs.offlineMode) "وضع بدون اتصال" else "لديك مسودات جاهزة للإرسال",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = "${drafts.size} رسائل في طابور المسودات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            if (drafts.isNotEmpty()) {
                                IconButton(
                                    onClick = { showDraftQueue = true },
                                    modifier = Modifier.testTag("manage_drafts_button"),
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "إدارة المسودات")
                                }
                                Button(
                                    onClick = onFlushDrafts,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("flush_drafts_button"),
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إرسال")
                                }
                            }
                        }
                    }
                }
            }

            // Instant App / PWA Style Banner
            if (!prefs.pwaBannerDismissed) {
                item {
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.InstallMobile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.pwa_install_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = onDismissPwaBanner,
                                modifier = Modifier.testTag("dismiss_pwa_banner"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "إخفاء", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Pinned Quick Row
            val pinned = chats.filter { it.isPinned }
            if (pinned.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(pinned, key = { "pin_${it.id}" }) { chat ->
                            val shownTitle = if (prefs.disguiseMode) chat.decoyTitle else chat.title
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { onChatClick(chat) },
                            ) {
                                FaragAvatar(
                                    avatarKey = chat.avatarKey,
                                    name = shownTitle,
                                    size = 54.dp,
                                    showOnlineDot = true,
                                    isOnline = chat.isOnline,
                                    gradientRing = chat.unreadCount > 0,
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = shownTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Chat List Rows
            items(chats, key = { it.id }) { chat ->
                val shownTitle = if (prefs.disguiseMode) chat.decoyTitle else chat.title
                ChatListRow(
                    chat = chat,
                    shownTitle = shownTitle,
                    showVibeMeter = prefs.vibeMeterOptIn,
                    onClick = { onChatClick(chat) },
                    onTogglePin = { onTogglePin(chat) },
                    onMoveToVault = { onMoveToVault(chat) },
                )
            }

            if (chats.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = "لا توجد دردشات مطابقة لبحثك",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showNewChatDialog = true },
            icon = { Icon(Icons.Rounded.AddComment, contentDescription = null) },
            text = { Text("دردشة جديدة") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .testTag("new_chat_fab"),
        )
    }

    if (showNewChatDialog) {
        NewChatDialog(
            onDismiss = { showNewChatDialog = false },
            onCreate = { title, subtitle, isGroup, hideInVault ->
                onCreateChat(title, subtitle, isGroup, hideInVault)
                showNewChatDialog = false
            },
        )
    }

    if (showDraftQueue) {
        DraftQueueSheet(
            drafts = drafts,
            onDismiss = { showDraftQueue = false },
            onSendSingle = onSendSingleDraft,
            onUpdateDraft = onUpdateDraft,
            onDeleteDraft = onDeleteDraft,
            onSendAll = onFlushDrafts,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListRow(
    chat: ChatEntity,
    shownTitle: String,
    showVibeMeter: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveToVault: () -> Unit,
) {
    var showContextMenu by remember { mutableStateOf(false) }

    Box {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { showContextMenu = true },
                )
                .testTag("chat_item_${chat.id}"),
            shape = RoundedCornerShape(18.dp),
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FaragAvatar(
                avatarKey = chat.avatarKey,
                name = shownTitle,
                size = 52.dp,
                showOnlineDot = true,
                isOnline = chat.isOnline,
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (chat.isGroup) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = "مجموعة",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = shownTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = formatTimeShort(chat.lastMessageTimeMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (chat.isTyping) {
                        TypingPulseText(modifier = Modifier.weight(1f))
                    } else {
                        Text(
                            text = chat.lastMessagePreview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (showVibeMeter && chat.isGroup) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                            ) {
                                Text(
                                    text = "✨ ${chat.vibeScore}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (chat.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = chat.unreadCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.testTag("pin_chat_${chat.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = if (chat.isPinned) "إلغاء التثبيت" else "تثبيت الدردشة",
                    tint = if (chat.isPinned) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
    DropdownMenu(
        expanded = showContextMenu,
        onDismissRequest = { showContextMenu = false },
    ) {
        DropdownMenuItem(
            text = { Text(if (chat.isPinned) "إلغاء تثبيت الدردشة" else "تثبيت في الأعلى") },
            leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
            onClick = { showContextMenu = false; onTogglePin() },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.vault_move_in)) },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            onClick = { showContextMenu = false; onMoveToVault() },
        )
    }
    }
}

@Composable
private fun NewChatDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, subtitle: String, isGroup: Boolean, hideInVault: Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var isGroup by remember { mutableStateOf(false) }
    var hideInVault by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بدء دردشة أو مجموعة جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم الشخص أو المجموعة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_chat_title_input"),
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("وصف مختصر (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isGroup = !isGroup },
                ) {
                    Checkbox(checked = isGroup, onCheckedChange = { isGroup = it })
                    Text("إنشاء كمجموعة (تدعم الجولات والغرف)")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { hideInVault = !hideInVault },
                ) {
                    Checkbox(checked = hideInVault, onCheckedChange = { hideInVault = it })
                    Text("إخفاء داخل خزنة الخصوصية 🔒")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, subtitle, isGroup, hideInVault) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("create_chat_confirm"),
            ) {
                Text("إنشاء")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}
