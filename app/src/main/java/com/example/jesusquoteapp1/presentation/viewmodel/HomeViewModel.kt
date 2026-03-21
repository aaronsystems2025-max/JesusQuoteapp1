package com.example.jesusquoteapp1.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: VerseRepository
) : ViewModel() {

    private val _dailyVerse   = MutableStateFlow(Verse.EMPTY)
    val dailyVerse: StateFlow<Verse> = _dailyVerse.asStateFlow()

    private val _currentVerse = MutableStateFlow(Verse.EMPTY)
    val currentVerse: StateFlow<Verse> = _currentVerse.asStateFlow()

    private val _isLoading    = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedMood = MutableStateFlow<String?>(null)
    val selectedMood: StateFlow<String?> = _selectedMood.asStateFlow()

    private val _moodVerse    = MutableStateFlow<Verse?>(null)
    val moodVerse: StateFlow<Verse?> = _moodVerse.asStateFlow()

    /** Favorites set — live from DataStore */
    val favorites: StateFlow<Set<String>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Cached full verse list — loaded once, reused for instant picks
    private var verseCache: List<Verse> = emptyList()

    init {
        loadVerses()
    }

    private fun loadVerses() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                verseCache = repository.getAllVerses()

                // ── Date-seeded daily verse (same for every user on same day) ──
                // Uses only verses with mood metadata (curated set) if available
                val curated = verseCache.filter { it.mood.isNotEmpty() }.ifEmpty { verseCache }
                _dailyVerse.value = curated[LocalDate.now().dayOfYear % curated.size]

            } catch (e: Exception) {
                _dailyVerse.value = Verse.EMPTY
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Called by "New Verse" button — picks instantly from cache */
    fun getNewVerse() {
        if (verseCache.isEmpty()) { loadVerses(); return }
        val exclude = setOf(_dailyVerse.value.id, _currentVerse.value.id)
        _currentVerse.value = verseCache
            .filter { it.id !in exclude }
            .randomOrNull()
            ?: verseCache.randomOrNull()
                    ?: Verse.EMPTY
    }

    /** Mood chip selection — fetches a matching verse */
    fun selectMood(mood: String?) {
        _selectedMood.value = mood
        if (mood == null) { _moodVerse.value = null; return }
        viewModelScope.launch {
            val moodKey = mood.lowercase()
            val pool = verseCache.filter { moodKey in it.mood.map { m -> m.lowercase() } }
            _moodVerse.value = pool.randomOrNull()
                ?: verseCache.filter { it.mood.isNotEmpty() }.randomOrNull()
        }
    }

    fun toggleFavorite(verseId: String) {
        viewModelScope.launch { repository.toggleFavorite(verseId) }
    }

    fun saveNote(verseId: String, note: String) {
        viewModelScope.launch { repository.saveNote(verseId, note) }
    }

    /** Synchronous read for the dialog's initial text value */
    fun getNote(verseId: String): String = runBlocking {
        repository.getNote(verseId).first()
    }
}