package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatTextdirectionRToL
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPrefs
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.FaragAvatar
import com.example.ui.components.GlassCard

@Composable
fun ProfileScreen(
    prefs: UserPrefs,
    sentCount: Int,
    bookmarksCount: Int,
    onUpdateProfile: (displayName: String, username: String, bio: String, avatarKey: String, customUri: String) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleRtl: () -> Unit,
    onToggleOfflineMode: () -> Unit,
    onChangeVaultPin: (String) -> Unit,
    onSignOutToSetup: () -> Unit,
) {
    var showEditProfile by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateProfile(prefs.displayName, prefs.username, prefs.bio, prefs.avatarKey, uri.toString())
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("حسابي والإعدادات", style = MaterialTheme.typography.headlineSmall)
        }

        // Profile Hero Card
        item {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FaragAvatar(
                        avatarKey = prefs.avatarKey,
                        name = prefs.displayName,
                        size = 86.dp,
                        customUri = prefs.customAvatarUri,
                        showOnlineDot = true,
                        isOnline = !prefs.offlineMode,
                        gradientRing = true,
                    )
                    Text(prefs.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("@${prefs.username}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(prefs.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        Button(onClick = { showEditProfile = true }, modifier = Modifier.testTag("edit_profile_button")) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تعديل البيانات")
                        }
                        OutlinedButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تغيير الصورة")
                        }
                    }
                }
            }
        }

        // Opt-in Trust & Vibe Meter Breakdown
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("مقياس الثقة والأجواء (اختياري)", style = MaterialTheme.typography.titleSmall)
                    }
                    if (prefs.vibeMeterOptIn) {
                        val score = (88 + (prefs.totalVotesCast % 11)).coerceAtMost(99)
                        Text("مستواك الحالي: متفاعل إيجابي 🔥 ($score%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        LinearProgressIndicator(
                            progress = { score / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                        )
                        Text(
                            text = "رسائل: $sentCount • كروت محفوظة: $bookmarksCount • أصوات: ${prefs.totalVotesCast} • انتصارات: ${prefs.roundsWon}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = "المقياس مخفي حالياً — يمكنك تفعيله من خزنة الخصوصية في أي وقت.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Settings Switches
        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileSwitchRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "الوضع الداكن (Nile Obsidian)",
                        subtitle = "واجهة ليلية أنيقة مع لمسات زجاجية زمردية",
                        checked = prefs.darkMode,
                        onToggle = onToggleDarkMode,
                    )
                    ProfileSwitchRow(
                        icon = Icons.Rounded.FormatTextdirectionRToL,
                        title = "اتجاه الواجهة العربي (RTL)",
                        subtitle = "تبديل الاتجاه بين اليمين-لليسار والعكس",
                        checked = prefs.isRtl,
                        onToggle = onToggleRtl,
                    )
                    ProfileSwitchRow(
                        icon = Icons.Rounded.CloudOff,
                        title = "محاكاة وضع بدون اتصال",
                        subtitle = "لتجربة طابور المسودات التلقائي داخل الدردشات",
                        checked = prefs.offlineMode,
                        onToggle = onToggleOfflineMode,
                    )
                }
            }
        }

        // AI Status Notice
        item { AiFirebaseNoticeBanner() }

        // Actions
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showPinDialog = true },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تغيير PIN الخزنة")
                }
                OutlinedButton(
                    onClick = onSignOutToSetup,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("شاشة الإعداد")
                }
            }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(prefs.displayName) }
        var user by remember { mutableStateOf(prefs.username) }
        var bio by remember { mutableStateOf(prefs.bio) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("تعديل الملف الشخصي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true)
                    OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("اسم المستخدم") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("النبذة") }, maxLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, user, bio, prefs.avatarKey, prefs.customAvatarUri)
                    showEditProfile = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("إلغاء") } },
        )
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("تغيير رمز PIN للخزنة") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text("رمز جديد من 4 أرقام") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = { onChangeVaultPin(newPin); showPinDialog = false },
                    enabled = newPin.length == 4,
                ) { Text("تحديث") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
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
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
