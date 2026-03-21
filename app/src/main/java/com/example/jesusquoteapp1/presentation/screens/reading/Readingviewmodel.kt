package com.example.jesusquoteapp1.presentation.screens.reading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jesusquoteapp1.data.model.BibleBook
import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReadingUiState(
    val isLoading: Boolean = true,
    val books: List<BibleBook> = emptyList(),
    val currentBook: String = "",
    val currentChapter: Int = 1,
    val totalChapters: Int = 1,
    val verses: List<Verse> = emptyList(),
    val fontSize: Float = 16f,
    val readingTheme: String = "default",
    val showBookPicker: Boolean = false,
    val error: String? = null
)

sealed class ReadingEvent {
    data class NavigateToChapter(val book: String, val chapter: Int) : ReadingEvent()
    object NextChapter : ReadingEvent()
    object PreviousChapter : ReadingEvent()
    object ToggleBookPicker : ReadingEvent()
    data class SetFontSize(val size: Float) : ReadingEvent()
    data class SetTheme(val theme: String) : ReadingEvent()
    data class ToggleFavorite(val verseId: String) : ReadingEvent()
    data class SaveNote(val verseId: String, val note: String) : ReadingEvent()
}

@HiltViewModel
class ReadingViewModel @Inject constructor(
    private val repository: VerseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReadingUiState())
    val uiState: StateFlow<ReadingUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Verse>>(emptyList())
    val searchResults: StateFlow<List<Verse>> = _searchResults.asStateFlow()

    val favorites: StateFlow<Set<String>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    init {
        loadInitialData()
        observePreferences()
        observeSearch()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Load books first — these come from actual JSON content
                val books = repository.getBooks()

                if (books.isEmpty()) {
                    _uiState.update { it.copy(isLoading = false, error = "No books found in Bible data") }
                    return@launch
                }

                // Try to resume last reading position
                val savedBook    = repository.getLastReadBook().first()
                val savedChapter = repository.getLastReadChapter().first()

                // Use saved position only if that book actually exists in JSON
                val targetBook = if (books.any { it.name == savedBook }) savedBook
                else books.first().name

                val targetChapter = if (books.any { it.name == savedBook }) savedChapter else 1

                loadChapter(targetBook, targetChapter, books)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                repository.getFontSize(),
                repository.getReadingTheme()
            ) { fontSize, theme -> fontSize to theme }
                .collect { (fontSize, theme) ->
                    _uiState.update { it.copy(fontSize = fontSize, readingTheme = theme) }
                }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    _searchResults.value = if (query.isBlank()) emptyList()
                    else repository.searchVerses(query)
                }
        }
    }

    fun onEvent(event: ReadingEvent) {
        when (event) {
            is ReadingEvent.NavigateToChapter -> {
                viewModelScope.launch {
                    loadChapter(event.book, event.chapter, _uiState.value.books)
                    _uiState.update { it.copy(showBookPicker = false) }
                }
            }
            is ReadingEvent.NextChapter -> {
                val state = _uiState.value
                val books = state.books
                val bookIndex = books.indexOfFirst { it.name == state.currentBook }
                viewModelScope.launch {
                    if (state.currentChapter < state.totalChapters) {
                        loadChapter(state.currentBook, state.currentChapter + 1, books)
                    } else if (bookIndex < books.size - 1) {
                        loadChapter(books[bookIndex + 1].name, 1, books)
                    }
                }
            }
            is ReadingEvent.PreviousChapter -> {
                val state = _uiState.value
                val books = state.books
                val bookIndex = books.indexOfFirst { it.name == state.currentBook }
                viewModelScope.launch {
                    if (state.currentChapter > 1) {
                        loadChapter(state.currentBook, state.currentChapter - 1, books)
                    } else if (bookIndex > 0) {
                        val prevBook = books[bookIndex - 1]
                        val lastChapter = repository.getChapterCount(prevBook.name)
                        loadChapter(prevBook.name, lastChapter, books)
                    }
                }
            }
            is ReadingEvent.ToggleBookPicker ->
                _uiState.update { it.copy(showBookPicker = !it.showBookPicker) }

            is ReadingEvent.SetFontSize ->
                viewModelScope.launch { repository.setFontSize(event.size) }

            is ReadingEvent.SetTheme ->
                viewModelScope.launch { repository.setReadingTheme(event.theme) }

            is ReadingEvent.ToggleFavorite ->
                viewModelScope.launch { repository.toggleFavorite(event.verseId) }

            is ReadingEvent.SaveNote ->
                viewModelScope.launch { repository.saveNote(event.verseId, event.note) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private suspend fun loadChapter(
        bookName: String,
        chapter: Int,
        books: List<BibleBook>
    ) {
        _uiState.update { it.copy(isLoading = true) }
        val verses       = repository.getVersesForChapter(bookName, chapter)
        val totalChapters = repository.getChapterCount(bookName)
        repository.saveReadingPosition(bookName, chapter)
        _uiState.update {
            it.copy(
                isLoading      = false,
                books          = books,
                currentBook    = bookName,
                currentChapter = chapter,
                totalChapters  = totalChapters,
                verses         = verses,
                error          = null
            )
        }
    }
}