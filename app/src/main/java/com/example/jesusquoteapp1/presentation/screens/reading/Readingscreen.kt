package com.example.jesusquoteapp1.presentation.screens.reading

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.jesusquoteapp1.data.model.BibleBook
import com.example.jesusquoteapp1.data.model.Testament
import com.example.jesusquoteapp1.data.model.Verse

// ── Kindle-inspired palette ───────────────────────────────────────────────────

private object KindleTheme {
    // Default — clean white, easy on eyes
    val Default = KindleColors(
        bg          = Color(0xFFFFFFFF),
        surface     = Color(0xFFF7F4EF),
        verseText   = Color(0xFF1A1A1A),
        verseNumber = Color(0xFFBB8630),
        divider     = Color(0xFFE8E0D0),
        accent      = Color(0xFFBB8630),
        headerBg    = Color(0xFFFFFFFF),
        headerText  = Color(0xFF1A1A1A)
    )
    // Sepia — warm parchment Kindle classic
    val Sepia = KindleColors(
        bg          = Color(0xFFFBF0D9),
        surface     = Color(0xFFF5E6C0),
        verseText   = Color(0xFF2C1A00),
        verseNumber = Color(0xFF9B6A1A),
        divider     = Color(0xFFE0CC98),
        accent      = Color(0xFF9B6A1A),
        headerBg    = Color(0xFFF5E6C0),
        headerText  = Color(0xFF2C1A00)
    )
    // Night — true Kindle dark mode
    val Night = KindleColors(
        bg          = Color(0xFF1A1612),
        surface     = Color(0xFF242018),
        verseText   = Color(0xFFCCBFA8),
        verseNumber = Color(0xFFAA8840),
        divider     = Color(0xFF2E2820),
        accent      = Color(0xFFAA8840),
        headerBg    = Color(0xFF111008),
        headerText  = Color(0xFFCCBFA8)
    )

    fun fromKey(key: String) = when (key) {
        "sepia" -> Sepia; "night" -> Night; else -> Default
    }
}

data class KindleColors(
    val bg          : Color,
    val surface     : Color,
    val verseText   : Color,
    val verseNumber : Color,
    val divider     : Color,
    val accent      : Color,
    val headerBg    : Color,
    val headerText  : Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    onNavigateBack : () -> Unit = {},
    viewModel      : ReadingViewModel = hiltViewModel()
) {
    val uiState       by viewModel.uiState.collectAsState()
    val searchQuery   by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val favorites     by viewModel.favorites.collectAsState()
    val k             = KindleTheme.fromKey(uiState.readingTheme)

    var showSettings by remember { mutableStateOf(false) }
    var showSearch   by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = k.bg,
        topBar = {
            KindleTopBar(
                bookName          = uiState.currentBook,
                chapter           = uiState.currentChapter,
                showSearch        = showSearch,
                searchQuery       = searchQuery,
                colors            = k,
                onSearchChange    = viewModel::onSearchQueryChange,
                onToggleSearch    = { showSearch = !showSearch },
                onTogglePicker    = { viewModel.onEvent(ReadingEvent.ToggleBookPicker) },
                onSettings        = { showSettings = true },
                onNavigateBack    = onNavigateBack
            )
        },
        bottomBar = {
            KindleBottomBar(
                currentChapter = uiState.currentChapter,
                totalChapters  = uiState.totalChapters,
                colors         = k,
                onPrevious     = { viewModel.onEvent(ReadingEvent.PreviousChapter) },
                onNext         = { viewModel.onEvent(ReadingEvent.NextChapter) }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(k.bg)
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = k.accent)
                }
                showSearch && searchQuery.isNotBlank() -> KindleSearchResults(
                    results        = searchResults,
                    query          = searchQuery,
                    favorites      = favorites,
                    colors         = k,
                    onVerseClick   = { verse ->
                        viewModel.onEvent(ReadingEvent.NavigateToChapter(verse.book, verse.chapter))
                        showSearch = false
                    },
                    onToggleFav    = { viewModel.onEvent(ReadingEvent.ToggleFavorite(it)) }
                )
                else -> KindleVerseList(
                    verses         = uiState.verses,
                    fontSize       = uiState.fontSize,
                    colors         = k,
                    favorites      = favorites,
                    onToggleFav    = { viewModel.onEvent(ReadingEvent.ToggleFavorite(it)) }
                )
            }

            // Book picker slide-up
            AnimatedVisibility(
                visible  = uiState.showBookPicker,
                enter    = slideInVertically(initialOffsetY = { it }),
                exit     = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                KindleBookPicker(
                    books          = uiState.books,
                    currentBook    = uiState.currentBook,
                    currentChapter = uiState.currentChapter,
                    colors         = k,
                    onSelect       = { book, ch ->
                        viewModel.onEvent(ReadingEvent.NavigateToChapter(book, ch))
                    },
                    onDismiss      = { viewModel.onEvent(ReadingEvent.ToggleBookPicker) }
                )
            }
        }
    }

    if (showSettings) {
        KindleSettingsSheet(
            fontSize     = uiState.fontSize,
            currentTheme = uiState.readingTheme,
            onFontChange = { viewModel.onEvent(ReadingEvent.SetFontSize(it)) },
            onThemeChange = { viewModel.onEvent(ReadingEvent.SetTheme(it)) },
            onDismiss    = { showSettings = false }
        )
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KindleTopBar(
    bookName       : String,
    chapter        : Int,
    showSearch     : Boolean,
    searchQuery    : String,
    colors         : KindleColors,
    onSearchChange : (String) -> Unit,
    onToggleSearch : () -> Unit,
    onTogglePicker : () -> Unit,
    onSettings     : () -> Unit,
    onNavigateBack : () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.headerBg,
            titleContentColor = colors.headerText
        ),
        title = {
            if (showSearch) {
                TextField(
                    value         = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder   = {
                        Text("Search verses...",
                            color = colors.headerText.copy(alpha = 0.4f),
                            fontFamily = FontFamily.Serif)
                    },
                    singleLine    = true,
                    colors        = TextFieldDefaults.colors(
                        focusedContainerColor   = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor        = colors.headerText,
                        unfocusedTextColor      = colors.headerText,
                        cursorColor             = colors.accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                TextButton(onClick = onTogglePicker) {
                    Text(
                        "$bookName $chapter",
                        color      = colors.accent,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp
                    )
                    Icon(Icons.Default.ArrowDropDown, null, tint = colors.accent)
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, "Back", tint = colors.headerText)
            }
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(
                    if (showSearch) Icons.Default.Close else Icons.Default.Search,
                    "Search",
                    tint = colors.headerText
                )
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.TextFormat, "Settings", tint = colors.headerText)
            }
        }
    )
}

// ── Bottom Bar ────────────────────────────────────────────────────────────────

@Composable
private fun KindleBottomBar(
    currentChapter : Int,
    totalChapters  : Int,
    colors         : KindleColors,
    onPrevious     : () -> Unit,
    onNext         : () -> Unit
) {
    val progress = if (totalChapters > 0) currentChapter.toFloat() / totalChapters else 0f

    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.headerBg)
    ) {
        // Progress bar — Kindle-style
        LinearProgressIndicator(
            progress            = progress,
            modifier            = Modifier.fillMaxWidth().height(2.dp),
            color               = colors.accent,
            trackColor          = colors.divider
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically
        ) {
            IconButton(
                onClick  = onPrevious,
                enabled  = currentChapter > 1
            ) {
                Icon(Icons.Default.ChevronLeft, "Previous",
                    tint = if (currentChapter > 1) colors.accent else colors.divider)
            }
            Text(
                "Chapter $currentChapter of $totalChapters",
                color      = colors.verseText.copy(alpha = 0.5f),
                fontSize   = 12.sp,
                fontFamily = FontFamily.Serif
            )
            IconButton(
                onClick  = onNext,
                enabled  = currentChapter < totalChapters
            ) {
                Icon(Icons.Default.ChevronRight, "Next",
                    tint = if (currentChapter < totalChapters) colors.accent else colors.divider)
            }
        }
    }
}

// ── Verse List — Kindle reading layout ───────────────────────────────────────

@Composable
private fun KindleVerseList(
    verses       : List<Verse>,
    fontSize     : Float,
    colors       : KindleColors,
    favorites    : Set<String>,
    onToggleFav  : (String) -> Unit
) {
    LazyColumn(
        contentPadding        = PaddingValues(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement   = Arrangement.spacedBy(0.dp)
    ) {
        items(items = verses, key = { it.id }) { verse ->
            KindleVerseRow(
                verse       = verse,
                fontSize    = fontSize,
                colors      = colors,
                isFavorite  = verse.id in favorites,
                onToggleFav = { onToggleFav(verse.id) }
            )
        }
        item { Spacer(Modifier.height(40.dp)) }
    }
}

@Composable
private fun KindleVerseRow(
    verse       : Verse,
    fontSize    : Float,
    colors      : KindleColors,
    isFavorite  : Boolean,
    onToggleFav : () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val serifFont = FontFamily.Serif

    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick     = { expanded = !expanded },
                onLongClick = onToggleFav
            )
            .padding(vertical = 6.dp)
            .background(
                if (expanded) colors.accent.copy(alpha = 0.06f) else Color.Transparent,
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = if (expanded) 8.dp else 0.dp, vertical = if (expanded) 4.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Verse number — superscript style
        Text(
            text       = verse.verse.toString(),
            color      = colors.verseNumber,
            fontSize   = (fontSize * 0.68f).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = serifFont,
            modifier   = Modifier
                .width(24.dp)
                .padding(top = (fontSize * 0.18f).dp),
            textAlign  = TextAlign.End
        )

        Column(Modifier.weight(1f)) {
            Text(
                text       = verse.textEn,
                color      = colors.verseText,
                fontSize   = fontSize.sp,
                lineHeight = (fontSize * 1.7f).sp,
                fontFamily = serifFont
            )

            // Expanded actions (bookmark + reference)
            AnimatedVisibility(visible = expanded) {
                Row(
                    Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick  = onToggleFav,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark
                            else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint     = if (isFavorite) colors.accent
                            else colors.verseText.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text      = verse.reference,
                        fontSize  = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color     = colors.accent.copy(alpha = 0.8f),
                        fontFamily = serifFont
                    )
                }
            }
        }

        // Favorite bookmark indicator — right margin
        if (isFavorite) {
            Icon(
                Icons.Default.Bookmark,
                "Bookmarked",
                tint     = colors.accent,
                modifier = Modifier.size(14.dp).padding(top = 2.dp)
            )
        }
    }
}

// ── Book Picker ───────────────────────────────────────────────────────────────

@Composable
private fun KindleBookPicker(
    books          : List<BibleBook>,
    currentBook    : String,
    currentChapter : Int,
    colors         : KindleColors,
    onSelect       : (String, Int) -> Unit,
    onDismiss      : () -> Unit
) {
    var selectedBook by remember { mutableStateOf<BibleBook?>(null) }

    Surface(
        Modifier.fillMaxWidth().fillMaxHeight(0.8f),
        shape         = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color         = colors.bg,
        tonalElevation = 4.dp
    ) {
        Column {
            // Handle bar
            Box(Modifier.fillMaxWidth().padding(top = 10.dp),
                contentAlignment = Alignment.Center) {
                Box(Modifier.width(40.dp).height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.divider))
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Text(
                    if (selectedBook == null) "Choose a Book" else selectedBook!!.name,
                    style      = MaterialTheme.typography.titleMedium,
                    color      = colors.accent,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = if (selectedBook != null) ({ selectedBook = null }) else onDismiss) {
                    Icon(
                        if (selectedBook != null) Icons.Default.ArrowBack else Icons.Default.Close,
                        null, tint = colors.verseText
                    )
                }
            }
            Divider(color = colors.divider)

            if (selectedBook == null) {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    item {
                        TestamentHeader("Old Testament", colors)
                    }
                    items(items = books.filter { it.testament == Testament.OLD }, key = { it.name }) { book ->
                        KindleBookItem(book, book.name == currentBook, colors) { selectedBook = book }
                    }
                    item {
                        Spacer(Modifier.height(8.dp))
                        TestamentHeader("New Testament", colors)
                    }
                    items(items = books.filter { it.testament == Testament.NEW }, key = { it.name }) { book ->
                        KindleBookItem(book, book.name == currentBook, colors) { selectedBook = book }
                    }
                }
            } else {
                val book       = selectedBook!!
                val chapterList = (1..book.chapterCount).toList()

                LazyVerticalGrid(
                    columns        = GridCells.Fixed(5),
                    contentPadding = PaddingValues(16.dp),
                    modifier       = Modifier.fillMaxSize()
                ) {
                    items(items = chapterList, key = { it }) { chNum ->
                        val isSelected = book.name == currentBook && chNum == currentChapter
                        Box(
                            Modifier
                                .padding(4.dp)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) colors.accent
                                    else colors.surface
                                )
                                .clickable { onSelect(book.name, chNum) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                chNum.toString(),
                                color      = if (isSelected) Color.White else colors.verseText,
                                fontSize   = 13.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestamentHeader(text: String, colors: KindleColors) {
    Text(
        text,
        Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        style      = MaterialTheme.typography.labelSmall,
        color      = colors.accent,
        fontFamily = FontFamily.Serif,
        letterSpacing = 1.sp
    )
}

@Composable
private fun KindleBookItem(
    book       : BibleBook,
    isSelected : Boolean,
    colors     : KindleColors,
    onClick    : () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                if (isSelected) colors.accent.copy(alpha = 0.1f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically
    ) {
        Text(
            book.name,
            color      = if (isSelected) colors.accent else colors.verseText,
            fontFamily = FontFamily.Serif,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            "${book.chapterCount} ch",
            style  = MaterialTheme.typography.labelSmall,
            color  = colors.verseText.copy(alpha = 0.4f)
        )
    }
}

// ── Search Results ────────────────────────────────────────────────────────────

@Composable
private fun KindleSearchResults(
    results      : List<Verse>,
    query        : String,
    favorites    : Set<String>,
    colors       : KindleColors,
    onVerseClick : (Verse) -> Unit,
    onToggleFav  : (String) -> Unit
) {
    if (results.isEmpty()) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text("No results for \"$query\"",
                color = colors.verseText.copy(alpha = 0.5f),
                fontFamily = FontFamily.Serif)
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item {
            Text("${results.size} results",
                Modifier.padding(bottom = 8.dp),
                style  = MaterialTheme.typography.labelMedium,
                color  = colors.verseText.copy(alpha = 0.5f))
        }
        items(items = results, key = { it.id }) { verse ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onVerseClick(verse) },
                shape  = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Row(Modifier.padding(14.dp), Arrangement.SpaceBetween, Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(verse.reference,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent, fontFamily = FontFamily.Serif)
                        Spacer(Modifier.height(4.dp))
                        Text(verse.textEn,
                            style   = MaterialTheme.typography.bodyMedium,
                            color   = colors.verseText,
                            maxLines = 3,
                            fontFamily = FontFamily.Serif)
                    }
                    IconButton(onClick = { onToggleFav(verse.id) }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            if (verse.id in favorites) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            "Bookmark",
                            tint = if (verse.id in favorites) colors.accent else colors.verseText.copy(0.3f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ── Settings Sheet ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KindleSettingsSheet(
    fontSize      : Float,
    currentTheme  : String,
    onFontChange  : (Float) -> Unit,
    onThemeChange : (String) -> Unit,
    onDismiss     : () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Reader Settings",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Serif)

            // Font size
            Column {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Font Size", fontFamily = FontFamily.Serif)
                    Text("${fontSize.toInt()}sp",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBB8630))
                }
                Slider(
                    value         = fontSize,
                    onValueChange = onFontChange,
                    valueRange    = 12f..26f,
                    steps         = 6,
                    colors        = SliderDefaults.colors(
                        thumbColor       = Color(0xFFBB8630),
                        activeTrackColor = Color(0xFFBB8630)
                    )
                )
            }

            // Theme selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Reading Theme", fontFamily = FontFamily.Serif)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("default", "☀️", "Default"),
                        Triple("sepia",   "📜", "Sepia"),
                        Triple("night",   "🌙", "Night")
                    ).forEach { (key, emoji, label) ->
                        val selected = currentTheme == key
                        val tc = KindleTheme.fromKey(key)
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tc.bg)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color(0xFFBB8630) else Color.LightGray,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onThemeChange(key) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(emoji, fontSize = 18.sp)
                                Text(label,
                                    fontSize  = 11.sp,
                                    color     = tc.verseText,
                                    fontFamily = FontFamily.Serif)
                            }
                        }
                    }
                }
            }
        }
    }
}