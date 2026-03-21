package com.example.jesusquoteapp1.presentation.screens.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.data.model.VerseCategories
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val verseRepository: VerseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Verse>>(emptyList())
    val searchResults: StateFlow<List<Verse>> = _searchResults.asStateFlow()

    private val _categoryVerses = MutableStateFlow<List<Verse>>(emptyList())
    val categoryVerses: StateFlow<List<Verse>> = _categoryVerses.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Live favorites from DataStore */
    val favorites: StateFlow<Set<String>> = verseRepository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    init {
        loadInitialData()
        setupSearch()
        observeLanguage()
    }

    private fun observeLanguage() {
        viewModelScope.launch {
            verseRepository.getLanguage().collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _isLoading.value = true
            val verses = withContext(Dispatchers.IO) {
                verseRepository.getVersesByCategory(VerseCategories.ALL)
            }
            _categoryVerses.value = verses
            _uiState.update { it.copy(allVersesCount = verses.size, isLoading = false) }
            _isLoading.value = false
        }
    }

    private fun setupSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(400)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.length < 2) {
                        _searchResults.value = emptyList()
                    } else {
                        _isLoading.value = true
                        val results = withContext(Dispatchers.IO) {
                            verseRepository.searchVerses(query)
                        }
                        _searchResults.value = results
                        _isLoading.value = false
                    }
                }
        }
    }

    fun onEvent(event: ExploreEvent) {
        when (event) {
            is ExploreEvent.SearchQueryChanged -> {
                _searchQuery.value = event.query
                _uiState.update { it.copy(isSearching = event.query.isNotEmpty()) }
            }
            is ExploreEvent.CategorySelected -> selectCategory(event.category)
            is ExploreEvent.VerseClicked     -> { /* navigation handled in UI */ }
            is ExploreEvent.ToggleFavorite   -> toggleFavorite(event.verseId)
            is ExploreEvent.ShareVerse       -> showFeedback("📤 Preparing to share…")
            is ExploreEvent.DismissFeedback  -> _feedbackMessage.value = null
            is ExploreEvent.ClearSearch      -> {
                _searchQuery.value = ""
                _searchResults.value = emptyList()
                _uiState.update { it.copy(isSearching = false) }
            }
        }
    }

    private fun selectCategory(category: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedCategory = category) }
            _isLoading.value = true
            val verses = withContext(Dispatchers.IO) {
                verseRepository.getVersesByCategory(category)
            }
            _categoryVerses.value = verses
            _uiState.update { it.copy(categoryVersesCount = verses.size) }
            _isLoading.value = false
        }
    }

    private fun toggleFavorite(verseId: String) {
        viewModelScope.launch {
            val added = verseRepository.toggleFavorite(verseId)
            showFeedback(if (added) "❤️ Added to favorites" else "💔 Removed from favorites")
        }
    }

    private fun showFeedback(message: String) { _feedbackMessage.value = message }
}

data class ExploreUiState(
    val selectedCategory: String = VerseCategories.ALL,
    val language: String = "en",
    val allVersesCount: Int = 0,
    val categoryVersesCount: Int = 0,
    val isSearching: Boolean = false,
    val isLoading: Boolean = false
)

sealed class ExploreEvent {
    data class SearchQueryChanged(val query: String) : ExploreEvent()
    data class CategorySelected(val category: String) : ExploreEvent()
    data class VerseClicked(val verse: Verse) : ExploreEvent()
    data class ToggleFavorite(val verseId: String) : ExploreEvent()
    data class ShareVerse(val verse: Verse) : ExploreEvent()
    object DismissFeedback : ExploreEvent()
    object ClearSearch : ExploreEvent()
}