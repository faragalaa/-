package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChatEntity
import com.example.data.local.LiveRoundEntity
import com.example.data.local.RoundFormat
import com.example.ui.components.FloatingReactionBurst
import com.example.ui.components.GlassCard
import com.example.ui.components.formatCountdown
import com.example.ui.theme.LocalFaragColors

import androidx.compose.ui.res.stringResource

@Composable
fun LiveRoundsScreen(
    rounds: List<LiveRoundEntity>,
    chats: List<ChatEntity>,
    onVote: (LiveRoundEntity, String) -> Unit,
    onSendGift: (LiveRoundEntity, String) -> Unit,
    onToggleSlowMode: (LiveRoundEntity) -> Unit,
    onEndRound: (LiveRoundEntity) -> Unit,
    onRestartRound: (LiveRoundEntity) -> Unit,
    onShareToChat: (LiveRoundEntity, String) -> Unit,
    onShareToStory: (LiveRoundEntity) -> Unit,
    onCreateRound: (title: String, format: RoundFormat, sideA: String, sideB: String) -> Unit,
) {
    var selectedFormat by remember { mutableStateOf<RoundFormat?>(null) }
    var shareTargetRound by remember { mutableStateOf<LiveRoundEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var burstEmoji by remember { mutableStateOf("") }
    var burstKey by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current

    val filtered = remember(rounds, selectedFormat) {
        if (selectedFormat == null) rounds
        else rounds.filter { it.format == selectedFormat?.name }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Arena Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_live_arena) else null
                    AsyncImage(
                        model = R.drawable.img_hero_live_arena,
                        contentDescription = "ساحة الجولات المباشرة",
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.82f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val activeCount = rounds.count { it.isActive && it.timeRemainingSec > 0 }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondary,
                        ) {
                            Text(
                                text = "● مباشر الآن • $activeCount جولات نشطة",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = "ساحة جولات اللايف 🔥",
                            style = MaterialTheme.typography.headlineSmall.copy(color = Color.White),
                        )
                        Text(
                            text = "تحديات مع/ضد، حرب الميمز، توقعات المباريات، وتحدي الوقت بتصويت الجمهور!",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.88f)),
                        )
                    }
                }
            }

            // Format Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFormat == null,
                            onClick = { selectedFormat = null },
                            label = { Text("الكل") },
                        )
                    }
                    items(RoundFormat.entries) { format ->
                        FilterChip(
                            selected = selectedFormat == format,
                            onClick = { selectedFormat = format },
                            label = { Text(format.labelAr) },
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LiveTv,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = stringResource(R.string.round_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.round_empty_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(onClick = { showCreateDialog = true }) {
                                Text("أطلق جولة الآن")
                            }
                        }
                    }
                }
            } else {
                // Live Round Cards
                items(filtered, key = { it.id }) { round ->
                    LiveRoundArenaCard(
                        round = round,
                        onVote = { side ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            burstEmoji = if (side == "A") "⚡" else "🔥"
                            burstKey += 1
                            onVote(round, side)
                        },
                        onGift = { emoji ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            burstEmoji = emoji
                            burstKey += 1
                            onSendGift(round, emoji)
                        },
                        onToggleSlowMode = { onToggleSlowMode(round) },
                        onEndRound = { onEndRound(round) },
                        onRestartRound = { onRestartRound(round) },
                        onShare = { shareTargetRound = round },
                        onShareToStory = { onShareToStory(round) },
                    )
                }
            }
        }

        FloatingReactionBurst(
            emoji = burstEmoji,
            triggerKey = burstKey,
            modifier = Modifier.align(Alignment.Center),
        )

        ExtendedFloatingActionButton(
            onClick = { showCreateDialog = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("جولة جديدة") },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .testTag("create_round_fab"),
        )
    }

    shareTargetRound?.let { round ->
        AlertDialog(
            onDismissRequest = { shareTargetRound = null },
            title = { Text("مشاركة ملخص الجولة في دردشة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chats.filter { !it.isVaultHidden }.forEach { chat ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clickable {
                                onShareToChat(round, chat.id)
                                shareTargetRound = null
                            },
                        ) {
                            Text(chat.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { shareTargetRound = null }) { Text("إغلاق") }
            },
        )
    }

    if (showCreateDialog) {
        CreateRoundDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, format, sideA, sideB ->
                onCreateRound(title, format, sideA, sideB)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun LiveRoundArenaCard(
    round: LiveRoundEntity,
    onVote: (String) -> Unit,
    onGift: (String) -> Unit,
    onToggleSlowMode: () -> Unit,
    onEndRound: () -> Unit,
    onRestartRound: () -> Unit,
    onShare: () -> Unit,
    onShareToStory: () -> Unit,
) {
    val faragColors = LocalFaragColors.current
    val format = RoundFormat.entries.firstOrNull { it.name == round.format } ?: RoundFormat.DEBATE
    val isFinished = !round.isActive || round.timeRemainingSec <= 0
    val total = (round.sideAVotes + round.sideBVotes).coerceAtLeast(1)
    val ratioA by animateFloatAsState(
        targetValue = round.sideAVotes.toFloat() / total,
        animationSpec = tween(420),
        label = "pkBar",
    )
    val pctA = (ratioA * 100).toInt()
    val pctB = 100 - pctA
    val winnerLabel = when {
        round.sideAVotes > round.sideBVotes -> round.sideAName
        round.sideBVotes > round.sideAVotes -> round.sideBName
        else -> "تعادل ملحمي!"
    }

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        borderColor = if (isFinished) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f) else faragColors.glassBorder,
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Top Meta Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = format.labelAr,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isFinished) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = if (isFinished) Icons.Rounded.EmojiEvents else Icons.Rounded.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = if (isFinished) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                text = if (isFinished) stringResource(R.string.round_finished_badge) else formatCountdown(round.timeRemainingSec),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFinished) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${round.viewersCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (round.comboStreak >= 2 && !isFinished) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                            Text("x${round.comboStreak} 🔥", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }

            Text(round.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

            // Dual PK Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(ratioA.coerceAtLeast(0.1f))
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(faragColors.sideA, MaterialTheme.colorScheme.primary))),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = " $pctA%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight((1f - ratioA).coerceAtLeast(0.1f))
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(faragColors.sideB, MaterialTheme.colorScheme.tertiary))),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = "$pctB% ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }

            if (isFinished) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                text = "الفائز: $winnerLabel",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onRestartRound,
                                modifier = Modifier.weight(1f).testTag("restart_round_${round.id}"),
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.round_restart))
                            }
                            Button(
                                onClick = onShareToStory,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.White),
                                modifier = Modifier.weight(1f).testTag("share_winner_story_${round.id}"),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("نشر كقصة")
                            }
                        }
                    }
                }
            } else {
                // Vote Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onVote("A") },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("vote_a_${round.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = faragColors.sideA, contentColor = Color.Black),
                    ) {
                        Text(round.sideAName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onVote("B") },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("vote_b_${round.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = faragColors.sideB, contentColor = Color.White),
                    ) {
                        Text(round.sideBName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Crowd Hype & Gifts Row + Host Controls + Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("🔥", "💎", "🚀", "❤️").forEach { gift ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onGift(gift) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(gift, fontSize = 18.sp)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isFinished) {
                        IconButton(onClick = onEndRound, modifier = Modifier.testTag("end_round_${round.id}")) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = stringResource(R.string.round_end_now),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(onClick = onToggleSlowMode) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "الوضع البطيء",
                            tint = if (round.slowMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "مشاركة في دردشة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                    Text("MVP: ${round.mvpVoter}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                }
                Text(
                    text = "إجمالي الأصوات: $total • المضيف: ${round.hostName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CreateRoundDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, format: RoundFormat, sideA: String, sideB: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var sideA by remember { mutableStateOf("فريق أ 🔥") }
    var sideB by remember { mutableStateOf("فريق ب ⚡") }
    var format by remember { mutableStateOf(RoundFormat.DEBATE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إطلاق جولة لايف جديدة 🔥") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان التحدي أو السؤال") },
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RoundFormat.entries) { f ->
                        FilterChip(selected = format == f, onClick = { format = f }, label = { Text(f.labelAr) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sideA, onValueChange = { sideA = it }, label = { Text("الطرف أ") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sideB, onValueChange = { sideB = it }, label = { Text("الطرف ب") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title, format, sideA, sideB) }, enabled = title.isNotBlank()) {
                Text("ابدأ اللايف 🚀")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}
