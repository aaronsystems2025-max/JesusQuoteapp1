package com.example.jesusquoteapp1.presentation.screens.profile

import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.jesusquoteapp1.presentation.theme.*

private val Cream      = Color(0xFFFDF5E6)
private val DeepBrown  = Color(0xFF3E1F00)
private val WarmBrown  = Color(0xFF7B4A1E)
private val GoldAccent = Color(0xFFD4A03A)
private val SoftGold   = Color(0xFFF5D98B)
private val DividerClr = Color(0xFFE8D9C0)

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val streak       by viewModel.streak.collectAsState()
    val isDark       by viewModel.isDarkMode.collectAsState()
    val language     by viewModel.language.collectAsState()
    val notifOn      by viewModel.notificationsEnabled.collectAsState()
    val notifHour    by viewModel.notificationHour.collectAsState()
    val notifMinute  by viewModel.notificationMinute.collectAsState()
    val context      = LocalContext.current

    val bg      = if (isDark) Color(0xFF1A1209) else Cream
    val surface = if (isDark) Color(0xFF2C1E0D) else Color.White
    val onSurf  = if (isDark) Color(0xFFEDD9B0) else DeepBrown
    val divider = if (isDark) Color(0xFF3D2A14) else DividerClr

    fun showTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute -> viewModel.setNotificationTime(hour, minute, context) },
            notifHour,
            notifMinute,
            false
        ).show()
    }

    val timeLabel = remember(notifHour, notifMinute) {
        val amPm = if (notifHour < 12) "AM" else "PM"
        val h    = if (notifHour % 12 == 0) 12 else notifHour % 12
        val m    = notifMinute.toString().padStart(2, '0')
        "$h:$m $amPm"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
    ) {

        // ── Hero header ──────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(DeepBrown, WarmBrown, Color(0xFF9C5E2B)))
                )
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()) {

                // Avatar circle
                Box(
                    Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(GoldAccent, WarmBrown))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✝", fontSize = 34.sp)
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "My Profile",
                    color = SoftGold,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    "Walking in faith, daily",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Serif
                )
            }
        }

        // ── Streak banner ────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .offset(y = (-16).dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(GoldAccent, Color(0xFFB87E20))))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔥", fontSize = 32.sp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        "$streak Day Streak",
                        color = DeepBrown,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        "Keep reading God's word daily",
                        color = DeepBrown.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // ── Notifications section ────────────────────────────────────────
        SectionTitle("🔔 Daily Reminder", onSurf)

        PremiumCard(surface, divider) {
            // Toggle row
            SettingRow(
                icon        = Icons.Filled.Notifications,
                label       = "Daily verse reminder",
                sublabel    = if (notifOn) "Scheduled at $timeLabel" else "Tap to enable",
                iconTint    = GoldAccent,
                onSurf      = onSurf,
                trailing    = {
                    Switch(
                        checked         = notifOn,
                        onCheckedChange = { viewModel.setNotifications(it, context) },
                        colors          = SwitchDefaults.colors(
                            checkedThumbColor   = Color.White,
                            checkedTrackColor   = GoldAccent
                        )
                    )
                }
            )

            // Time picker row — only shown when notifications ON
            AnimatedVisibility(visible = notifOn) {
                Column {
                    Divider(color = divider, thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { showTimePicker() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, null,
                                tint = GoldAccent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Reminder Time",
                                    color = onSurf,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Serif)
                                Text("Tap to change",
                                    color = onSurf.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Serif)
                            }
                        }
                        // Time badge
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldAccent.copy(alpha = 0.15f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(timeLabel,
                                color      = GoldAccent,
                                fontSize   = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Appearance ───────────────────────────────────────────────────
        SectionTitle("🎨 Appearance", onSurf)

        PremiumCard(surface, divider) {
            SettingRow(
                icon     = Icons.Filled.DarkMode,
                label    = "Dark Mode",
                sublabel = if (isDark) "Night theme active" else "Light theme active",
                iconTint = if (isDark) Color(0xFF9090FF) else WarmBrown,
                onSurf   = onSurf,
                trailing = {
                    Switch(
                        checked         = isDark,
                        onCheckedChange = { viewModel.setDarkMode(it) },
                        colors          = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = GoldAccent
                        )
                    )
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        // ── Language ─────────────────────────────────────────────────────
        SectionTitle("🌍 Language", onSurf)

        PremiumCard(surface, divider) {
            val langs = listOf(
                Triple("en", "English",  "The Word in English"),
                Triple("ta", "தமிழ்",   "வேத வசனம்"),
                Triple("hi", "हिंदी",    "बाइबल वचन")
            )
            langs.forEachIndexed { idx, (code, label, sub) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setLanguage(code) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = language == code,
                        onClick  = { viewModel.setLanguage(code) },
                        colors   = RadioButtonDefaults.colors(
                            selectedColor   = GoldAccent,
                            unselectedColor = onSurf.copy(alpha = 0.4f)
                        )
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(label,
                            color      = onSurf,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 15.sp,
                            fontFamily = FontFamily.Serif)
                        Text(sub,
                            color    = onSurf.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Serif)
                    }
                }
                if (idx < langs.lastIndex)
                    Divider(color = divider, thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        Spacer(Modifier.height(80.dp))
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

@Composable
private fun SectionTitle(text: String, color: Color) {
    Text(
        text,
        Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        fontWeight   = FontWeight.Bold,
        fontSize     = 13.sp,
        color        = color.copy(alpha = 0.6f),
        letterSpacing = 0.8.sp,
        fontFamily   = FontFamily.Serif
    )
}

@Composable
private fun PremiumCard(
    surface : Color,
    divider : Color,
    content : @Composable ColumnScope.() -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingRow(
    icon     : androidx.compose.ui.graphics.vector.ImageVector,
    label    : String,
    sublabel : String,
    iconTint : Color,
    onSurf   : Color,
    trailing : @Composable () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(label,
                    color      = onSurf,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Serif)
                Text(sublabel,
                    color    = onSurf.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Serif)
            }
        }
        Spacer(Modifier.width(8.dp))
        trailing()
    }
}