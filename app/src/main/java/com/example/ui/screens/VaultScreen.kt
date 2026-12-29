package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.LinkGuardAnalyzer
import com.example.data.ai.LinkSafetyReport
import com.example.data.local.AutoDeleteTimer
import com.example.data.local.ChatEntity
import com.example.data.local.UserPrefs
import com.example.ui.components.FaragAvatar
import com.example.ui.components.GlassCard
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun VaultScreen(
    isUnlocked: Boolean,
    hiddenChats: List<ChatEntity>,
    prefs: UserPrefs,
    onUnlockAttempt: (String) -> Boolean,
    onLock: () -> Unit,
    onOpenHiddenChat: (ChatEntity) -> Unit,
    onUnhideChat: (ChatEntity) -> Unit,
    onToggleAutoLock: () -> Unit,
    onToggleDisguise: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onSelectAutoDelete: (AutoDeleteTimer) -> Unit,
    onToggleVibeMeter: () -> Unit,
) {
    if (!isUnlocked) {
        VaultPinLockView(
            expectedHint = if (prefs.isDefaultPin) stringResource(R.string.vault_pin_hint) else "أدخل رمز PIN المكون من 4 أرقام",
            onUnlockAttempt = onUnlockAttempt,
        )
        return
    }

    var scanUrl by remember { mutableStateOf("http://free-gift-login.xyz/promo") }
    var scanReport by remember { mutableStateOf<LinkSafetyReport?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("خزنة الخصوصية", style = MaterialTheme.typography.headlineSmall)
                }
                FilterChip(
                    selected = false,
                    onClick = onLock,
                    label = { Text("قفل الآن") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp)) },
                )
            }
        }

        // Hidden Secret Chats
        item {
            Text("الدردشات المخفية (${hiddenChats.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (hiddenChats.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(stringResource(R.string.vault_empty_title), style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = stringResource(R.string.vault_empty_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(hiddenChats, key = { it.id }) { chat ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenHiddenChat(chat) },
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FaragAvatar(avatarKey = chat.avatarKey, name = chat.title, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (prefs.disguiseMode) chat.decoyTitle else chat.title, style = MaterialTheme.typography.titleSmall)
                            Text(chat.lastMessagePreview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = { onUnhideChat(chat) },
                            modifier = Modifier.testTag("unhide_chat_${chat.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = stringResource(R.string.vault_move_out),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Privacy Controls
        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    VaultToggleRow(
                        icon = Icons.Rounded.LockClock,
                        title = stringResource(R.string.vault_auto_lock_title),
                        subtitle = stringResource(R.string.vault_auto_lock_subtitle),
                        checked = prefs.vaultAutoLockEnabled,
                        onToggle = onToggleAutoLock,
                        tag = "toggle_auto_lock",
                    )
                    VaultToggleRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = "التمويه / الأسماء الوهمية",
                        subtitle = "استبدال أسماء الدردشات بعناوين عمل عادية للحماية من التطفل",
                        checked = prefs.disguiseMode,
                        onToggle = onToggleDisguise,
                        tag = "toggle_disguise",
                    )
                    VaultToggleRow(
                        icon = Icons.Rounded.DoNotDisturbOn,
                        title = "وضع التركيز / عدم الإزعاج",
                        subtitle = "تهدئة الإشارات والتركيز أثناء المذاكرة أو الاجتماعات",
                        checked = prefs.focusMode,
                        onToggle = onToggleFocusMode,
                        tag = "toggle_focus",
                    )
                    VaultToggleRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "مقياس الثقة والأجواء (اختياري)",
                        subtitle = "عرض مؤشر التفاعل الإيجابي داخل المجموعات بموافقتك فقط",
                        checked = prefs.vibeMeterOptIn,
                        onToggle = onToggleVibeMeter,
                        tag = "toggle_vibe",
                    )
                }
            }
        }

        // Smart Auto-Delete Timer
        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text("مؤقت الحذف التلقائي الافتراضي", style = MaterialTheme.typography.titleSmall)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AutoDeleteTimer.entries) { timer ->
                            FilterChip(
                                selected = prefs.defaultAutoDelete == timer.name,
                                onClick = { onSelectAutoDelete(timer) },
                                label = { Text(timer.labelAr) },
                            )
                        }
                    }
                }
            }
        }

        // Anti-Spoof Live Link Scanner
        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("فاحص الروابط المضاد للانتحال", style = MaterialTheme.typography.titleSmall)
                    }
                    OutlinedTextField(
                        value = scanUrl,
                        onValueChange = { scanUrl = it },
                        label = { Text("الصق أي رابط للفحص قبل فتحه") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("link_scanner_input"),
                    )
                    Button(
                        onClick = { scanReport = LinkGuardAnalyzer.inspect(scanUrl) },
                        modifier = Modifier.fillMaxWidth().testTag("link_scanner_button"),
                    ) {
                        Text("فحص الرابط الآن 🛡️")
                    }
                    scanReport?.let { report ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (report.isSuspicious) MaterialTheme.colorScheme.error.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, if (report.isSuspicious) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = if (report.isSuspicious) Icons.Rounded.Warning else Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = if (report.isSuspicious) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (report.isSuspicious) "تحذير: رابط مشبوه!" else "يبدو الرابط آمناً",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                                report.reasons.forEach { reason ->
                                    Text("• $reason", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultPinLockView(
    expectedHint: String,
    onUnlockAttempt: (String) -> Boolean,
) {
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun appendDigit(d: String) {
        if (pin.length >= 4) return
        pin += d
        errorMsg = ""
        if (pin.length == 4) {
            if (!onUnlockAttempt(pin)) {
                errorMsg = "رمز غير صحيح — حاول مرة أخرى"
                pin = ""
                scope.launch {
                    shake.animateTo(18f, tween(55))
                    shake.animateTo(-18f, tween(55))
                    shake.animateTo(10f, tween(55))
                    shake.animateTo(0f, tween(55))
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(stringResource(R.string.vault_locked_title), style = MaterialTheme.typography.headlineSmall)
        Text(expectedHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
        ) {
            repeat(4) { idx ->
                val filled = idx < pin.length
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        }

        if (errorMsg.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(26.dp))
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(modifier = Modifier.size(68.dp))
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .size(68.dp)
                                    .clickable {
                                        if (key == "⌫") {
                                            if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                        } else {
                                            appendDigit(key)
                                        }
                                    }
                                    .testTag("pin_key_$key"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "⌫") {
                                        Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "مسح")
                                    } else {
                                        Text(key, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = { onToggle() }, modifier = Modifier.testTag(tag))
    }
}
