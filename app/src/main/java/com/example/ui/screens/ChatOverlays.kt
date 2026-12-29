package com.example.ui.screens

import kotlinx.coroutines.launch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.data.ai.DialectTarget
import com.example.data.ai.MoodTone
import com.example.data.local.DraftEntity
import com.example.data.local.MessageEntity
import com.example.data.local.StudyItemEntity
import com.example.data.local.WallpaperTheme
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.viewmodel.AiSheetState

private data class SketchStroke(
    val colorHex: String,
    val color: Color,
    val widthPx: Float,
    val points: List<Offset>,
)

@Composable
fun WhiteboardSketchDialog(
    onDismiss: () -> Unit,
    onSendSketch: (String) -> Unit,
) {
    val palette = remember {
        listOf(
            "#00E5A3" to Color(0xFF00E5A3),
            "#FF4D6D" to Color(0xFFFF4D6D),
            "#FFB84D" to Color(0xFFFFB84D),
            "#00D4FF" to Color(0xFF00D4FF),
            "#FFFFFF" to Color(0xFFFFFFFF),
        )
    }
    var selectedColorPair by remember { mutableStateOf(palette.first()) }
    var selectedWidth by remember { mutableStateOf(8f) }
    val strokes = remember { mutableStateListOf<SketchStroke>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("السبورة التشاركية 🎨") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ارسم فكرتك بألوان متعددة وشاركها فوراً في الشات!", style = MaterialTheme.typography.bodySmall)
                // Color & width controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        palette.forEach { pair ->
                            val isSelected = selectedColorPair.first == pair.first
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(pair.second)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Gray.copy(alpha = 0.5f),
                                        shape = CircleShape,
                                    )
                                    .clickable { selectedColorPair = pair },
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                        enabled = strokes.isNotEmpty(),
                        modifier = Modifier.testTag("sketch_undo_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "تراجع")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("رفيع" to 5f, "متوسط" to 9f, "عريض" to 15f).forEach { (label, w) ->
                        FilterChip(
                            selected = selectedWidth == w,
                            onClick = { selectedWidth = w },
                            label = { Text(label) },
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E1620))
                        .onSizeChanged { if (it.width > 0 && it.height > 0) canvasSize = it }
                        .pointerInput(selectedColorPair, selectedWidth) {
                            detectDragGestures(
                                onDragStart = { offset -> currentPoints = listOf(offset) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentPoints = currentPoints + change.position
                                },
                                onDragEnd = {
                                    if (currentPoints.size >= 2) {
                                        strokes.add(
                                            SketchStroke(
                                                colorHex = selectedColorPair.first,
                                                color = selectedColorPair.second,
                                                widthPx = selectedWidth,
                                                points = currentPoints,
                                            )
                                        )
                                    }
                                    currentPoints = emptyList()
                                },
                            )
                        },
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val allStrokes = strokes.toList() + if (currentPoints.size >= 2) {
                            listOf(SketchStroke(selectedColorPair.first, selectedColorPair.second, selectedWidth, currentPoints))
                        } else emptyList()
                        allStrokes.forEach { st ->
                            val path = Path().apply {
                                moveTo(st.points.first().x, st.points.first().y)
                                st.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = path,
                                color = st.color,
                                style = Stroke(width = st.widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { strokes.clear(); currentPoints = emptyList() }) {
                        Text("مسح السبورة")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val serialized = strokes.joinToString("|") { st ->
                        val ptsStr = st.points.joinToString(";") { p ->
                            val nx = (p.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val ny = (p.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            String.format(java.util.Locale.US, "%.3f,%.3f", nx, ny)
                        }
                        "${st.colorHex}:${st.widthPx.toInt()}@$ptsStr"
                    }
                    onSendSketch(serialized)
                },
                enabled = strokes.isNotEmpty(),
                modifier = Modifier.testTag("send_sketch_button"),
            ) {
                Text("إرسال الرسمة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCopilotSheet(
    state: AiSheetState,
    lastMessageText: String,
    onDismiss: () -> Unit,
    onSummarize: () -> Unit,
    onTranslate: (String, DialectTarget) -> Unit,
    onPostDebate: (String) -> Unit,
    onPostFlashcard: (String) -> Unit,
) {
    var topicInput by remember { mutableStateOf("") }
    var textToTranslate by remember { mutableStateOf(lastMessageText) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Text("مساعد فَرَج الذكي • كاشف الهبد", style = MaterialTheme.typography.titleLarge)
            }

            AiFirebaseNoticeBanner()

            // Catch-up summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("تلخيص المحادثة في 3 نقاط", style = MaterialTheme.typography.titleSmall)
                Button(onClick = onSummarize, modifier = Modifier.testTag("ai_summarize_button")) {
                    Text("لخّص الآن")
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }

            state.summary?.let { summary ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        summary.bullets.forEach { b ->
                            Text("• $b", style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("خطوات مقترحة:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        summary.actionItems.forEach { a ->
                            Text("✓ $a", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            HorizontalDivider()

            // Dialect Translator
            Text("مترجم اللهجات الفوري (مصري ↔ فصحى ↔ EN)", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = textToTranslate,
                onValueChange = { textToTranslate = it },
                placeholder = { Text("اكتب أو اختر رسالة للترجمة") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DialectTarget.entries.forEach { target ->
                    FilterChip(
                        selected = state.activeDialect == target && state.translationResult != null,
                        onClick = { onTranslate(textToTranslate, target) },
                        label = { Text(target.labelAr) },
                    )
                }
            }
            state.translationResult?.let { result ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(result, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                }
            }

            HorizontalDivider()

            // Instant Debate & Flashcard Generators
            OutlinedTextField(
                value = topicInput,
                onValueChange = { topicInput = it },
                label = { Text("موضوع كارت النقاش أو الفلاش كارد") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onPostDebate(topicInput); onDismiss() }, modifier = Modifier.weight(1f)) {
                    Text("كارت مع/ضد")
                }
                Button(onClick = { onPostFlashcard(topicInput); onDismiss() }, modifier = Modifier.weight(1f)) {
                    Text("فلاش كارد")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadForkSheet(
    parentMessage: MessageEntity,
    forkMessages: List<MessageEntity>,
    onDismiss: () -> Unit,
    onSendForkReply: (String) -> Unit,
) {
    var replyText by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ForkRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("غرفة تفريع النقاش (بدون زحمة)", style = MaterialTheme.typography.titleMedium)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(parentMessage.senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(parentMessage.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(forkMessages, key = { it.id }) { m ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (m.isFromMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(m.senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(m.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("اكتب في الفرع الجانبي...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onSendForkReply(replyText)
                            replyText = ""
                        }
                    },
                    modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyRoomSheet(
    items: List<StudyItemEntity>,
    onDismiss: () -> Unit,
    onAddItem: (String) -> Unit,
    onToggleItem: (StudyItemEntity) -> Unit,
    onDeleteItem: (String) -> Unit,
) {
    var input by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("📚 غرفة المذاكرة / المشاهدة المشتركة", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("أضف مهمة أو نقطة للمراجعة...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = { onAddItem(input); input = "" }, enabled = input.isNotBlank()) {
                    Text("إضافة")
                }
            }
            LazyColumn(
                modifier = Modifier.heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onToggleItem(item) }.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (item.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (item.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.bodyMedium)
                                Text("أضافها: ${item.authorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteItem(item.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageActionsSheet(
    message: MessageEntity,
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    onBookmark: () -> Unit,
    onFork: () -> Unit,
    onTranslate: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("🔥", "😂", "❤️", "👍", "😮", "👏").forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onReact(emoji); onDismiss() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }
            HorizontalDivider()
            ActionRow(Icons.Rounded.Reply, "رد على الرسالة") { onReply(); onDismiss() }
            ActionRow(Icons.Rounded.ForkRight, "تفريع لنقاش جانبي") { onFork(); onDismiss() }
            ActionRow(Icons.Rounded.Translate, "ترجمة اللهجة (مصري / فصحى / EN)") { onTranslate(); onDismiss() }
            ActionRow(Icons.Rounded.PushPin, if (message.isPinned) "إلغاء التثبيت" else "تثبيت الرسالة") { onPin(); onDismiss() }
            ActionRow(Icons.Rounded.Bookmark, if (message.isBookmarked) "إزالة من الكروت المحفوظة" else "تحويل إلى كارت محفوظ") { onBookmark(); onDismiss() }
            if (message.isFromMe && !message.isDeleted) {
                ActionRow(Icons.Rounded.Edit, "تعديل الرسالة") { onEdit(); onDismiss() }
                ActionRow(Icons.Rounded.Delete, "حذف الرسالة") { onDelete(); onDismiss() }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentTraySheet(
    onDismiss: () -> Unit,
    onPickImage: () -> Unit,
    onOpenSketch: () -> Unit,
    onSendVoice: () -> Unit,
    onSendHoldPeek: () -> Unit,
    onSendTimeCapsule: () -> Unit,
    onSendDebate: () -> Unit,
    onSendFlashcard: () -> Unit,
    onSendAudioDuel: () -> Unit,
    onOpenStudyRoom: () -> Unit,
    onTestRiskyLink: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("أدوات ومرفقات فَرَج التفاعلية", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TrayItem(Icons.Rounded.Image, "صورة") { onDismiss(); onPickImage() }
                TrayItem(Icons.Rounded.Brush, "سبورة") { onDismiss(); onOpenSketch() }
                TrayItem(Icons.Rounded.GraphicEq, "صوت FX") { onDismiss(); onSendVoice() }
                TrayItem(Icons.Rounded.Visibility, "اضغط وشوف") { onDismiss(); onSendHoldPeek() }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TrayItem(Icons.Rounded.HourglassTop, "كبسولة") { onDismiss(); onSendTimeCapsule() }
                TrayItem(Icons.Rounded.AutoAwesome, "مع / ضد") { onDismiss(); onSendDebate() }
                TrayItem(Icons.Rounded.Style, "فلاش كارد") { onDismiss(); onSendFlashcard() }
                TrayItem(Icons.Rounded.MenuBook, "مذاكرة") { onDismiss(); onOpenStudyRoom() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onDismiss(); onSendAudioDuel() },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تحدي صوت (10ث)")
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onDismiss(); onTestRiskyLink() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("اختبار رابط", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DraftQueueSheet(
    drafts: List<DraftEntity>,
    onDismiss: () -> Unit,
    onSendSingle: (DraftEntity) -> Unit,
    onUpdateDraft: (DraftEntity, String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onSendAll: () -> Unit,
) {
    var editingDraft by remember { mutableStateOf<DraftEntity?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("إدارة طابور المسودات (${drafts.size})", style = MaterialTheme.typography.titleMedium)
                if (drafts.isNotEmpty()) {
                    Button(onClick = { onSendAll(); onDismiss() }, modifier = Modifier.testTag("draft_sheet_send_all")) {
                        Text("إرسال الكل")
                    }
                }
            }
            if (drafts.isEmpty()) {
                Text(
                    text = "لا توجد مسودات معلّقة حالياً.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(drafts, key = { it.id }) { draft ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(draft.chatTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(draft.text, style = MaterialTheme.typography.bodyMedium)
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    IconButton(onClick = { editingDraft = draft }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل المسودة", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteDraft(draft.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف المسودة", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onSendSingle(draft) }) {
                                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال الآن", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    editingDraft?.let { draft ->
        var text by remember(draft.id) { mutableStateOf(draft.text) }
        AlertDialog(
            onDismissRequest = { editingDraft = null },
            title = { Text("تعديل المسودة") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                )
            },
            confirmButton = {
                Button(
                    onClick = { onUpdateDraft(draft, text); editingDraft = null },
                    enabled = text.isNotBlank(),
                ) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { editingDraft = null }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
private fun TrayItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
fun MoodRephraseDialog(
    originalDraft: String,
    onDismiss: () -> Unit,
    onPickMood: suspend (MoodTone) -> String,
    onApply: (String) -> Unit,
) {
    var preview by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<MoodTone?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغيير نبرة الرسالة ✨") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AiFirebaseNoticeBanner()
                Text("المسودة: «${originalDraft.ifBlank { "هنتقابل الساعة 7" }}»", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MoodTone.entries.forEach { mood ->
                        FilterChip(
                            selected = selected == mood,
                            onClick = {
                                selected = mood
                                scope.launch { preview = onPickMood(mood) }
                            },
                            label = { Text(mood.labelAr) },
                        )
                    }
                }
                if (preview.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(preview, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(preview) }, enabled = preview.isNotBlank()) {
                Text("استخدام النص")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        },
    )
}

@Composable
fun WallpaperPickerDialog(
    current: WallpaperTheme,
    onDismiss: () -> Unit,
    onSelect: (WallpaperTheme) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر خلفية وثيم الدردشة 🎨") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WallpaperTheme.entries.forEach { theme ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (theme == current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (theme == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(theme); onDismiss() },
                    ) {
                        Text(theme.labelAr, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(14.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        },
    )
}
