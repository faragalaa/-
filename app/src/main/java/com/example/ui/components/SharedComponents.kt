package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.LinkSafetyReport
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.LocalFaragColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    containerColor: Color = LocalFaragColors.current.glassCard,
    borderColor: Color = LocalFaragColors.current.glassBorder,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        content = content,
    )
}

@Composable
fun FaragAvatar(
    avatarKey: String,
    name: String,
    size: Dp = 48.dp,
    customUri: String = "",
    showOnlineDot: Boolean = false,
    isOnline: Boolean = false,
    gradientRing: Boolean = false,
) {
    val faragColors = LocalFaragColors.current
    val outerModifier = if (gradientRing) {
        Modifier
            .size(size + 6.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary)
                )
            )
            .padding(3.dp)
    } else {
        Modifier.size(size)
    }

    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = outerModifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            when {
                customUri.isNotBlank() -> {
                    AsyncImage(
                        model = Uri.parse(customUri),
                        contentDescription = stringResource(R.string.cd_avatar),
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }
                avatarKey == "farag" -> {
                    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_avatar_farag) else null
                    AsyncImage(
                        model = R.drawable.img_avatar_farag,
                        contentDescription = name,
                        placeholder = preview,
                        error = preview,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }
                avatarKey == "nadia" -> {
                    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_avatar_nadia) else null
                    AsyncImage(
                        model = R.drawable.img_avatar_nadia,
                        contentDescription = name,
                        placeholder = preview,
                        error = preview,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }
                avatarKey == "group_coffee" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(AvatarGradients[3])),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Coffee,
                            contentDescription = name,
                            tint = Color.White,
                            modifier = Modifier.size(size * 0.5f),
                        )
                    }
                }
                avatarKey == "group_study" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(AvatarGradients[2])),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = name,
                            tint = Color.White,
                            modifier = Modifier.size(size * 0.5f),
                        )
                    }
                }
                avatarKey == "vault_vip" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(AvatarGradients[4])),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = name,
                            tint = Color.White,
                            modifier = Modifier.size(size * 0.48f),
                        )
                    }
                }
                else -> {
                    val gradient = AvatarGradients[kotlin.math.abs(avatarKey.hashCode()) % AvatarGradients.size]
                    val initial = name.trim().firstOrNull()?.toString() ?: "ف"
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(gradient)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = (size.value * 0.4f).sp,
                            ),
                        )
                    }
                }
            }
        }
        if (showOnlineDot && isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(faragColors.onlineGreen)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
            )
        }
    }
}

@Composable
fun AiFirebaseNoticeBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.ai_firebase_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}

@Composable
fun TypingPulseText(
    text: String = stringResource(R.string.typing_now),
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "typingPulse")
    val alpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulseAlpha",
    )
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.alpha(alpha),
    )
}

@Composable
fun AnimatedWaveform(
    isPlaying: Boolean,
    progress: Float,
    barColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val heights = remember {
        listOf(0.3f, 0.55f, 0.8f, 0.45f, 0.95f, 0.65f, 0.35f, 0.85f, 0.6f, 1f, 0.5f, 0.75f, 0.4f, 0.9f, 0.55f, 0.3f, 0.7f, 0.45f)
    }
    val infinite = rememberInfiniteTransition(label = "waveAnim")
    val shimmer by infinite.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "waveShimmer",
    )
    Row(
        modifier = modifier.height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        heights.forEachIndexed { index, base ->
            val ratio = index.toFloat() / heights.size
            val active = ratio <= progress
            val factor = if (isPlaying && index % 2 == 0) shimmer else 1f
            val h = (26.dp * (base * factor).coerceIn(0.2f, 1f))
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (active) barColor else trackColor),
            )
        }
    }
}

@Composable
fun FloatingReactionBurst(
    emoji: String,
    triggerKey: Int,
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0 || emoji.isBlank()) return
    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
    }
    if (progress.value < 1f) {
        val yOffset = (-140 * progress.value).roundToInt()
        val alpha = (1f - progress.value).coerceIn(0f, 1f)
        Row(
            modifier = modifier
                .offset { IntOffset(0, yOffset) }
                .alpha(alpha),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = emoji, fontSize = 26.sp)
            Text(text = emoji, fontSize = 34.sp)
            Text(text = emoji, fontSize = 24.sp)
        }
    }
}

@Composable
fun AntiSpoofWarningDialog(
    report: LinkSafetyReport,
    onDismiss: () -> Unit,
    onProceedAnyway: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (report.isSuspicious) Icons.Rounded.Warning else Icons.Rounded.Shield,
                contentDescription = null,
                tint = if (report.isSuspicious) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = if (report.isSuspicious) "تحذير! رابط مشبوه" else "فحص الرابط آمن",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = report.url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                report.reasons.forEach { reason ->
                    Text(
                        text = "• $reason",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onProceedAnyway) {
                Text("فهمت")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("إغلاق بأمان")
            }
        },
    )
}

fun formatTimeShort(timestampMs: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date(timestampMs))
}

fun formatCountdown(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    val m = s / 60
    val r = s % 60
    return String.format(Locale.US, "%02d:%02d", m, r)
}
