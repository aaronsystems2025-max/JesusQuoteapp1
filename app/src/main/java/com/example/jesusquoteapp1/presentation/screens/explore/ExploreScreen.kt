package com.example.jesusquoteapp1.presentation.screens.explore

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.data.model.VerseCategories
import com.example.jesusquoteapp1.presentation.screens.home.shareVerseText

// ── Palette ───────────────────────────────────────────────────────────────────
private val DeepBrown  = Color(0xFF3E1F00)
private val WarmBrown  = Color(0xFF7B4A1E)
private val GoldAccent = Color(0xFFD4A03A)
private val SoftGold   = Color(0xFFF5D98B)
private val Parchment  = Color(0xFFFDF5E6)

@Composable
fun ExploreScreen(viewModel: ExploreViewModel = hiltViewModel()) {
    val context        = LocalContext.current
    val uiState        by viewModel.uiState.collectAsState()
    val searchQuery    by viewModel.searchQuery.collectAsState()
    val searchResults  by viewModel.searchResults.collectAsState()
    val categoryVerses by viewModel.categoryVerses.collectAsState()
    val isLoading      by viewModel.isLoading.collectAsState()
    val favorites      by viewModel.favorites.collectAsState()
    val feedback       by viewModel.feedbackMessage.collectAsState()

    val snackbarHost = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        feedback?.let { snackbarHost.showSnackbar(it); viewModel.onEvent(ExploreEvent.DismissFeedback) }
    }

    Scaffold(
        snackbarHost    = { SnackbarHost(snackbarHost) },
        containerColor  = Parchment
    ) { scaffoldPadding ->
        Column(
            Modifier.fillMaxSize().padding(scaffoldPadding)
        ) {

            // ── Gradient header ──────────────────────────────────────
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(DeepBrown, WarmBrown)))
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Column {
                    Text("🔍 Explore",
                        color = SoftGold, fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Text("Search & discover God's word",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp, fontFamily = FontFamily.Serif)
                }
            }

            // ── Search bar ───────────────────────────────────────────
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(WarmBrown)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value          = searchQuery,
                    onValueChange  = { viewModel.onEvent(ExploreEvent.SearchQueryChanged(it)) },
                    modifier       = Modifier.fillMaxWidth(),
                    placeholder    = { Text("Search verse, keyword, book...",
                        fontFamily = FontFamily.Serif,
                        color = Color.White.copy(alpha = 0.5f)) },
                    leadingIcon    = { Icon(Icons.Filled.Search, "Search",
                        tint = GoldAccent) },
                    trailingIcon   = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onEvent(ExploreEvent.ClearSearch) }) {
                                Icon(Icons.Filled.Close, "Clear", tint = Color.White)
                            }
                        }
                    },
                    singleLine     = true,
                    shape          = RoundedCornerShape(14.dp),
                    colors         = OutlinedTextFieldDefaults.colors(
                        focusedTextColor         = Color.White,
                        unfocusedTextColor       = Color.White,
                        focusedBorderColor       = GoldAccent,
                        unfocusedBorderColor     = Color.White.copy(alpha = 0.3f),
                        cursorColor              = GoldAccent,
                        focusedContainerColor    = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor  = Color.White.copy(alpha = 0.08f)
                    )
                )
            }

            if (uiState.isSearching && searchQuery.length >= 2) {

                // ── Search results ───────────────────────────────────
                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                } else if (searchResults.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📖", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("No results for \"$searchQuery\"",
                                color = WarmBrown.copy(alpha = 0.6f),
                                fontFamily = FontFamily.Serif)
                        }
                    }
                } else {
                    Text("${searchResults.size} results",
                        Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        color    = WarmBrown.copy(alpha = 0.6f))
                    LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
                        items(searchResults, key = { it.id }) { verse ->
                            ExploreVerseRow(
                                verse   = verse,
                                isFav   = verse.id in favorites,
                                onFav   = { viewModel.onEvent(ExploreEvent.ToggleFavorite(verse.id)) },
                                onShare = { shareVerseText(context, verse) }
                            )
                        }
                    }
                }

            } else {

                // ── Category chips ───────────────────────────────────
                Text("📚 Categories",
                    Modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 6.dp),
                    fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    color = DeepBrown, fontFamily = FontFamily.Serif)

                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(VerseCategories.ALL_CATEGORIES) { cat ->
                        val selected = uiState.selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick  = { viewModel.onEvent(ExploreEvent.CategorySelected(cat)) },
                            label    = {
                                Text(
                                    "${VerseCategories.emojiFor(cat)} ${VerseCategories.labelFor(cat)}",
                                    fontFamily = FontFamily.Serif,
                                    fontSize   = 13.sp
                                )
                            },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor     = DeepBrown,
                                containerColor         = Color.White,
                                labelColor             = WarmBrown
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                } else {
                    Text("${categoryVerses.size} verses",
                        Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                        fontSize = 12.sp,
                        color    = WarmBrown.copy(alpha = 0.5f))
                    LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
                        items(categoryVerses, key = { it.id }) { verse ->
                            ExploreVerseRow(
                                verse   = verse,
                                isFav   = verse.id in favorites,
                                onFav   = { viewModel.onEvent(ExploreEvent.ToggleFavorite(verse.id)) },
                                onShare = { shareVerseText(context, verse) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Explore Verse Row ─────────────────────────────────────────────────────────

@Composable
private fun ExploreVerseRow(
    verse   : Verse,
    isFav   : Boolean,
    onFav   : () -> Unit,
    onShare : () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable { expanded = !expanded },
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {

            // Reference + category row
            Row(
                Modifier.fillMaxWidth(),
                Arrangement.SpaceBetween,
                Alignment.CenterVertically
            ) {
                Text(
                    verse.reference,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color      = GoldAccent,
                    fontFamily = FontFamily.Serif
                )
                if (verse.category.isNotBlank()) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(GoldAccent.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "${VerseCategories.emojiFor(verse.category.uppercase())} ${verse.category.replaceFirstChar { it.uppercase() }}",
                            fontSize = 10.sp,
                            color    = WarmBrown,
                            fontFamily = FontFamily.Serif
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Verse text
            Text(
                verse.textEn,
                fontSize   = 15.sp,
                lineHeight = 22.sp,
                color      = DeepBrown,
                maxLines   = if (expanded) Int.MAX_VALUE else 3,
                overflow   = if (expanded) TextOverflow.Visible else TextOverflow.Ellipsis,
                fontFamily = FontFamily.Serif
            )

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                Divider(color = Color(0xFFEEDFC8))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onFav, modifier = Modifier.size(38.dp)) {
                        Icon(
                            if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            "Favorite",
                            tint     = if (isFav) Color(0xFFE53935) else WarmBrown.copy(0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.Share, "Share",
                            tint = WarmBrown.copy(0.5f), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}