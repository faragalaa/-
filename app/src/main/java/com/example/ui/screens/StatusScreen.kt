package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.MessageEntity
import com.example.data.local.StatusEntity
import com.example.data.local.UserPrefs
import com.example.ui.components.FaragAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.formatTimeShort
import com.example.ui.theme.AvatarGradients

@Composable
fun StatusScreen(
    statuses: List<StatusEntity>,
    bookmarks: List<MessageEntity>,
    sentMessagesCount: Int,
    prefs: UserPrefs,
    onMarkViewed: (String) -> Unit,
    onPostStatus: (String) -> Unit,
    onCreateReplayStory: () -> Unit,
    onToggleBookmark: (MessageEntity) -> Unit,
) {
    var viewingStatus by remember { mutableStateOf<StatusEntity?>(null) }
    var showNewStatusDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("الحالات والقصص", style = MaterialTheme.typography.headlineSmall)
                Button(
                    onClick = { showNewStatusDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_status_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة حالة")
                }
            }
        }

        // Stories Ring Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(statuses, key = { it.id }) { status ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(74.dp)
                            .clickable {
                                onMarkViewed(status.id)
                                viewingStatus = status
                            },
                    ) {
                        FaragAvatar(
                            avatarKey = status.avatarKey,
                            name = status.authorName,
                            size = 58.dp,
                            gradientRing = !status.isViewed,
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = status.authorName,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Replay as Story Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                            )
                        )
                    )
                    .padding(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MovieFilter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("إعادة الجلسة كقصة (Replay as Story)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMiniPill("رسائلك", "$sentMessagesCount")
                        StatMiniPill("كروت محفوظة", "${bookmarks.size}")
                        StatMiniPill("أصواتك", "${prefs.totalVotesCast}")
                        StatMiniPill("انتصارات", "${prefs.roundsWon} 🏆")
                    }
                    Button(
                        onClick = onCreateReplayStory,
                        modifier = Modifier.fillMaxWidth().testTag("replay_story_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إنشاء ونشر ملخص قصتي الآن")
                    }
                }
            }
        }

        // Recent Status Cards
        item {
            Text("أحدث التحديثات", style = MaterialTheme.typography.titleMedium)
        }
        items(statuses, key = { "card_${it.id}" }) { status ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onMarkViewed(status.id)
                        viewingStatus = status
                    },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FaragAvatar(avatarKey = status.avatarKey, name = status.authorName, size = 48.dp, gradientRing = !status.isViewed)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (status.isRecapStory) "🎬 ${status.authorName} • ملخص جلسة" else status.authorName,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = status.caption,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${status.viewsCount} مشاهدة • ${formatTimeShort(status.timestampMs)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Bookmarked Messages / "Convert Message to Card" Gallery
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Text("الكروت المحفوظة من الدردشات (${bookmarks.size})", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (bookmarks.isEmpty()) {
            item {
                Text(
                    text = "اضغط على أي رسالة داخل الشات واختر «تحويل إلى كارت محفوظ» لتظهر هنا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(bookmarks, key = { "bm_${it.id}" }) { bm ->
                GlassCard(
                    borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(bm.senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            Text(bm.text, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onToggleBookmark(bm) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "إزالة", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    viewingStatus?.let { status ->
        val gradient = AvatarGradients[status.accentIndex % AvatarGradients.size]
        val storyProgress = remember(status.id) { Animatable(0f) }
        LaunchedEffect(status.id) {
            storyProgress.snapTo(0f)
            storyProgress.animateTo(1f, tween(durationMillis = 6000, easing = LinearEasing))
            viewingStatus = null
        }
        Dialog(
            onDismissRequest = { viewingStatus = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(gradient + listOf(Color(0xFF0A1016))))
                    .pointerInput(status.id) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount > 28f) viewingStatus = null
                        }
                    }
                    .clickable { viewingStatus = null }
                    .padding(24.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { storyProgress.value },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.28f),
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(4.dp)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FaragAvatar(avatarKey = status.avatarKey, name = status.authorName, size = 42.dp)
                            Column {
                                Text(status.authorName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                Text(formatTimeShort(status.timestampMs), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        IconButton(onClick = { viewingStatus = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                        }
                    }
                }
                Text(
                    text = status.caption,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
                Text(
                    text = "اضغط أو اسحب للأسفل للإغلاق",
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
                )
            }
        }
    }

    if (showNewStatusDialog) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewStatusDialog = false },
            title = { Text("نشر حالة جديدة ✨") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("شارك لحظة أو فكرة مع أصحابك...") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPostStatus(text)
                        showNewStatusDialog = false
                    },
                    enabled = text.isNotBlank(),
                ) { Text("نشر") }
            },
            dismissButton = { TextButton(onClick = { showNewStatusDialog = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun StatMiniPill(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
