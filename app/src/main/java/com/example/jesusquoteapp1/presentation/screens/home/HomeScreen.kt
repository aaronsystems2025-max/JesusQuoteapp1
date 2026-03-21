package com.example.jesusquoteapp1.presentation.screens.home

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.presentation.theme.*
import com.example.jesusquoteapp1.presentation.viewmodel.HomeViewModel
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

// ── Palette ───────────────────────────────────────────────────────────────────
private val Parchment   = Color(0xFFFDF5E6)
private val DeepBrown   = Color(0xFF3E1F00)
private val WarmBrown   = Color(0xFF7B4A1E)
private val GoldAccent  = Color(0xFFD4A03A)
private val SoftGold    = Color(0xFFF5D98B)
private val NightDeep   = Color(0xFF0D1117)
private val NightMid    = Color(0xFF161D27)
private val NightSurf   = Color(0xFF1E2A3B)

private val MOODS = listOf(
    "😰 Anxious", "😓 Stressed", "😴 Tired", "😨 Afraid", "🌀 Lost",
    "😔 Lonely", "🤔 Doubtful", "😩 Overwhelmed", "💔 Grieving", "🔍 Seeking"
)

@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val context      = LocalContext.current
    val dailyVerse   by viewModel.dailyVerse.collectAsState()
    val newVerse     by viewModel.currentVerse.collectAsState()
    val isLoading    by viewModel.isLoading.collectAsState()
    val favorites    by viewModel.favorites.collectAsState()
    val moodVerse    by viewModel.moodVerse.collectAsState()
    val selectedMood by viewModel.selectedMood.collectAsState()

    val hour    = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val isNight = hour !in 5..17

    var showNoteDialog  by remember { mutableStateOf(false) }
    var noteTargetVerse by remember { mutableStateOf<Verse?>(null) }

    if (showNoteDialog && noteTargetVerse != null) {
        ReflectionDialog(
            verse     = noteTargetVerse!!,
            existing  = viewModel.getNote(noteTargetVerse!!.id),
            onSave    = { note ->
                viewModel.saveNote(noteTargetVerse!!.id, note)
                shareThought(context, noteTargetVerse!!, note)
                showNoteDialog = false
            },
            onDismiss = { showNoteDialog = false }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(if (isNight) NightDeep else Parchment)
            .verticalScroll(rememberScrollState())
    ) {

        // ── Hero Header ──────────────────────────────────────────────────
        HeroHeader(isNight = isNight, hour = hour)

        Spacer(Modifier.height(20.dp))

        // ── Daily Verse ──────────────────────────────────────────────────
        PremiumSectionLabel("📅 Verse of the Day", isNight)

        if (isLoading) {
            Box(
                Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GoldAccent)
            }
        } else {
            HeroVerseCard(
                verse     = dailyVerse,
                isFav     = dailyVerse.id in favorites,
                isNight   = isNight,
                onFav     = { viewModel.toggleFavorite(dailyVerse.id) },
                onShare   = { shareVerseText(context, dailyVerse) },
                onCard    = { shareVerseAsCard(context, dailyVerse) },
                onNote    = { noteTargetVerse = dailyVerse; showNoteDialog = true }
            )
        }

        Spacer(Modifier.height(12.dp))

        // ── New Verse button ─────────────────────────────────────────────
        Button(
            onClick  = { viewModel.getNewVerse() },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            enabled  = !isLoading,
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(
                containerColor = GoldAccent,
                contentColor   = DeepBrown
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Icon(Icons.Filled.AutoAwesome, null, Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "✨ Reveal New Verse",
                fontFamily  = FontFamily.Serif,
                fontWeight  = FontWeight.Bold,
                fontSize    = 15.sp,
                modifier    = Modifier.padding(vertical = 4.dp)
            )
        }

        // ── New Verse card ───────────────────────────────────────────────
        AnimatedVisibility(
            visible = !isLoading && newVerse.id.isNotBlank() && newVerse.id != dailyVerse.id,
            enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                SecondaryVerseCard(
                    verse   = newVerse,
                    isFav   = newVerse.id in favorites,
                    isNight = isNight,
                    onFav   = { viewModel.toggleFavorite(newVerse.id) },
                    onShare = { shareVerseText(context, newVerse) },
                    onNote  = { noteTargetVerse = newVerse; showNoteDialog = true }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Verse for Your Situation ─────────────────────────────────────
        PremiumSectionLabel("🎯 Verse for Your Situation", isNight)

        val subColor = if (isNight) Color(0xFF8899AA) else WarmBrown.copy(alpha = 0.6f)
        Text(
            "How are you feeling today?",
            Modifier.padding(horizontal = 20.dp),
            fontSize   = 13.sp,
            color      = subColor,
            fontFamily = FontFamily.Serif
        )
        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding        = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MOODS) { mood ->
                val rawMood = mood.substringAfter(" ")
                val selected = selectedMood == rawMood
                FilterChip(
                    selected = selected,
                    onClick  = { viewModel.selectMood(if (selected) null else rawMood) },
                    label    = {
                        Text(mood, fontFamily = FontFamily.Serif, fontSize = 13.sp)
                    },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldAccent,
                        selectedLabelColor     = DeepBrown,
                        containerColor         = if (isNight) NightSurf else Color.White,
                        labelColor             = if (isNight) Color(0xFFCCBBA0) else WarmBrown
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled         = true,
                        selected        = selected,
                        borderColor     = if (isNight) Color(0xFF3D3020) else GoldAccent.copy(alpha = 0.4f),
                        selectedBorderColor = GoldAccent
                    )
                )
            }
        }

        moodVerse?.let { mv ->
            Spacer(Modifier.height(12.dp))
            SecondaryVerseCard(
                verse   = mv,
                isFav   = mv.id in favorites,
                isNight = isNight,
                onFav   = { viewModel.toggleFavorite(mv.id) },
                onShare = { shareVerseText(context, mv) },
                onNote  = { noteTargetVerse = mv; showNoteDialog = true }
            )
        }

        Spacer(Modifier.height(88.dp))
    }
}

// ── Hero Header ───────────────────────────────────────────────────────────────

@Composable
private fun HeroHeader(isNight: Boolean, hour: Int) {
    val greeting = when (hour) {
        in 5..11  -> "🌅 Good Morning"
        in 12..17 -> "☀️ Good Afternoon"
        else      -> "🌙 Good Evening"
    }
    val subtext = when (hour) {
        in 5..11  -> "Start your day in the Word"
        in 12..17 -> "A midday moment with God"
        else      -> "Rest in His promises tonight"
    }

    val gradient = if (isNight)
        Brush.verticalGradient(listOf(NightMid, NightDeep))
    else
        Brush.verticalGradient(listOf(DeepBrown, WarmBrown, Color(0xFFA06030)))

    Box(
        Modifier
            .fillMaxWidth()
            .background(gradient)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column {
            Text(
                greeting,
                color      = SoftGold,
                fontSize   = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Spacer(Modifier.height(4.dp))
            Text(
                subtext,
                color    = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                fontFamily = FontFamily.Serif
            )
        }
        // Decorative cross top-right
        Text(
            "✝",
            color    = Color.White.copy(alpha = 0.08f),
            fontSize = 90.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-10).dp)
        )
    }
}

// ── Hero Verse Card ───────────────────────────────────────────────────────────

@Composable
fun HeroVerseCard(
    verse   : Verse,
    isFav   : Boolean,
    isNight : Boolean,
    onFav   : () -> Unit,
    onShare : () -> Unit,
    onCard  : () -> Unit,
    onNote  : () -> Unit
) {
    val gradient = if (isNight)
        Brush.linearGradient(listOf(Color(0xFF1A2E1A), Color(0xFF0D1F0D)))
    else
        Brush.linearGradient(listOf(DeepBrown, WarmBrown))

    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(10.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(gradient)
            .padding(22.dp)
    ) {
        Column {
            // Category pill
            if (verse.category.isNotBlank()) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        verse.category.replaceFirstChar { it.uppercase() },
                        color      = SoftGold,
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            // Verse text
            Text(
                "\u201c${verse.textEn}\u201d",
                color      = Color.White,
                fontSize   = 18.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Serif
            )
            Spacer(Modifier.height(12.dp))

            // Reference
            Text(
                "\u2014 ${verse.reference}",
                color      = GoldAccent,
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif
            )

            Spacer(Modifier.height(14.dp))
            Divider(color = Color.White.copy(alpha = 0.12f))
            Spacer(Modifier.height(8.dp))

            // Action row
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onFav, modifier = Modifier.size(40.dp)) {
                    Icon(
                        if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        "Favorite",
                        tint     = if (isFav) Color(0xFFFF6B6B) else Color.White.copy(0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onNote, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.EditNote, "Reflect",
                        tint = Color.White.copy(0.7f), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onCard, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Image, "Share Card",
                        tint = Color.White.copy(0.7f), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onShare, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Share, "Share",
                        tint = Color.White.copy(0.7f), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// ── Secondary Verse Card ──────────────────────────────────────────────────────

@Composable
fun SecondaryVerseCard(
    verse   : Verse,
    isFav   : Boolean,
    isNight : Boolean,
    onFav   : () -> Unit,
    onShare : () -> Unit,
    onNote  : () -> Unit
) {
    val surface  = if (isNight) NightSurf else Color.White
    val onSurf   = if (isNight) Color(0xFFE0CBA8) else DeepBrown
    val divClr   = if (isNight) Color(0xFF2E3D4E) else Color(0xFFEEE0C8)

    Card(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(containerColor = surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            if (verse.category.isNotBlank()) {
                Text(
                    verse.category.replaceFirstChar { it.uppercase() },
                    color      = GoldAccent,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                "\u201c${verse.textEn}\u201d",
                color      = onSurf,
                fontSize   = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily.Serif
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "\u2014 ${verse.reference}",
                color      = GoldAccent,
                fontSize   = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif
            )
            Spacer(Modifier.height(10.dp))
            Divider(color = divClr)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onFav, modifier = Modifier.size(38.dp)) {
                    Icon(
                        if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        "Favorite",
                        tint     = if (isFav) Color(0xFFFF6B6B) else onSurf.copy(0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onNote, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Outlined.EditNote, "Reflect",
                        tint = onSurf.copy(0.5f), modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onShare, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Filled.Share, "Share",
                        tint = onSurf.copy(0.5f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// ── Section Label ─────────────────────────────────────────────────────────────

@Composable
fun PremiumSectionLabel(text: String, isNight: Boolean) {
    Text(
        text,
        Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        fontWeight   = FontWeight.Bold,
        fontSize     = 16.sp,
        color        = if (isNight) SoftGold else DeepBrown,
        fontFamily   = FontFamily.Serif
    )
}

// ── Reflection Dialog ─────────────────────────────────────────────────────────

@Composable
fun ReflectionDialog(
    verse     : Verse,
    existing  : String,
    onSave    : (String) -> Unit,
    onDismiss : () -> Unit
) {
    var note by remember { mutableStateOf(existing) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("📝 My Reflection", fontFamily = FontFamily.Serif) },
        text             = {
            Column {
                Text(
                    "\u201c${verse.textEn.take(80)}\u2026\u201d",
                    fontSize   = 13.sp,
                    color      = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    lineHeight = 18.sp,
                    fontFamily = FontFamily.Serif
                )
                Spacer(Modifier.height(12.dp))
                Text("What does this verse mean to you?",
                    fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value          = note,
                    onValueChange  = { note = it },
                    modifier       = Modifier.fillMaxWidth().height(120.dp),
                    placeholder    = { Text("Write your thoughts...") },
                    maxLines       = 6
                )
            }
        },
        confirmButton    = { TextButton(onClick = { onSave(note) }) { Text("Save & Share") } },
        dismissButton    = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SectionLabel(text: String) = PremiumSectionLabel(text, isNight = false)

// ── Share helpers ─────────────────────────────────────────────────────────────

fun shareVerseText(context: Context, verse: Verse) {
    val text = "\u201c${verse.textEn}\u201d\n\u2014 ${verse.reference}\n\nShared via Daily Bible Verse \uD83D\uDE4F"
    context.startActivity(Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) },
        "Share Verse"
    ))
}

fun shareThought(context: Context, verse: Verse, thought: String) {
    val text = "My reflection on ${verse.reference}:\n\n\"$thought\"\n\n\u201c${verse.textEn}\u201d\n\nShared via Daily Bible Verse \uD83D\uDE4F"
    context.startActivity(Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) },
        "Share Reflection"
    ))
}

fun shareVerseAsCard(context: Context, verse: Verse) {
    val bmp  = createShareBitmap(verse)
    val file = File(context.cacheDir, "verse_${System.currentTimeMillis()}.png")
    FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    context.startActivity(Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
            type = "image/*"; putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "\u201c${verse.textEn}\u201d \u2014 ${verse.reference}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }, "Share Verse Card"
    ))
}

private fun createShareBitmap(verse: Verse): Bitmap {
    val w = 1080; val h = 1080
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    val gradient = android.graphics.LinearGradient(
        0f, 0f, w.toFloat(), h.toFloat(),
        intArrayOf(0xFF2C1000.toInt(), 0xFF7B4A1E.toInt(), 0xFFD4A03A.toInt()),
        floatArrayOf(0f, 0.5f, 1f), android.graphics.Shader.TileMode.CLAMP
    )
    canvas.drawPaint(android.graphics.Paint().apply { shader = gradient })
    val cp = android.graphics.Paint().apply { color = 0x33FFFFFF; strokeWidth = 6f; style = android.graphics.Paint.Style.STROKE }
    canvas.drawLine(w/2f, 60f, w/2f, 260f, cp)
    canvas.drawLine(w/2f-80f, 150f, w/2f+80f, 150f, cp)
    canvas.drawRoundRect(40f, 40f, (w-40).toFloat(), (h-40).toFloat(), 40f, 40f,
        android.graphics.Paint().apply { color = 0x33FFFFFF; strokeWidth = 3f; style = android.graphics.Paint.Style.STROKE })
    val tp = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt(); textSize = 44f; textAlign = android.graphics.Paint.Align.CENTER }
    var y = 420f
    var line = ""
    for (word in verse.textEn.split(" ")) {
        val test = if (line.isEmpty()) word else "$line $word"
        if (tp.measureText(test) < w - 160f) line = test
        else { canvas.drawText(line, w/2f, y, tp); y += 60f; line = word }
    }
    if (line.isNotEmpty()) canvas.drawText(line, w/2f, y, tp)
    canvas.drawText("\u2014 ${verse.reference}", w/2f, y + 80f,
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFD700.toInt(); textSize = 38f; isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER })
    canvas.drawText("Daily Bible Verse \uD83D\uDE4F", w/2f, h - 60f,
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99FFFFFF.toInt(); textSize = 26f; textAlign = android.graphics.Paint.Align.CENTER })
    return bmp
}