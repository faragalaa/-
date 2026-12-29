package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.ai.LinkSafetyReport
import com.example.data.local.MessageEntity
import com.example.data.local.StudyItemEntity
import com.example.data.local.VoiceFx
import com.example.data.media.VoiceNotePlayer
import com.example.ui.components.AnimatedWaveform
import com.example.ui.components.formatCountdown
import com.example.ui.theme.LocalFaragColors
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun VoiceNoteCard(
    message: MessageEntity,
    isFromMe: Boolean,
) {
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableStateOf("1x") }
    var activeFx by remember {
        mutableStateOf(VoiceFx.entries.firstOrNull { it.name == message.voiceFx } ?: VoiceFx.STUDIO)
    }
    val hasRealAudio = remember(message.extraPayload) {
        message.extraPayload.isNotBlank() && File(message.extraPayload).exists()
    }
    val player = remember { VoiceNotePlayer() }

    DisposableEffect(message.id) {
        onDispose { player.stop() }
    }

    LaunchedEffect(isPlaying, speed, hasRealAudio) {
        if (!isPlaying) {
            player.stop()
            return@LaunchedEffect
        }
        val numericSpeed = when (speed) {
            "2x" -> 2.0f
            "1.5x" -> 1.5f
            else -> 1.0f
        }
        if (hasRealAudio) {
            val started = player.play(message.extraPayload, numericSpeed) {
                isPlaying = false
                progress = 0f
            }
            if (started) {
                while (isPlaying) {
                    delay(120L)
                    progress = player.getProgress()
                }
                return@LaunchedEffect
            }
        }
        // Fallback waveform progress for sample/seeded voice notes without audio files
        val step = when (speed) {
            "2x" -> 0.08f
            "1.5x" -> 0.06f
            else -> 0.04f
        }
        while (isPlaying && progress < 1f) {
            delay(180L)
            progress = (progress + step).coerceAtMost(1f)
            if (progress >= 1f) {
                isPlaying = false
                progress = 0f
            }
        }
    }

    val accent = if (isFromMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "إيقاف" else "تشغيل",
                    tint = accent,
                )
            }
            AnimatedWaveform(
                isPlaying = isPlaying,
                progress = progress,
                barColor = accent,
                trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.weight(1f),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCountdown(message.voiceDurationSec.coerceAtLeast(1)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hasRealAudio) {
                    Text(
                        text = "تسجيل فعلي",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable {
                        speed = when (speed) {
                            "1x" -> "1.5x"
                            "1.5x" -> "2x"
                            else -> "1x"
                        }
                    },
            ) {
                Text(
                    text = speed,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                )
            }
            VoiceFx.entries.forEach { fx ->
                val selected = activeFx == fx
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
                    border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { activeFx = fx },
                ) {
                    Text(
                        text = fx.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ImageMessageCard(message: MessageEntity) {
    var showFullscreen by remember { mutableStateOf(false) }
    val imageUri = remember(message.extraPayload) {
        if (message.extraPayload.isNotBlank()) Uri.parse(message.extraPayload) else null
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = message.text,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showFullscreen = true },
            )
        }
        if (message.text.isNotBlank()) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }

    if (showFullscreen && imageUri != null) {
        Dialog(
            onDismissRequest = { showFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { showFullscreen = false },
            ) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = message.text,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                )
                IconButton(
                    onClick = { showFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 36.dp, end = 16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun HoldToPeekCard(message: MessageEntity) {
    var isPeeking by remember { mutableStateOf(false) }
    val secretText = message.extraPayload.ifBlank { message.text }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isPeeking) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPeeking = true
                        tryAwaitRelease()
                        isPeeking = false
                    }
                )
            }
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isPeeking) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("👁️ محتوى سري (ارفع إصبعك للإخفاء)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(secretText, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Column {
                    Text("اضغط مطولاً للمشاهدة السرية", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(message.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun TimeCapsuleCard(message: MessageEntity) {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var forceOpened by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val remainingSec = ((message.unlockAtMs - nowMs) / 1000L).toInt().coerceAtLeast(0)
    val unlocked = forceOpened || remainingSec == 0

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (unlocked) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (unlocked) Icons.Rounded.LockOpen else Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (unlocked) "كبسولة زمنية مفتوحة ✨" else "كبسولة زمنية • تفتح بعد ${formatCountdown(remainingSec)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            if (unlocked) {
                Text(message.extraPayload.ifBlank { message.text }, style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(message.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "معاينة تجريبية الآن",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { forceOpened = true }
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                )
            }
        }
    }
}

@Composable
fun DebateSplitCard(
    message: MessageEntity,
    onVote: (String) -> Unit,
) {
    val faragColors = LocalFaragColors.current
    val parts = message.extraPayload.split("|")
    val labelA = parts.getOrNull(0) ?: "مع"
    val labelB = parts.getOrNull(1) ?: "ضد"
    val countA = parts.getOrNull(2)?.toIntOrNull() ?: 1
    val countB = parts.getOrNull(3)?.toIntOrNull() ?: 1
    val myVote = parts.getOrNull(4) ?: "none"
    val total = (countA + countB).coerceAtLeast(1)
    val ratioA by animateFloatAsState(targetValue = countA.toFloat() / total, animationSpec = tween(400), label = "debateA")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Text("⚔️ جولة مع / ضد", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
        Text(message.text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        Row(
            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp)),
        ) {
            Box(modifier = Modifier.weight(ratioA.coerceAtLeast(0.08f)).height(12.dp).background(faragColors.sideA))
            Box(modifier = Modifier.weight((1f - ratioA).coerceAtLeast(0.08f)).height(12.dp).background(faragColors.sideB))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onVote("A") },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = faragColors.sideA.copy(alpha = if (myVote == "A") 1f else 0.25f),
                    contentColor = if (myVote == "A") Color.Black else faragColors.sideA,
                ),
            ) {
                Text("$labelA (${(ratioA * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            Button(
                onClick = { onVote("B") },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = faragColors.sideB.copy(alpha = if (myVote == "B") 1f else 0.25f),
                    contentColor = if (myVote == "B") Color.White else faragColors.sideB,
                ),
            ) {
                Text("$labelB (${100 - (ratioA * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
fun FlipFlashcardView(message: MessageEntity) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(420),
        label = "cardFlip",
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (rotation <= 90f) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable { flipped = !flipped },
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .graphicsLayer { if (rotation > 90f) rotationY = 180f },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (rotation <= 90f) "🃏 سؤال مراجعة" else "✅ الإجابة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(Icons.Rounded.Flip, contentDescription = "اقلب الكارت", modifier = Modifier.size(16.dp))
            }
            Text(
                text = if (rotation <= 90f) message.text else message.extraPayload.ifBlank { "اضغط للرجوع للسؤال" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            )
            Text(
                text = "اضغط لقلب الكارت",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AudioDuelCard(
    message: MessageEntity,
    onVote: (String) -> Unit,
) {
    val parts = message.extraPayload.split("|")
    val clipA = parts.getOrNull(0) ?: "دخلة 1"
    val clipB = parts.getOrNull(1) ?: "دخلة 2"
    val votesA = parts.getOrNull(2)?.toIntOrNull() ?: 5
    val votesB = parts.getOrNull(3)?.toIntOrNull() ?: 4
    var playingSide by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(playingSide) {
        if (playingSide != null) {
            delay(1800L)
            playingSide = null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
            Text("تحدي مقاطع الصوت (10ث)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        }
        Text(message.text, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(
                selected = playingSide == "A",
                onClick = { playingSide = "A"; onVote("A") },
                label = { Text("$clipA ($votesA)") },
                leadingIcon = { Icon(if (playingSide == "A") Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f),
            )
            FilterChip(
                selected = playingSide == "B",
                onClick = { playingSide = "B"; onVote("B") },
                label = { Text("$clipB ($votesB)") },
                leadingIcon = { Icon(if (playingSide == "B") Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun StudyRoomCardView(
    message: MessageEntity,
    items: List<StudyItemEntity>,
    onToggleItem: (StudyItemEntity) -> Unit,
    onOpenRoom: () -> Unit,
) {
    val done = items.count { it.isDone }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text("غرفة مذاكرة / مشاهدة مشتركة", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text(message.text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        items.take(3).forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().clickable { onToggleItem(item) }.padding(vertical = 2.dp),
            ) {
                Icon(
                    imageVector = if (item.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (item.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.clickable(onClick = onOpenRoom),
        ) {
            Text(
                text = "فتح الغرفة ($done/${items.size} مكتمل)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun SketchBubbleView(message: MessageEntity) {
    val defaultStrokeColor = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("🎨 رسمة من السبورة التشاركية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f)),
        ) {
            val strokes = message.extraPayload.split("|")
            strokes.forEach { rawStroke ->
                // Supports both "#RRGGBB:width@x,y;..." and legacy "x,y;..." formats
                val colorAndPoints = if ("@" in rawStroke) {
                    val header = rawStroke.substringBefore("@")
                    val body = rawStroke.substringAfter("@")
                    val hexPart = header.substringBefore(":")
                    val widthPart = header.substringAfter(":", "7").toFloatOrNull() ?: 7f
                    val parsedColor = runCatching { Color(android.graphics.Color.parseColor(hexPart)) }
                        .getOrDefault(defaultStrokeColor)
                    Triple(parsedColor, widthPart, body)
                } else {
                    Triple(defaultStrokeColor, 7f, rawStroke)
                }
                val pts = colorAndPoints.third.split(";").mapNotNull { pair ->
                    val coords = pair.split(",")
                    if (coords.size != 2) null
                    else {
                        val x = coords[0].toFloatOrNull() ?: return@mapNotNull null
                        val y = coords[1].toFloatOrNull() ?: return@mapNotNull null
                        Offset(x * size.width, y * size.height)
                    }
                }
                if (pts.size >= 2) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = colorAndPoints.first,
                        style = Stroke(width = colorAndPoints.second, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
    }
}

@Composable
fun RoundRecapBubbleView(message: MessageEntity) {
    val parts = message.extraPayload.split("|")
    val sideA = parts.getOrNull(0) ?: "أ"
    val pctA = parts.getOrNull(1) ?: "50"
    val sideB = parts.getOrNull(2) ?: "ب"
    val pctB = parts.getOrNull(3) ?: "50"
    val mvp = parts.getOrNull(4) ?: "نادية"
    val faragColors = LocalFaragColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(faragColors.sideA.copy(alpha = 0.16f), faragColors.sideB.copy(alpha = 0.16f))
                )
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
            Text("ملخص جولة لايف", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
        }
        Text(message.text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$sideA: $pctA%", style = MaterialTheme.typography.labelMedium, color = faragColors.sideA)
            Text("$sideB: $pctB%", style = MaterialTheme.typography.labelMedium, color = faragColors.sideB)
        }
        Text("👑 MVP الجمهور: $mvp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AntiSpoofBadge(
    report: LinkSafetyReport,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
        modifier = Modifier.padding(top = 6.dp).clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.Warning, contentDescription = "تحذير رابط", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(15.dp))
            Text(
                text = "حماية الروابط: رابط مشبوه — اضغط للتفاصيل",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
