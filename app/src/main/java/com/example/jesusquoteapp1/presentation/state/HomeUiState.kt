package com.example.jesusquoteapp1.presentation.state

import com.example.jesusquoteapp1.data.model.Verse

// Single state class — HomeScreenState.kt can be deleted, this replaces both
data class HomeUiState(
    val currentVerse: Verse = Verse.EMPTY,
    val favorites: List<Verse> = emptyList(),
    val streak: Int = 0,
    val isDarkMode: Boolean = false,
    val language: String = "en",
    val isEvening: Boolean = false,
    val isLoading: Boolean = false,
    val greeting: String = "✨ Welcome",
    val currentMood: String? = null
)